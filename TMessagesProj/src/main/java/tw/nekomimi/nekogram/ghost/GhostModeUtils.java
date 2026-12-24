package tw.nekomimi.nekogram.ghost;

import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_stories;

import androidx.collection.LongSparseArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import tw.nekomimi.nekogram.NekoConfig;

/**
 * MOD BY @ULTRO_N - ghost mode.
 *
 * Every presence leak in Telegram is a request sent to the server, so the whole feature set
 * lives in one place: the point where a request is about to be serialized and sent.
 *
 * ConnectionsManager.sendRequestInternal calls intercept() before writing anything to the
 * socket. Returning block=true drops the request; returning a delegate replaces the callback
 * (used for read-after-send and go-offline-after-send).
 */
public final class GhostModeUtils {

    private static final int OFFLINE_DELAY_MS = 1200;

    private static int allowReadPackets = 0;

    private GhostModeUtils() {
    }

    public static final class Intercept {
        public final boolean block;
        public final RequestDelegate delegate;

        private Intercept(boolean block, RequestDelegate delegate) {
            this.block = block;
            this.delegate = delegate;
        }
    }

    private static Intercept blocked() {
        return new Intercept(true, null);
    }

    private static Intercept proceed(RequestDelegate delegate) {
        return new Intercept(false, delegate);
    }

    private static synchronized void allowNextRead() {
        allowReadPackets++;
    }

    private static synchronized boolean consumeAllowedRead() {
        if (allowReadPackets > 0) {
            allowReadPackets--;
            return true;
        }
        return false;
    }

    public static Intercept intercept(TLObject object, RequestDelegate onComplete) {
        try {
            if (object == null) {
                return proceed(onComplete);
            }

            if (object instanceof TL_account.updateStatus) {
                if (NekoConfig.ghostNoOnline) {
                    ((TL_account.updateStatus) object).offline = true;
                }
                return proceed(onComplete);
            }

            if (object instanceof TLRPC.TL_messages_setTyping) {
                TLRPC.TL_messages_setTyping request = (TLRPC.TL_messages_setTyping) object;
                if (!isExcepted(getDialogId(request.peer))) {
                    if (NekoConfig.ghostNoTyping) {
                        log("blocked typing");
                        return blocked();
                    }
                    if (NekoConfig.ghostNoUpload && isUploadAction(request.action)) {
                        log("blocked upload progress");
                        return blocked();
                    }
                }
                return proceed(onComplete);
            }

            if (object instanceof TLRPC.TL_messages_setEncryptedTyping) {
                if (NekoConfig.ghostNoTyping) {
                    log("blocked encrypted typing");
                    return blocked();
                }
                return proceed(onComplete);
            }

            if (isReadRequest(object)) {
                if (NekoConfig.ghostNoRead && !isExcepted(getReadRequestDialogId(object))) {
                    if (!consumeAllowedRead()) {
                        log("blocked " + object.getClass().getSimpleName());
                        return blocked();
                    }
                }
                return proceed(onComplete);
            }

            if (object instanceof TL_stories.TL_stories_readStories) {
                TL_stories.TL_stories_readStories request = (TL_stories.TL_stories_readStories) object;
                if (NekoConfig.ghostNoReadStories && !isExcepted(getDialogId(request.peer))) {
                    log("blocked story read");
                    return blocked();
                }
                return proceed(onComplete);
            }

            if (object instanceof TL_stories.TL_stories_incrementStoryViews) {
                TL_stories.TL_stories_incrementStoryViews request = (TL_stories.TL_stories_incrementStoryViews) object;
                if (NekoConfig.ghostNoReadStories && !isExcepted(getDialogId(request.peer))) {
                    log("blocked story views");
                    return blocked();
                }
                return proceed(onComplete);
            }

            RequestDelegate delegate = onComplete;
            if (isSendRequest(object)) {
                if (NekoConfig.ghostReadOnInteract && NekoConfig.ghostNoRead) {
                    TLRPC.InputPeer peer = getSendRequestPeer(object);
                    if (peer != null) {
                        delegate = wrapReadAfterSend(delegate, peer);
                    }
                }
                if (NekoConfig.ghostAutoOffline) {
                    delegate = wrapOfflineAfterSend(delegate);
                }
            }
            return proceed(delegate);
        } catch (Throwable t) {
            FileLog.e(t);
            return proceed(onComplete);
        }
    }

    /**
     * MOD BY @ULTRO_N - keep deleted messages.
     *
     * A message the other side deletes arrives as an update. When the option is on, the update
     * is not turned into a deletion: the message object stays in the chat cache and is marked
     * here instead, so the row keeps rendering, its media stays reachable through the same
     * object, and nothing is sent anywhere.
     */
    public static void keepDeletedMessages(MessagesController controller, long dialogId, ArrayList<Integer> ids) {
        if (controller == null || ids == null || ids.isEmpty()) {
            return;
        }
        final ArrayList<MessageObject> kept = new ArrayList<>();
        // Messages that arrived as updates live in the by-id cache; messages loaded from a chat's
        // history live only in that chat's list. Both have to be searched, otherwise an older
        // message that the other side deletes is not found and the deletion goes through.
        for (int i = 0; i < ids.size(); i++) {
            MessageObject obj = controller.dialogMessagesByIds.get(ids.get(i));
            if (obj != null && !kept.contains(obj)) {
                kept.add(obj);
            }
        }
        final ArrayList<ArrayList<MessageObject>> lists = new ArrayList<>();
        if (dialogId != 0) {
            ArrayList<MessageObject> list = controller.dialogMessage.get(dialogId);
            if (list != null) {
                lists.add(list);
            }
        } else {
            for (int a = 0, n = controller.dialogMessage.size(); a < n; a++) {
                ArrayList<MessageObject> list = controller.dialogMessage.valueAt(a);
                if (list != null) {
                    lists.add(list);
                }
            }
        }
        for (int a = 0; a < lists.size(); a++) {
            ArrayList<MessageObject> list = lists.get(a);
            for (int i = 0; i < list.size(); i++) {
                MessageObject obj = list.get(i);
                if (obj != null && ids.contains(obj.getId()) && !kept.contains(obj)) {
                    kept.add(obj);
                }
            }
        }
        for (int i = 0; i < kept.size(); i++) {
            markKept(kept.get(i));
        }
        // One batched write per dialog, so the marks survive a restart.
        final HashMap<Long, ArrayList<Integer>> byDialog = new HashMap<>();
        for (int i = 0; i < kept.size(); i++) {
            MessageObject obj = kept.get(i);
            final long dialog = obj.getDialogId();
            if (dialog == 0) {
                continue;
            }
            ArrayList<Integer> keptIds = byDialog.get(dialog);
            if (keptIds == null) {
                keptIds = new ArrayList<>();
                byDialog.put(dialog, keptIds);
            }
            keptIds.add(obj.getId());
        }
        if (!byDialog.isEmpty()) {
            final MessagesStorage storage = MessagesStorage.getInstance(UserConfig.selectedAccount);
            for (HashMap.Entry<Long, ArrayList<Integer>> entry : byDialog.entrySet()) {
                storage.markUltroDeleted(entry.getKey(), entry.getValue());
            }
        }
        if (!kept.isEmpty()) {
            log("kept " + kept.size() + " deleted message(s)");
            AndroidUtilities.runOnUIThread(() -> {
                NotificationCenter center = NotificationCenter.getInstance(UserConfig.selectedAccount);
                for (int i = 0; i < kept.size(); i++) {
                    try {
                        center.postNotificationName(NotificationCenter.updateMessageMedia, kept.get(i).messageOwner);
                    } catch (Throwable t) {
                        // A listener can expect a dialog that is not loaded; the message itself is
                        // already kept, so one failed refresh must not take the app down.
                        FileLog.e("ultro-ghost: updateMessageMedia failed for a kept message", t);
                    }
                }
            });
        }
    }

    private static void markKept(MessageObject obj) {
        // MOD BY @ULTRO_N - the message text is never touched: what it said stays exactly what it
        // said, copying it gives the original text, and nothing is written in front of it.
        // The deleted state is a flag the cell reads while drawing the row.
        obj.ultroDeleted = true;
        rememberKept(obj.getDialogId(), obj.getId());
    }

    // MOD BY @ULTRO_N - anti-delete: the marks are also kept in the local database, so a message
    // that stays visible after a deletion keeps its dimmed look after the app restarts.
    private static final Object keptDeletedLock = new Object();
    private static final LongSparseArray<HashSet<Integer>> keptDeleted = new LongSparseArray<>();
    private static final LongSparseArray<Boolean> keptDeletedLoading = new LongSparseArray<>();
    private static final LongSparseArray<Boolean> keptDeletedLoaded = new LongSparseArray<>();

    private static void rememberKept(long dialogId, int messageId) {
        if (dialogId == 0 || messageId == 0) {
            return;
        }
        synchronized (keptDeletedLock) {
            HashSet<Integer> ids = keptDeleted.get(dialogId);
            if (ids == null) {
                ids = new HashSet<>();
                keptDeleted.put(dialogId, ids);
            }
            ids.add(messageId);
        }
    }

    /**
     * Called from the drawing code, so it must stay cheap: one array lookup and one set lookup.
     * The database is read once per dialog, on the first draw that needs it, and never per message.
     */
    public static boolean isKeptDeleted(long dialogId, int messageId) {
        if (dialogId == 0 || messageId == 0) {
            return false;
        }
        synchronized (keptDeletedLock) {
            HashSet<Integer> ids = keptDeleted.get(dialogId);
            if (ids != null && ids.contains(messageId)) {
                return true;
            }
            if (keptDeletedLoaded.get(dialogId) != null) {
                return false;
            }
        }
        loadKeptDeleted(dialogId);
        return false;
    }

    private static void loadKeptDeleted(long dialogId) {
        synchronized (keptDeletedLock) {
            if (keptDeletedLoading.get(dialogId) != null) {
                return;
            }
            keptDeletedLoading.put(dialogId, Boolean.TRUE);
        }
        try {
            MessagesStorage.getInstance(UserConfig.selectedAccount).loadUltroDeleted(dialogId, ids -> {
                synchronized (keptDeletedLock) {
                    // A deletion can land while the read is in flight, so merge instead of
                    // replacing what is already known about this chat.
                    HashSet<Integer> known = keptDeleted.get(dialogId);
                    if (known == null) {
                        keptDeleted.put(dialogId, ids);
                    } else {
                        known.addAll(ids);
                    }
                    keptDeletedLoaded.put(dialogId, Boolean.TRUE);
                    keptDeletedLoading.remove(dialogId);
                }
                if (!ids.isEmpty()) {
                    // Redraw the open chat once, so the marks appear without scrolling.
                    NotificationCenter.getInstance(UserConfig.selectedAccount)
                            .postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
                }
            });
        } catch (Throwable t) {
            FileLog.e(t);
            synchronized (keptDeletedLock) {
                keptDeletedLoading.remove(dialogId);
            }
        }
    }

    private static void log(String what) {
        if (BuildVars.LOGS_ENABLED) {
            FileLog.d("ultro-ghost: " + what);
        }
    }

    private static boolean isExcepted(long dialogId) {
        return dialogId != 0 && NekoConfig.isGhostException(dialogId);
    }

    public static long getDialogId(TLRPC.InputPeer peer) {
        if (peer == null) {
            return 0;
        }
        if (peer.chat_id != 0) {
            return -peer.chat_id;
        }
        if (peer.channel_id != 0) {
            return -peer.channel_id;
        }
        return peer.user_id;
    }

    public static long getDialogId(TLRPC.InputChannel channel) {
        if (channel == null) {
            return 0;
        }
        return -channel.channel_id;
    }

    private static long getReadRequestDialogId(TLObject object) {
        if (object instanceof TLRPC.TL_messages_readHistory) {
            return getDialogId(((TLRPC.TL_messages_readHistory) object).peer);
        }
        if (object instanceof TLRPC.TL_messages_readDiscussion) {
            return getDialogId(((TLRPC.TL_messages_readDiscussion) object).peer);
        }
        if (object instanceof TLRPC.TL_messages_readSavedHistory) {
            return getDialogId(((TLRPC.TL_messages_readSavedHistory) object).parent_peer);
        }
        if (object instanceof TLRPC.TL_channels_readHistory) {
            return getDialogId(((TLRPC.TL_channels_readHistory) object).channel);
        }
        if (object instanceof TLRPC.TL_channels_readMessageContents) {
            return getDialogId(((TLRPC.TL_channels_readMessageContents) object).channel);
        }
        return 0;
    }

    private static boolean isReadRequest(TLObject object) {
        return object instanceof TLRPC.TL_messages_readHistory
                || object instanceof TLRPC.TL_messages_readMessageContents
                || object instanceof TLRPC.TL_messages_readEncryptedHistory
                || object instanceof TLRPC.TL_messages_readDiscussion
                || object instanceof TLRPC.TL_messages_readSavedHistory
                || object instanceof TLRPC.TL_channels_readHistory
                || object instanceof TLRPC.TL_channels_readMessageContents;
    }

    private static boolean isSendRequest(TLObject object) {
        return object instanceof TLRPC.TL_messages_sendMessage
                || object instanceof TLRPC.TL_messages_sendMedia
                || object instanceof TLRPC.TL_messages_sendMultiMedia;
    }

    private static TLRPC.InputPeer getSendRequestPeer(TLObject object) {
        if (object instanceof TLRPC.TL_messages_sendMessage) {
            return ((TLRPC.TL_messages_sendMessage) object).peer;
        }
        if (object instanceof TLRPC.TL_messages_sendMedia) {
            return ((TLRPC.TL_messages_sendMedia) object).peer;
        }
        if (object instanceof TLRPC.TL_messages_sendMultiMedia) {
            return ((TLRPC.TL_messages_sendMultiMedia) object).peer;
        }
        return null;
    }

    private static boolean isUploadAction(TLRPC.SendMessageAction action) {
        return action instanceof TLRPC.TL_sendMessageUploadPhotoAction
                || action instanceof TLRPC.TL_sendMessageUploadVideoAction
                || action instanceof TLRPC.TL_sendMessageUploadAudioAction
                || action instanceof TLRPC.TL_sendMessageUploadDocumentAction
                || action instanceof TLRPC.TL_sendMessageUploadRoundAction
                || action instanceof TLRPC.TL_sendMessageRecordAudioAction
                || action instanceof TLRPC.TL_sendMessageRecordVideoAction
                || action instanceof TLRPC.TL_sendMessageRecordRoundAction;
    }

    private static RequestDelegate wrapReadAfterSend(RequestDelegate original, TLRPC.InputPeer peer) {
        final long dialogId = getDialogId(peer);
        return (response, error) -> {
            if (original != null) {
                Utilities.stageQueue.postRunnable(() -> original.run(response, error));
            }
            if (error != null || dialogId == 0) {
                return;
            }
            Utilities.globalQueue.postRunnable(() -> {
                try {
                    MessagesStorage.getInstance(UserConfig.selectedAccount).getDialogMaxMessageId(dialogId, maxId -> {
                        if (maxId <= 0) {
                            return;
                        }
                        TLObject request;
                        if (peer instanceof TLRPC.TL_inputPeerChannel) {
                            TLRPC.TL_channels_readHistory channelRequest = new TLRPC.TL_channels_readHistory();
                            channelRequest.channel = MessagesController.getInstance(UserConfig.selectedAccount).getInputChannel(-dialogId);
                            channelRequest.max_id = maxId;
                            request = channelRequest;
                        } else {
                            TLRPC.TL_messages_readHistory historyRequest = new TLRPC.TL_messages_readHistory();
                            historyRequest.peer = peer;
                            historyRequest.max_id = maxId;
                            request = historyRequest;
                        }
                        allowNextRead();
                        ConnectionsManager.getInstance(UserConfig.selectedAccount).sendRequest(request, (readResponse, readError) -> {
                        });
                    });
                } catch (Throwable t) {
                    FileLog.e(t);
                }
            });
        };
    }

    private static RequestDelegate wrapOfflineAfterSend(RequestDelegate original) {
        return (response, error) -> {
            if (original != null) {
                Utilities.stageQueue.postRunnable(() -> original.run(response, error));
            }
            Utilities.globalQueue.postRunnable(GhostModeUtils::sendOfflineStatus, OFFLINE_DELAY_MS);
        };
    }

    public static void sendOfflineStatus() {
        sendStatus(true);
    }

    public static void sendOnlineStatus() {
        sendStatus(false);
    }

    private static void sendStatus(boolean offline) {
        try {
            TL_account.updateStatus request = new TL_account.updateStatus();
            request.offline = offline;
            ConnectionsManager.getInstance(UserConfig.selectedAccount).sendRequest(request, (response, error) -> {
            });
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }
}

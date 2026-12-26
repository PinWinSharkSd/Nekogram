package tw.nekomimi.nekogram.ghost;

import org.telegram.messenger.BuildVars;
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

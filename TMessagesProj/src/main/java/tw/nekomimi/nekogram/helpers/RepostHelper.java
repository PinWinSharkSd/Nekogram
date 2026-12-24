/*
 * MOD BY @ULTRO_N - forward without the sender's name, with a copy fallback.
 *
 * The fast path is a normal forward with drop_author, which the server accepts for every
 * chat that allows forwarding. When the source chat forbids forwarding (noforwards /
 * protected content) the server would reject the forward, so for exactly that case this
 * helper downloads the media and sends the content again as a brand new message: no
 * forward API, no "Forwarded from", no dependence on the forwarding right.
 *
 * Additive by design: nothing here runs unless the user picked the "forward without name"
 * action, and the existing forward, master switch and anti-delete paths are untouched.
 */
package tw.nekomimi.nekogram.helpers;

import android.text.TextUtils;
import android.widget.Toast;

import org.telegram.messenger.AccountInstance;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.tgnet.TLRPC;
import org.telegram.messenger.R;

import java.io.File;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class RepostHelper {

    private static final long ARM_TIMEOUT_MS = 10 * 60 * 1000L;

    private static boolean armed;
    private static long armedAt;

    /** Called when the user picks the "forward without name" action. */
    public static void arm() {
        armed = true;
        armedAt = System.currentTimeMillis();
    }

    public static void disarm() {
        armed = false;
    }

    private static boolean isArmed() {
        if (!armed) {
            return false;
        }
        if (System.currentTimeMillis() - armedAt > ARM_TIMEOUT_MS) {
            armed = false;
            return false;
        }
        return true;
    }

    /**
     * True when the picked messages cannot be forwarded as a forward and have to be copied
     * instead, which is exactly the case the server would answer with FORWARDS_RESTRICTED.
     */
    public static boolean needsCopy(ArrayList<MessageObject> messages) {
        if (!isArmed() || messages == null || messages.isEmpty()) {
            return false;
        }
        for (int i = 0; i < messages.size(); i++) {
            if (isRestricted(messages.get(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isRestricted(MessageObject messageObject) {
        if (messageObject == null || messageObject.messageOwner == null) {
            return false;
        }
        if (messageObject.messageOwner.noforwards) {
            return true;
        }
        TLRPC.Peer peer = messageObject.messageOwner.peer_id;
        if (peer == null) {
            return false;
        }
        MessagesController controller = MessagesController.getInstance(messageObject.currentAccount);
        if (peer.channel_id != 0) {
            TLRPC.Chat chat = controller.getChat(peer.channel_id);
            return chat != null && chat.noforwards;
        }
        if (peer.chat_id != 0) {
            TLRPC.Chat chat = controller.getChat(peer.chat_id);
            return chat != null && chat.noforwards;
        }
        return false;
    }

    /** Why this message cannot be re-sent at all, or null when it can. */
    private static String unsupportedReason(MessageObject messageObject) {
        TLRPC.Message message = messageObject == null ? null : messageObject.messageOwner;
        if (message == null || message.media == null) {
            return null;
        }
        if (message.media.ttl_seconds != 0) {
            return LocaleController.getString(R.string.RepostUnsupportedSelfDestruct);
        }
        if (message.media instanceof TLRPC.TL_messageMediaPaidMedia) {
            return LocaleController.getString(R.string.RepostUnsupportedPaid);
        }
        if (message.media instanceof TLRPC.TL_messageMediaPoll) {
            return LocaleController.getString(R.string.RepostUnsupportedPoll);
        }
        if (message.media instanceof TLRPC.TL_messageMediaGeoLive) {
            return LocaleController.getString(R.string.RepostUnsupportedLiveLocation);
        }
        return null;
    }

    private static boolean isTextOnly(MessageObject messageObject) {
        TLRPC.Message message = messageObject.messageOwner;
        return message.media == null || message.media instanceof TLRPC.TL_messageMediaEmpty
                || message.media instanceof TLRPC.TL_messageMediaWebPage;
    }

    private static boolean hasReusableMedia(MessageObject messageObject) {
        TLRPC.MessageMedia media = messageObject.messageOwner.media;
        return media != null && (media.photo instanceof TLRPC.TL_photo || media.document != null);
    }

    /** Entry point: copy the picked messages into the target chat. */
    public static void copyTo(int account, ArrayList<MessageObject> messages, long dialogId) {
        if (messages == null || messages.isEmpty()) {
            return;
        }
        final ArrayList<MessageObject> queue = new ArrayList<>(messages);
        AndroidUtilities.runOnUIThread(() -> sendNext(account, queue, dialogId, 0));
    }

    private static void sendNext(int account, ArrayList<MessageObject> queue, long dialogId, int index) {
        if (index >= queue.size()) {
            disarm();
            return;
        }
        MessageObject messageObject = queue.get(index);
        String reason = unsupportedReason(messageObject);
        if (reason != null) {
            toast(reason);
            sendNext(account, queue, dialogId, index + 1);
            return;
        }
        if (isTextOnly(messageObject) || !hasReusableMedia(messageObject)) {
            String text = cleanCaption(messageObject);
            if (!TextUtils.isEmpty(text)) {
                SendMessagesHelper.prepareSendingText(
                        AccountInstance.getInstance(account), text, dialogId, true, 0, 0, 0);
            }
            AndroidUtilities.runOnUIThread(() -> sendNext(account, queue, dialogId, index + 1), 700);
            return;
        }
        // a run of consecutive media messages goes out as one album, in order
        int end = index;
        while (end + 1 < queue.size()
                && hasReusableMedia(queue.get(end + 1))
                && unsupportedReason(queue.get(end + 1)) == null) {
            end++;
        }
        final ArrayList<MessageObject> group = new ArrayList<>(queue.subList(index, end + 1));
        final int next = end + 1;
        downloadThenSend(account, group, dialogId, 0, () ->
                AndroidUtilities.runOnUIThread(() -> sendNext(account, queue, dialogId, next), 700));
    }

    private static void downloadThenSend(int account, ArrayList<MessageObject> group, long dialogId,
                                         int attempt, Runnable then) {
        boolean waiting = false;
        for (int i = 0; i < group.size(); i++) {
            if (!ensureDownloaded(account, group.get(i))) {
                waiting = true;
            }
        }
        if (waiting) {
            if (attempt > 600) { // ~120 seconds
                toast(LocaleController.getString(R.string.RepostDownloadFailed));
                disarm();
                return;
            }
            AndroidUtilities.runOnUIThread(() ->
                    downloadThenSend(account, group, dialogId, attempt + 1, then), 200);
            return;
        }
        ArrayList<SendMessagesHelper.SendingMediaInfo> infos = new ArrayList<>();
        for (int i = 0; i < group.size(); i++) {
            MessageObject messageObject = group.get(i);
            File file = FileLoader.getInstance(account).getPathToMessage(messageObject.messageOwner);
            if (file == null || !file.exists()) {
                toast(LocaleController.getString(R.string.RepostDownloadFailed));
                disarm();
                return;
            }
            SendMessagesHelper.SendingMediaInfo info = new SendMessagesHelper.SendingMediaInfo();
            info.path = file.getAbsolutePath();
            info.caption = cleanCaption(messageObject);
            info.isVideo = messageObject.messageOwner.media.document != null
                    && MessageObject.isVideoDocument(messageObject.messageOwner.media.document);
            infos.add(info);
        }
        SendMessagesHelper.prepareSendingMedia(
                AccountInstance.getInstance(account), infos, dialogId,
                null, null, null, null,
                false, infos.size() > 1, null,
                true, 0, 0, 0, false, null, null, 0, false, 0, 0, null);
        then.run();
    }

    /** Starts the download if needed; true when the file is already on disk. */
    private static boolean ensureDownloaded(int account, MessageObject messageObject) {
        File file = FileLoader.getInstance(account).getPathToMessage(messageObject.messageOwner);
        if (file != null && file.exists()) {
            return true;
        }
        TLRPC.MessageMedia media = messageObject.messageOwner.media;
        if (media == null) {
            return false;
        }
        if (media.document != null) {
            FileLoader.getInstance(account).loadFile(media.document, messageObject.messageOwner, 1, 1);
        } else if (media.photo instanceof TLRPC.TL_photo) {
            TLRPC.PhotoSize size = FileLoader.getClosestPhotoSizeWithSize(
                    media.photo.sizes, AndroidUtilities.getPhotoSize());
            if (size != null) {
                FileLoader.getInstance(account).loadFile(
                        ImageLocation.getForPhoto(size, media.photo), messageObject.messageOwner, "jpg", 1, 1);
            }
        }
        return false;
    }

    /** Strips "via @name", a bare channel mention and the source chat title from a caption. */
    private static String cleanCaption(MessageObject messageObject) {
        String text = messageObject.messageOwner.message;
        if (TextUtils.isEmpty(text)) {
            return text;
        }
        String cleaned = text.replaceAll("(?iu)\\s+via\\s+@[A-Za-z0-9_]+\\s*$", "");
        cleaned = cleaned.replaceAll("(?m)^\\s*@[A-Za-z0-9_]{4,}\\s*$", "");
        String title = sourceTitle(messageObject);
        if (!TextUtils.isEmpty(title)) {
            cleaned = cleaned.replaceAll("(?mu)^\\s*" + Pattern.quote(title) + "\\s*$", "");
        }
        return cleaned.trim();
    }

    private static String sourceTitle(MessageObject messageObject) {
        TLRPC.Peer peer = messageObject.messageOwner.peer_id;
        if (peer == null) {
            return null;
        }
        MessagesController controller = MessagesController.getInstance(messageObject.currentAccount);
        if (peer.channel_id != 0) {
            TLRPC.Chat chat = controller.getChat(peer.channel_id);
            return chat == null ? null : chat.title;
        }
        if (peer.chat_id != 0) {
            TLRPC.Chat chat = controller.getChat(peer.chat_id);
            return chat == null ? null : chat.title;
        }
        return null;
    }

    private static void toast(String text) {
        AndroidUtilities.runOnUIThread(() -> {
            try {
                Toast.makeText(ApplicationLoader.applicationContext, text, Toast.LENGTH_LONG).show();
            } catch (Throwable ignore) {
            }
        });
    }
}

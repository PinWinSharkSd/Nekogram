package tw.nekomimi.nekogram.ghost;

import android.view.View;

import org.telegram.messenger.MessageObject;

import java.util.WeakHashMap;

import tw.nekomimi.nekogram.NekoConfig;

/**
 * MOD BY @ULTRO_N - anti-delete, the visible part.
 *
 * Runs when a chat cell binds to its message and sets one flag on the message object. The cell's
 * own draw code reads that flag, dims the row and draws the badge, so the dimming is part of the
 * cell's own draw pass and cannot be overwritten by anything that touches the view alpha.
 *
 * Nothing else about the message is touched: no text, no media, no Telegram deletion state.
 */
public final class KeptDeletedMarker {

    private static final WeakHashMap<View, Boolean> applied = new WeakHashMap<>();

    private KeptDeletedMarker() {
    }

    public static void apply(View cell, MessageObject message) {
        if (message == null) {
            return;
        }
        final boolean kept = NekoConfig.ghostAntiDelete && KeptDeletedStore.isKept(message.getDialogId(), message.getId());
        message.ultroDeleted = kept;
        if (cell == null) {
            return;
        }
        final Boolean previous = applied.get(cell);
        if (previous != null && previous == kept) {
            return;
        }
        applied.put(cell, kept);
        try {
            // A cell that still carries the old view-alpha dimming and overlay badge is cleared
            // here, so the cell draws itself again from the flag.
            cell.getOverlay().clear();
            cell.setAlpha(1f);
            cell.invalidate();
        } catch (Throwable ignore) {
        }
    }
}

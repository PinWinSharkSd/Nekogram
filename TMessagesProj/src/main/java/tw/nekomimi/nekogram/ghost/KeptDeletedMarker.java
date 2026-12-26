package tw.nekomimi.nekogram.ghost;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;

import java.util.WeakHashMap;

import tw.nekomimi.nekogram.NekoConfig;

/**
 * MOD BY @ULTRO_N - the visible part of anti-delete: a dimmed row and a small badge.
 *
 * Applied when a chat cell binds to its message, so it is drawn on the cell and never written
 * into the MessageObject or the message text.
 */
public final class KeptDeletedMarker {

    private static final WeakHashMap<View, Boolean> applied = new WeakHashMap<>();

    private KeptDeletedMarker() {
    }

    public static void apply(View cell, MessageObject message) {
        if (cell == null || message == null) {
            return;
        }
        final boolean kept = NekoConfig.ghostAntiDelete && KeptDeletedStore.isKept(message.getDialogId(), message.getId());
        final Boolean previous = applied.get(cell);
        if (previous != null && previous == kept) {
            return;
        }
        applied.put(cell, kept);
        try {
            cell.getOverlay().clear();
            if (kept) {
                cell.getOverlay().add(new Badge());
                cell.setAlpha(0.6f);
            } else {
                cell.setAlpha(1f);
            }
        } catch (Throwable ignore) {
        }
    }

    private static final class Badge extends Drawable {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF badge = new RectF();

        @Override
        public void draw(Canvas canvas) {
            final Rect bounds = getBounds();
            final float size = AndroidUtilities.dp(18);
            final float pad = AndroidUtilities.dp(4);
            badge.set(bounds.right - size - pad, bounds.top + pad, bounds.right - pad, bounds.top + pad + size);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xCC111111);
            canvas.drawRoundRect(badge, size / 2f, size / 2f, paint);

            paint.setColor(0xFFFFFFFF);
            paint.setTextSize(AndroidUtilities.dp(11));
            paint.setTextAlign(Paint.Align.CENTER);
            final Paint.FontMetrics metrics = paint.getFontMetrics();
            final float centerY = badge.centerY() - (metrics.ascent + metrics.descent) / 2f;
            canvas.drawText("\uD83D\uDDD1", badge.centerX(), centerY, paint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}

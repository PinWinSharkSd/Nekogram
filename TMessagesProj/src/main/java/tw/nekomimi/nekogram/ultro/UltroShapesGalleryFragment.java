package tw.nekomimi.nekogram.ultro;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;

/**
 * MOD BY @ULTRO_N - the style gallery.
 *
 * Every style is drawn as a tiny chat of its own: the style's background, one incoming and one
 * outgoing bubble in the style's own colours, and the style name under it. Tapping a cell picks
 * that style.
 */
public class UltroShapesGalleryFragment extends BaseFragment {

    private static GalleryView current;

    public static void refreshGallery() {
        final GalleryView view = current;
        if (view != null) {
            view.post(view::invalidate);
        }
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(org.telegram.messenger.R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("كل الستايلات");
        actionBar.setOccupyStatusBar(!AndroidUtilities.isTablet());
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        final FrameLayout layout = new FrameLayout(context);
        layout.setBackgroundColor(0xff0b0e12);
        final GalleryView gallery = new GalleryView(context);
        current = gallery;
        layout.addView(gallery, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        fragmentView = layout;
        return fragmentView;
    }

    @SuppressLint("ViewConstructor")
    private static class GalleryView extends View {

        private static final int COLUMNS = 2;

        private final Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bubbleTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cell = new RectF();

        GalleryView(Context context) {
            super(context);
            namePaint.setTextSize(AndroidUtilities.dp(11));
            namePaint.setTextAlign(Paint.Align.CENTER);
            hintPaint.setTextSize(AndroidUtilities.dp(11));
            hintPaint.setTextAlign(Paint.Align.CENTER);
            hintPaint.setColor(0xff8fa4bd);
            selectionPaint.setStyle(Paint.Style.STROKE);
            selectionPaint.setStrokeWidth(AndroidUtilities.dp(2));
            selectionPaint.setColor(0xff4aa3ff);
            bubbleTextPaint.setTextSize(AndroidUtilities.dp(7));
            bubbleTextPaint.setTextAlign(Paint.Align.CENTER);
        }

        private int cellHeight() {
            final int rows = (UltroStyles.count() + COLUMNS - 1) / COLUMNS;
            return Math.max(AndroidUtilities.dp(56), (getHeight() - AndroidUtilities.dp(34)) / rows);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int width = getWidth();
            final int cellHeight = cellHeight();
            final int cellWidth = width / COLUMNS;
            canvas.drawText("اضغط على أي ستايل عشان تختاره", width / 2f, AndroidUtilities.dp(20), hintPaint);

            for (int i = 0; i < UltroStyles.count(); i++) {
                final int column = i % COLUMNS;
                final int row = i / COLUMNS;
                final float left = column * cellWidth;
                final float top = AndroidUtilities.dp(30) + row * cellHeight;
                cell.set(left + AndroidUtilities.dp(3), top,
                        left + cellWidth - AndroidUtilities.dp(3), top + cellHeight - AndroidUtilities.dp(4));

                final UltroStyles.Style style = UltroStyles.get(i);

                // the cell is the style's own chat: its background, its two bubbles
                canvas.save();
                final android.graphics.Path clip = new android.graphics.Path();
                clip.addRoundRect(cell, AndroidUtilities.dp(6), AndroidUtilities.dp(6), android.graphics.Path.Direction.CW);
                canvas.clipPath(clip);
                if (style.followTheme) {
                    canvas.drawColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_chat_wallpaper));
                } else {
                    UltroBubblePainter.drawBackground(canvas, getWidth(), getHeight(), style);
                }
                final float bubbleW = cell.width() * 0.62f;
                final float bubbleH = AndroidUtilities.dp(16);
                final float outLeft = cell.right - bubbleW - AndroidUtilities.dp(4);
                final float outTop = cell.top + AndroidUtilities.dp(8);
                final float inLeft = cell.left + AndroidUtilities.dp(4);
                final float inTop = outTop + bubbleH + AndroidUtilities.dp(6);
                UltroBubblePainter.draw(canvas, inLeft, inTop, inLeft + bubbleW, inTop + bubbleH,
                        style, false, AndroidUtilities.density);
                UltroBubblePainter.draw(canvas, outLeft, outTop, outLeft + bubbleW, outTop + bubbleH,
                        style, true, AndroidUtilities.density);
                bubbleTextPaint.setColor(UltroBubblePainter.textColor(style, false));
                canvas.drawText("واردة", inLeft + bubbleW / 2f, inTop + bubbleH / 2f + AndroidUtilities.dp(3), bubbleTextPaint);
                bubbleTextPaint.setColor(UltroBubblePainter.textColor(style, true));
                canvas.drawText("صادرة", outLeft + bubbleW / 2f, outTop + bubbleH / 2f + AndroidUtilities.dp(3), bubbleTextPaint);
                canvas.restore();

                if (UltroBubbles.style == i) {
                    canvas.drawRoundRect(cell, AndroidUtilities.dp(6), AndroidUtilities.dp(6), selectionPaint);
                }

                namePaint.setColor(UltroBubbles.style == i ? 0xff4aa3ff : 0xffdfe8f2);
                canvas.drawText(UltroStyles.shortName(i), cell.centerX(), cell.bottom + AndroidUtilities.dp(11), namePaint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() != MotionEvent.ACTION_UP) {
                return true;
            }
            final int cellWidth = getWidth() / COLUMNS;
            final int cellHeight = cellHeight();
            final int column = (int) (event.getX() / cellWidth);
            final int row = (int) ((event.getY() - AndroidUtilities.dp(30)) / cellHeight);
            final int index = row * COLUMNS + column;
            if (index >= 0 && index < UltroStyles.count()) {
                UltroBubbles.style = index;
                UltroBubbles.save();
                UltroBubbles.notifyChanged();
                invalidate();
            }
            return true;
        }
    }
}

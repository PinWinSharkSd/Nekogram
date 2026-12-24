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
import org.telegram.ui.ActionBar.Theme;

/**
 * MOD BY @ULTRO_N - the shape gallery.
 *
 * One screen with every shape as a small live preview drawn by the same bubble drawable the chat
 * uses. Tapping a cell picks that shape.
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
        actionBar.setTitle("كل الأشكال");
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
        layout.setBackgroundColor(0xff101418);
        final GalleryView gallery = new GalleryView(context);
        current = gallery;
        layout.addView(gallery, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        fragmentView = layout;
        return fragmentView;
    }

    @SuppressLint("ViewConstructor")
    private static class GalleryView extends View {

        private static final int COLUMNS = 3;
        private static final int ROWS = 8;

        private final Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint backdropPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hairlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path hairlinePath = new android.graphics.Path();
        private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cell = new RectF();

        GalleryView(Context context) {
            super(context);
            namePaint.setTextSize(AndroidUtilities.dp(10));
            namePaint.setTextAlign(Paint.Align.CENTER);
            hintPaint.setTextSize(AndroidUtilities.dp(11));
            hintPaint.setTextAlign(Paint.Align.CENTER);
            hintPaint.setColor(0xff8fa4bd);
            selectionPaint.setStyle(Paint.Style.STROKE);
            selectionPaint.setStrokeWidth(AndroidUtilities.dp(1.5f));
            selectionPaint.setColor(0xff4aa3ff);
            // the gallery is about the shape, so every preview sits on the same neutral light
            // backdrop and uses the same bubble colour: a dark shape can never sink into a dark
            // background here.
            backdropPaint.setColor(0xffeef2f7);
            hairlinePaint.setStyle(Paint.Style.STROKE);
            hairlinePaint.setStrokeWidth(Math.max(1f, AndroidUtilities.dp(1)));
            hairlinePaint.setColor(0x33000000);
        }

        private int cellHeight() {
            return Math.max(AndroidUtilities.dp(46), (getHeight() - AndroidUtilities.dp(30)) / ROWS);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int width = getWidth();
            final int cellHeight = cellHeight();
            final int cellWidth = width / COLUMNS;
            hintPaint.setColor(0xff8fa4bd);
            canvas.drawText("اضغط على أي شكل عشان تختاره", width / 2f, AndroidUtilities.dp(20), hintPaint);

            for (int i = 0; i < UltroShapes.count(); i++) {
                final int column = i % COLUMNS;
                final int row = i / COLUMNS;
                final float left = column * cellWidth;
                final float top = AndroidUtilities.dp(34) + row * cellHeight;
                cell.set(left + AndroidUtilities.dp(3), top,
                        left + cellWidth - AndroidUtilities.dp(3), top + cellHeight - AndroidUtilities.dp(3));

                canvas.drawRoundRect(cell, AndroidUtilities.dp(6), AndroidUtilities.dp(6), backdropPaint);
                if (UltroBubbles.shape == i) {
                    canvas.drawRoundRect(cell, AndroidUtilities.dp(6), AndroidUtilities.dp(6), selectionPaint);
                }

                final int bubbleWidth = (int) (cell.width() - AndroidUtilities.dp(12));
                final int bubbleHeight = Math.min(AndroidUtilities.dp(32), (int) cell.height() - AndroidUtilities.dp(16));
                final int bubbleLeft = (int) (cell.left + AndroidUtilities.dp(6));
                final int bubbleTop = (int) (cell.top + AndroidUtilities.dp(4));
                final UltroShapes.Def def = UltroShapes.get(i);
                UltroBubblePainter.draw(canvas, bubbleLeft, bubbleTop, bubbleLeft + bubbleWidth, bubbleTop + bubbleHeight,
                        def, 0xff26323f, false, AndroidUtilities.density);
                UltroBubblePainter.buildPath(hairlinePath, bubbleLeft, bubbleTop, bubbleLeft + bubbleWidth, bubbleTop + bubbleHeight,
                        def, false, AndroidUtilities.density);
                if (!hairlinePath.isEmpty()) {
                    canvas.drawPath(hairlinePath, hairlinePaint);
                }

                namePaint.setColor(UltroBubbles.shape == i ? 0xff1a73e8 : 0xff33465c);
                canvas.drawText(UltroShapes.shortName(i), cell.centerX(),
                        cell.bottom - AndroidUtilities.dp(1), namePaint);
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
            final int row = (int) ((event.getY() - AndroidUtilities.dp(34)) / cellHeight);
            final int index = row * COLUMNS + column;
            if (index >= 0 && index < UltroShapes.count()) {
                UltroBubbles.shape = index;
                UltroBubbles.save();
                UltroBubbles.notifyChanged();
                invalidate();
            }
            return true;
        }
    }
}

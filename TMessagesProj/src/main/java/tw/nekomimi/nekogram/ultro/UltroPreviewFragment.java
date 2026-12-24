package tw.nekomimi.nekogram.ultro;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

/**
 * MOD BY @ULTRO_N - a chat preview drawn by the app itself.
 *
 * The bubbles here are the real MessageDrawable instances the chat uses, so what this screen shows
 * is exactly what a message looks like with the shape that is set now.
 */
public class UltroPreviewFragment extends BaseFragment {

    private static PreviewView current;

    /** Redraws the open preview after a setting changes, so a shape switch shows at once. */
    public static void refreshPreview() {
        final PreviewView view = current;
        if (view != null) {
            view.post(view::invalidate);
        }
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(org.telegram.messenger.R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("معاينة الفقاعات");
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
        layout.setBackgroundColor(0xff0e1420);
        final PreviewView preview = new PreviewView(context);
        current = preview;
        layout.addView(preview, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        fragmentView = layout;
        return fragmentView;
    }

    @SuppressLint("ViewConstructor")
    private static class PreviewView extends View {

        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint timePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final String[] inTexts = {
                "الرسالة دي واردة بالشكل الجديد",
                "و دي كمان، شكل تاني خالص",
                "لو الشكل عجبك قولهالي"
        };
        private final String[] outTexts = {
                "و الرسالة دي صادرة",
                "الزجاج بيبان على الخلفية",
                "تمام كده؟"
        };

        PreviewView(Context context) {
            super(context);
            textPaint.setTextSize(AndroidUtilities.dp(15));
            textPaint.setTextAlign(Paint.Align.RIGHT);
            timePaint.setTextSize(AndroidUtilities.dp(11));
            timePaint.setTextAlign(Paint.Align.RIGHT);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int w = getWidth();
            final int h = getHeight();
            final UltroStyles.Style style = UltroBubbles.current();
            if (style.followTheme) {
                // the app's own theme: its wallpaper colour and its own bubble drawables
                backgroundPaint.setShader(null);
                backgroundPaint.setColor(Theme.getColor(Theme.key_chat_wallpaper));
            } else {
                UltroBubblePainter.drawBackground(canvas, w, h, style);
            }
            if (!style.followTheme) {
                backgroundPaint.setShader(null);
            }
            canvas.drawRect(0, 0, w, h, backgroundPaint);
            backgroundPaint.setShader(null);

            // the shape this screen is showing, so a screenshot names its own shape
            final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            labelPaint.setTextSize(AndroidUtilities.dp(13));
            labelPaint.setTextAlign(Paint.Align.CENTER);
            labelPaint.setColor(Theme.isCurrentThemeDark() ? 0xffdfe8f2 : 0xff3a4a5c);
            final int shown = UltroBubbles.currentStyle();
            canvas.drawText(UltroStyles.name(shown) + "  #" + shown, w / 2f, AndroidUtilities.dp(18), labelPaint);

            int top = AndroidUtilities.dp(30);
            for (int i = 0; i < inTexts.length; i++) {
                top = drawBubble(canvas, inTexts[i], false, top, w);
                top = drawBubble(canvas, outTexts[i], true, top, w);
            }
        }

        private int drawBubble(Canvas canvas, String text, boolean out, int top, int width) {
            final float textWidth = textPaint.measureText(text);
            final int bubbleWidth = (int) Math.min(width - AndroidUtilities.dp(70), textWidth + AndroidUtilities.dp(40));
            final int bubbleHeight = AndroidUtilities.dp(54);
            final int left = out ? width - bubbleWidth - AndroidUtilities.dp(10) : AndroidUtilities.dp(10);

            final UltroStyles.Style style = UltroBubbles.current();
            if (style.followTheme) {
                // the theme's own bubble, so a screenshot shows exactly what that theme does
                final org.telegram.ui.ActionBar.MessageDrawable drawable =
                        out ? Theme.chat_msgOutDrawable : Theme.chat_msgInDrawable;
                if (drawable != null) {
                    drawable.setBounds(left, top, left + bubbleWidth, top + bubbleHeight);
                    drawable.draw(canvas);
                }
            } else {
                UltroBubblePainter.draw(canvas, left, top, left + bubbleWidth, top + bubbleHeight,
                        style, out, AndroidUtilities.density);
            }

            textPaint.setColor(UltroBubblePainter.textColor(UltroBubbles.current(), out));
            canvas.drawText(text, left + bubbleWidth - AndroidUtilities.dp(14), top + AndroidUtilities.dp(26), textPaint);

            timePaint.setColor(Theme.getColor(out ? Theme.key_chat_outTimeText : Theme.key_chat_inTimeText));
            canvas.drawText("٩:٤١", left + bubbleWidth - AndroidUtilities.dp(14),
                    top + bubbleHeight - AndroidUtilities.dp(9), timePaint);

            return top + bubbleHeight + AndroidUtilities.dp(14);
        }
    }
}

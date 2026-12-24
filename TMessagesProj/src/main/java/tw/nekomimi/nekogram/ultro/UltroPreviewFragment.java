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
import org.telegram.ui.ActionBar.MessageDrawable;
import org.telegram.ui.ActionBar.Theme;

/**
 * MOD BY @ULTRO_N - a chat preview drawn by the app itself.
 *
 * The bubbles here are the real MessageDrawable instances the chat uses, so what this screen shows
 * is exactly what a message looks like with the shape and glass settings that are set now.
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
            backgroundPaint.setShader(new LinearGradient(0, 0, w, h,
                    new int[]{0xff14263c, 0xff35204a, 0xff0f3536}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, backgroundPaint);
            backgroundPaint.setShader(null);

            int top = AndroidUtilities.dp(24);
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

            final MessageDrawable drawable = out ? Theme.chat_msgOutDrawable : Theme.chat_msgInDrawable;
            if (drawable != null) {
                drawable.setBounds(left, top, left + bubbleWidth, top + bubbleHeight);
                drawable.draw(canvas);
            } else {
                final Paint fallback = new Paint(Paint.ANTI_ALIAS_FLAG);
                fallback.setColor(out ? 0xff2b5278 : 0xff1c2a3a);
                canvas.drawRoundRect(left, top, left + bubbleWidth, top + bubbleHeight,
                        AndroidUtilities.dp(16), AndroidUtilities.dp(16), fallback);
            }

            textPaint.setColor(Theme.getColor(out ? Theme.key_chat_messageTextOut : Theme.key_chat_messageTextIn));
            canvas.drawText(text, left + bubbleWidth - AndroidUtilities.dp(14), top + AndroidUtilities.dp(26), textPaint);

            timePaint.setColor(Theme.getColor(out ? Theme.key_chat_outTimeText : Theme.key_chat_inTimeText));
            canvas.drawText("٩:٤١", left + bubbleWidth - AndroidUtilities.dp(14),
                    top + bubbleHeight - AndroidUtilities.dp(9), timePaint);

            return top + bubbleHeight + AndroidUtilities.dp(14);
        }
    }
}

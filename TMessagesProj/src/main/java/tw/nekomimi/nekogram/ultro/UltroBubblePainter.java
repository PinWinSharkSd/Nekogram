package tw.nekomimi.nekogram.ultro;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import androidx.core.graphics.ColorUtils;

/**
 * MOD BY @ULTRO_N - the one place a message style is painted.
 *
 * The chat cell, the gallery and the preview all call this, so what the gallery shows is what a
 * message looks like. Everything is plain canvas drawing with no platform effect, so Android 9 and
 * a newer version produce the same pixels.
 *
 * The silhouette comes from the style's own geometry: four independent corner radii, an optional
 * tail with its own length, and an inset that shrinks the bubble inside the space it is given.
 */
public final class UltroBubblePainter {

    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF rect = new RectF();
    private static final Path path = new Path();
    private static final float[] radii = new float[8];

    private UltroBubblePainter() {
    }

    public static void buildPath(Path out, float left, float top, float right, float bottom,
                                 UltroStyles.Style style, boolean isOut, float density) {
        out.rewind();
        if (style == null || style.noBubble) {
            return;
        }
        if (right - left <= 6 * density || bottom - top <= 6 * density) {
            return;
        }
        rect.set(left, top, right, bottom);
        final float half = Math.min(rect.width(), rect.height()) / 2f;

        final float main = style.pill ? half : style.radiusDp * density;
        final float second = style.pill ? half : (style.radius2Dp > 0 ? style.radius2Dp * density : main);

        float tl = main, tr = main, bl = main, br = main;
        switch (style.cornerMode) {
            case UltroStyles.CORNERS_TAIL_SMALL:
                if (isOut) {
                    br = second;
                } else {
                    bl = second;
                }
                break;
            case UltroStyles.CORNERS_BOTTOM_SMALL:
                bl = second;
                br = second;
                break;
            case UltroStyles.CORNERS_TOP_SMALL:
                tl = second;
                tr = second;
                break;
            case UltroStyles.CORNERS_OPPOSITE_SMALL:
                if (isOut) {
                    tl = second;
                } else {
                    tr = second;
                }
                break;
            default:
                break;
        }

        tl = Math.min(tl, half);
        tr = Math.min(tr, half);
        bl = Math.min(bl, half);
        br = Math.min(br, half);

        radii[0] = tl;
        radii[1] = tl;
        radii[2] = tr;
        radii[3] = tr;
        radii[4] = br;
        radii[5] = br;
        radii[6] = bl;
        radii[7] = bl;
        out.addRoundRect(rect, radii, Path.Direction.CW);

        if (style.tail == UltroStyles.TAIL_NONE || style.tailSizeDp <= 0) {
            return;
        }
        final float size = style.tailSizeDp * density;
        if (isOut) {
            out.moveTo(rect.right - Math.max(tl * 0.5f, 2 * density), rect.bottom - density);
            out.lineTo(rect.right + size * 0.8f, rect.bottom + size);
            out.lineTo(rect.right - Math.max(br, 2 * density), rect.bottom);
        } else {
            out.moveTo(rect.left + Math.max(tr * 0.5f, 2 * density), rect.bottom - density);
            out.lineTo(rect.left - size * 0.8f, rect.bottom + size);
            out.lineTo(rect.left + Math.max(bl, 2 * density), rect.bottom);
        }
        out.close();
    }

    public static void draw(Canvas canvas, float left, float top, float right, float bottom,
                            UltroStyles.Style style, boolean isOut, float density) {
        if (style == null || style.noBubble) {
            return;
        }
        buildPath(path, left, top, right, bottom, style, isOut, density);
        if (path.isEmpty()) {
            return;
        }
        final int body = isOut ? style.outColor : style.inColor;

        if (style.shadow) {
            shadow.setStyle(Paint.Style.FILL);
            shadow.setShader(null);
            shadow.setColor(0x33000000);
            canvas.save();
            canvas.translate(0, 2 * density);
            canvas.drawPath(path, shadow);
            canvas.restore();
        }

        fill.setStyle(Paint.Style.FILL);
        if (style.gradient == 1 && isOut) {
            fill.setShader(new LinearGradient(left, top, right, bottom,
                    0xffa033ff, 0xffe24aa2, Shader.TileMode.CLAMP));
        } else if (style.gradient == 2 && isOut) {
            fill.setShader(new LinearGradient(0, top, 0, bottom,
                    ColorUtils.blendARGB(body, Color.WHITE, 0.22f), body, Shader.TileMode.CLAMP));
        } else {
            fill.setShader(null);
            fill.setColor(body);
        }
        canvas.drawPath(path, fill);

        if (style.borderDp > 0) {
            border.setStyle(Paint.Style.STROKE);
            border.setShader(null);
            border.setStrokeWidth(style.borderDp * density);
            border.setColor(style.borderColor);
            canvas.drawPath(path, border);
        }
        fill.setShader(null);
    }

    /** Draws the chat ground of a style: one flat colour, or a soft diagonal gradient. */
    public static void drawBackground(Canvas canvas, float width, float height, UltroStyles.Style style) {
        if (style == null) {
            return;
        }
        fill.setStyle(Paint.Style.FILL);
        if (style.background != style.backgroundEnd) {
            fill.setShader(new LinearGradient(0, 0, width, height,
                    style.background, style.backgroundEnd, Shader.TileMode.CLAMP));
        } else {
            fill.setShader(null);
            fill.setColor(style.background);
        }
        canvas.drawRect(0, 0, width, height, fill);
        fill.setShader(null);
    }

    public static int textColor(UltroStyles.Style style, boolean isOut) {
        if (style == null) {
            return Color.WHITE;
        }
        return isOut ? style.outText : style.inText;
    }
}

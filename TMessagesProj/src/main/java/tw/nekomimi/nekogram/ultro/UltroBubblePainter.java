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
 * MOD BY @ULTRO_N - the one place a bubble shape is painted.
 *
 * The chat cell, the gallery and the preview all call this, so what the gallery shows is what a
 * message looks like. Everything is plain canvas drawing with no platform effect, so Android 9 and
 * a newer version produce the same pixels.
 */
public final class UltroBubblePainter {

    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF rect = new RectF();
    private static final Path path = new Path();

    private UltroBubblePainter() {
    }

    /** Builds the silhouette of a shape into {@code out}. Returns the bounds it used. */
    public static void buildPath(Path out, float left, float top, float right, float bottom,
                                 UltroShapes.Def def, boolean isOut, float density) {
        out.rewind();
        if (right - left <= 6 * density || bottom - top <= 6 * density) {
            return;
        }
        rect.set(left, top, right, bottom);
        final float half = Math.min(rect.width(), rect.height()) / 2f;
        float radius = def.pill ? half : def.radiusDp * density;
        if (radius > half) {
            radius = half;
        }
        out.addRoundRect(rect, radius, radius, Path.Direction.CW);
        if (def.tail == UltroShapes.TAIL_NONE) {
            return;
        }
        final float size = (def.tail == UltroShapes.TAIL_BIG ? 13 : 7) * density;
        final boolean fromBottom = def.tail != UltroShapes.TAIL_TOP;
        final float y = fromBottom ? rect.bottom : rect.top;
        final float direction = fromBottom ? 1 : -1;
        if (isOut) {
            out.moveTo(rect.right - radius * 0.5f, y - direction * density);
            out.lineTo(rect.right + size * 0.7f, y + direction * size);
            out.lineTo(rect.right - radius, y);
        } else {
            out.moveTo(rect.left + radius * 0.5f, y - direction * density);
            out.lineTo(rect.left - size * 0.7f, y + direction * size);
            out.lineTo(rect.left + radius, y);
        }
        out.close();
    }

    public static void draw(Canvas canvas, float left, float top, float right, float bottom,
                            UltroShapes.Def def, int color, boolean isOut, float density) {
        buildPath(path, left, top, right, bottom, def, isOut, density);
        if (path.isEmpty()) {
            return;
        }

        int body = color;
        if (def.darker) {
            body = ColorUtils.blendARGB(color, Color.BLACK, 0.22f);
        } else if (def.lighter) {
            body = ColorUtils.blendARGB(color, Color.WHITE, 0.18f);
        }

        if (def.shadow) {
            shadow.setStyle(Paint.Style.FILL);
            shadow.setShader(null);
            shadow.setColor(0x33000000);
            canvas.save();
            canvas.translate(0, 2 * density);
            canvas.drawPath(path, shadow);
            canvas.restore();
        }

        fill.setStyle(Paint.Style.FILL);
        if (def.gradient != 0) {
            final int other = def.gradient > 0
                    ? ColorUtils.blendARGB(body, Color.WHITE, 0.24f)
                    : ColorUtils.blendARGB(body, Color.BLACK, 0.30f);
            fill.setShader(new LinearGradient(0, top, 0, bottom, other, body, Shader.TileMode.CLAMP));
        } else {
            fill.setShader(null);
            fill.setColor(def.faint ? ColorUtils.setAlphaComponent(body, 52) : body);
        }
        canvas.drawPath(path, fill);

        if (def.borderDp > 0) {
            border.setStyle(Paint.Style.STROKE);
            border.setShader(null);
            border.setStrokeWidth(def.borderDp * density);
            border.setColor(ColorUtils.blendARGB(body, Color.WHITE, 0.45f));
            canvas.drawPath(path, border);
        }
        fill.setShader(null);
    }
}

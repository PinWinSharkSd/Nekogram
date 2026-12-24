package tw.nekomimi.nekogram.ultro;

import android.content.SharedPreferences;
import android.graphics.Rect;

import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;

/**
 * MOD BY @ULTRO_N - bubble shapes and the glass look.
 *
 * The shape and the glass are drawn by hand instead of being taken from a platform effect, so
 * every Android version from 9 up draws the same thing: no API level decides how a bubble looks,
 * and no device needs its own build.
 */
public final class UltroBubbles {

    public static final int SHAPE_DEFAULT = 0;
    public static final int SHAPE_ROUND = 1;
    public static final int SHAPE_SQUARE = 2;
    public static final int SHAPE_NO_TAIL = 3;

    public static final String[] SHAPE_NAMES = {"افتراضي", "مدوّر", "مربّع", "بدون ذيل"};
    public static final String[] SHAPE_DESCRIPTIONS = {
            "شكل تيليجرام الأصلي، بذيل",
            "زوايا كاملة، من غير ذيل",
            "زوايا صغيرة ٢dp، من غير ذيل",
            "زوايا ١٦dp، من غير ذيل"
    };

    public static int shape = SHAPE_DEFAULT;
    public static boolean glass = false;
    public static int radiusDp = 16;
    public static float transparency = 0.80f;

    private static boolean loaded;

    private UltroBubbles() {
    }

    private static SharedPreferences prefs() {
        return MessagesController.getGlobalMainSettings();
    }

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            final SharedPreferences p = prefs();
            shape = p.getInt("ultroBubbleShape", SHAPE_DEFAULT);
            glass = p.getBoolean("ultroBubbleGlass", false);
            radiusDp = p.getInt("ultroBubbleRadius", 16);
            transparency = p.getFloat("ultroBubbleTransparency", 0.80f);
        } catch (Throwable ignored) {
            // Read from the drawing path: a settings failure must never break drawing.
        }
    }

    public static void save() {
        try {
            prefs().edit()
                    .putInt("ultroBubbleShape", shape)
                    .putBoolean("ultroBubbleGlass", glass)
                    .putInt("ultroBubbleRadius", radiusDp)
                    .putFloat("ultroBubbleTransparency", transparency)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isCustomShape() {
        ensureLoaded();
        return shape != SHAPE_DEFAULT;
    }

    public static boolean isGlass() {
        ensureLoaded();
        return glass;
    }

    /** Corner radius in pixels for the shape that is set, for a bubble of these bounds. */
    public static float radiusFor(float dpUnit, Rect bounds, int padding) {
        ensureLoaded();
        final int width = bounds.width() - padding * 2;
        final int height = bounds.height() - padding * 2;
        if (width <= 0 || height <= 0) {
            return 0;
        }
        switch (shape) {
            case SHAPE_ROUND:
                return Math.min(width, height) / 2f;
            case SHAPE_SQUARE:
                return Math.max(1f, 2f * dpUnit);
            default:
                return Math.max(6, radiusDp) * dpUnit;
        }
    }

    public static void notifyChanged() {
        try {
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                if (UserConfig.getInstance(a).isClientActivated()) {
                    NotificationCenter.getInstance(a).postNotificationName(
                            NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}

package tw.nekomimi.nekogram.ultro;

import android.content.SharedPreferences;
import android.graphics.Rect;

import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;

/**
 * MOD BY @ULTRO_N - bubble shapes.
 *
 * The shape is a rounded rectangle the app draws itself, so every Android version from 9 up
 * draws the same thing: no API level decides how a bubble looks and no device needs its own build.
 */
public final class UltroBubbles {

    public static final int SHAPE_NO_TAIL = 0;
    public static final int SHAPE_ROUND = 1;
    public static final int SHAPE_SQUARE = 2;

    public static final String[] SHAPE_NAMES = {"بدون ذيل", "مدوّر", "مربّع"};
    public static final String[] SHAPE_DESCRIPTIONS = {
            "زوايا كبيرة و من غير ذيل",
            "زوايا كاملة، الفقاعة بتبقى بيضاوية",
            "زوايا صغيرة ٢dp"
    };

    public static int shape = SHAPE_NO_TAIL;
    public static int radiusDp = 20;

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
            shape = p.getInt("ultroBubbleShape", SHAPE_NO_TAIL);
            if (shape < SHAPE_NO_TAIL || shape > SHAPE_SQUARE) {
                // an older build could store a shape that no longer exists
                shape = SHAPE_NO_TAIL;
            }
            radiusDp = p.getInt("ultroBubbleRadius", 20);
        } catch (Throwable ignored) {
            // Read from the drawing path: a settings failure must never break drawing.
        }
    }

    public static void save() {
        try {
            prefs().edit()
                    .putInt("ultroBubbleShape", shape)
                    .putInt("ultroBubbleRadius", radiusDp)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean hasShape() {
        ensureLoaded();
        return true;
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

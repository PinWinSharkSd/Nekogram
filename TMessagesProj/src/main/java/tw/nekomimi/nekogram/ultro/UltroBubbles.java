package tw.nekomimi.nekogram.ultro;

import android.content.SharedPreferences;

import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;

/**
 * MOD BY @ULTRO_N - bubble shapes.
 *
 * The chosen shape is an index into {@link UltroShapes}. Every shape is a path the app builds
 * itself, so an Android 9 phone and a newer one draw the same bubble. Only the classic shape falls
 * through to Telegram's own path.
 */
public final class UltroBubbles {

    /** The shape the user picked. */
    public static int shape = 1;

    /** Set while the gallery draws one cell, so a cell can show a shape without choosing it. */
    public static int previewShape = -1;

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
            shape = prefs().getInt("ultroBubbleShape", 1);
            if (shape < 0 || shape >= UltroShapes.count()) {
                shape = 1;
            }
        } catch (Throwable ignored) {
            // Read from the drawing path: a settings failure must never break drawing.
        }
    }

    public static void save() {
        try {
            prefs().edit().putInt("ultroBubbleShape", shape).apply();
        } catch (Throwable ignored) {
        }
    }

    /** The shape being drawn right now: the gallery's cell shape wins while it draws. */
    public static int currentShape() {
        ensureLoaded();
        return previewShape >= 0 ? previewShape : shape;
    }

    public static boolean hasShape() {
        return currentShape() != 0;
    }

    public static UltroShapes.Def current() {
        return UltroShapes.get(currentShape());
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

package tw.nekomimi.nekogram.ultro;

import android.content.SharedPreferences;

import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;

/**
 * MOD BY @ULTRO_N - the chosen message style.
 *
 * The style is an index into {@link UltroStyles}. It drives the bubble colours, the text colours,
 * the shape and, in the preview and the gallery, the chat background. Every style is drawn by hand,
 * so the same APK looks the same on Android 9 and on newer versions.
 */
public final class UltroBubbles {

    /** The style the user picked. */
    public static int style = 0;

    /** Set while the gallery draws one cell, so a cell can show a style without choosing it. */
    public static int previewStyle = -1;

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
            style = prefs().getInt("ultroStyle", 0);
            if (style < 0 || style >= UltroStyles.count()) {
                style = 0;
            }
        } catch (Throwable ignored) {
            // Read from the drawing path: a settings failure must never break drawing.
        }
    }

    public static void save() {
        try {
            prefs().edit().putInt("ultroStyle", style).apply();
        } catch (Throwable ignored) {
        }
    }

    public static int currentStyle() {
        ensureLoaded();
        return previewStyle >= 0 ? previewStyle : style;
    }

    /** False when the style is simply the app theme, which Telegram draws itself. */
    public static boolean hasShape() {
        return !current().followTheme;
    }

    public static UltroStyles.Style current() {
        return UltroStyles.get(currentStyle());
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

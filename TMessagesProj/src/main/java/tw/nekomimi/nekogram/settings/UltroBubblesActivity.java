package tw.nekomimi.nekogram.settings;

import android.view.View;

import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.ThemeActivity;

import java.util.ArrayList;

import tw.nekomimi.nekogram.ultro.UltroBubbles;
import tw.nekomimi.nekogram.ultro.UltroPreviewFragment;
import tw.nekomimi.nekogram.ultro.UltroShapesGalleryFragment;
import tw.nekomimi.nekogram.ultro.UltroStyles;

/**
 * MOD BY @ULTRO_N - the bubble style.
 *
 * The first row is the way back: "الأصلي" hands the message back to Telegram and the theme the user
 * picked, with every built-in theme untouched. The second block opens Telegram's own theme screen,
 * so the themes are still where they always were. Below that, the gallery with every style as a
 * live preview, and a full chat preview of the style that is picked.
 */
public class UltroBubblesActivity extends BaseNekoSettingsActivity {

    private final int currentRow = rowId++;
    private final int originalRow = rowId++;
    private final int galleryRow = rowId++;
    private final int themesRow = rowId++;
    private final int previewRow = rowId++;

    @Override
    protected String getActionBarTitle() {
        return "ستايل الرسائل";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        UltroBubbles.ensureLoaded();
        final boolean isOriginal = UltroBubbles.style == 0;

        items.add(UItem.asHeader("الستايل الحالي"));
        items.add(TextSettingsCellFactory.of(currentRow, UltroStyles.name(UltroBubbles.style), isOriginal ? "الأصلي" : "مخصص"));
        items.add(UItem.asShadow(UltroStyles.description(UltroBubbles.style)));

        items.add(UItem.asButton(originalRow, "الرجوع للأصلي", isOriginal ? "مختار" : "اضغط للرجوع"));
        items.add(UItem.asShadow("الأصلي يعني تليجرام يرسم الرسايل بنفسه: الفقاعات و الخلفية و الألوان من الثيم المختار في التطبيق، زي قبل أي ستايل."));

        items.add(UItem.asHeader("الستايلات"));
        items.add(UItem.asButton(galleryRow, "كل الستايلات", String.valueOf(UltroStyles.count())));
        items.add(UItem.asShadow("كل ستايل معروض على خلفية الشات بتاعته، و الفرق بينهم في شكل الفقاعة نفسها: الزوايا، الذيل، الفراغ، الحد و الظل — مش اللون بس. اضغط على أي ستايل عشان تختاره، و أول خانة هي الأصلي."));

        items.add(UItem.asHeader("ثيمات تليجرام"));
        items.add(TextSettingsCellFactory.of(themesRow, "ثيمات التطبيق", "زي الأصل"));
        items.add(UItem.asShadow("شاشة الثيمات الأصلية بكل الثيمات المدمجة. الستايل بيغيّر شكل الفقاعة بس، و الثيم بيفضل يحكم الألوان و الخلفية."));

        items.add(UItem.asHeader("معاينة"));
        items.add(UItem.asButton(previewRow, "شوف الشكل على شات"));
        items.add(UItem.asShadow("المعاينة بترسم الفقاعات بنفس الكود اللي الشات بيستخدمه، صادرة و واردة."));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        if (item.id == originalRow) {
            selectOriginal();
        } else if (item.id == galleryRow) {
            presentFragment(new UltroShapesGalleryFragment());
        } else if (item.id == themesRow) {
            // MOD BY @ULTRO_N - THEME_TYPE_BASIC is the chat appearance screen: it draws chat
            // wallpapers, and with no wallpaper to draw it throws while painting (a fresh install
            // with no account). THEME_TYPE_THEMES_BROWSER is the theme list itself, and it is the
            // one Telegram opens from the themes preview, so that is what this row opens now.
            try {
                // Telegram's theme screens draw chat previews out of the signed-in account. With no
                // account there is nothing to draw, and the preview cell throws inside its own
                // onDraw, where no try/catch can reach it. So the screen is only opened when there
                // is an account, and the app can never be taken down from this row.
                if (!org.telegram.messenger.UserConfig.getInstance(org.telegram.messenger.UserConfig.selectedAccount).isClientActivated()) {
                    android.widget.Toast.makeText(getParentActivity(),
                            "ثيمات تليجرام تحتاج حساب مسجّل الدخول", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_THEMES_BROWSER));
            } catch (Throwable t) {
                org.telegram.messenger.FileLog.e("ultro: theme browser failed to open", t);
            }
        } else if (item.id == previewRow) {
            presentFragment(new UltroPreviewFragment());
        }
    }

    private void selectOriginal() {
        UltroBubbles.style = 0;
        UltroBubbles.save();
        UltroBubbles.notifyChanged();
        refresh();
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }
}

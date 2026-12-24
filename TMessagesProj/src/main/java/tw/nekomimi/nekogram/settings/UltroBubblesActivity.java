package tw.nekomimi.nekogram.settings;

import android.view.View;

import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import tw.nekomimi.nekogram.ultro.UltroBubbles;
import tw.nekomimi.nekogram.ultro.UltroPreviewFragment;
import tw.nekomimi.nekogram.ultro.UltroShapes;
import tw.nekomimi.nekogram.ultro.UltroShapesGalleryFragment;

/**
 * MOD BY @ULTRO_N - the bubble shape.
 *
 * One row opens the gallery with every shape as a live preview, one row opens a full chat preview
 * of the shape that is picked. The shapes are drawn by the app, so the same APK looks the same on
 * Android 9 and on newer versions.
 */
public class UltroBubblesActivity extends BaseNekoSettingsActivity {

    private final int shapeRow = rowId++;
    private final int galleryRow = rowId++;
    private final int previewRow = rowId++;

    @Override
    protected String getActionBarTitle() {
        return "شكل الرسائل";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        UltroBubbles.ensureLoaded();

        items.add(UItem.asHeader("الشكل الحالي"));
        items.add(TextSettingsCellFactory.of(shapeRow, UltroShapes.name(UltroBubbles.shape)));
        items.add(UItem.asShadow(UltroShapes.description(UltroBubbles.shape)));

        items.add(UItem.asHeader("الأشكال"));
        items.add(UItem.asButton(galleryRow, "كل الأشكال", String.valueOf(UltroShapes.count())));
        items.add(UItem.asShadow("كل شكل معروض بنفس كلاس الفقاعة اللي الشات بيستخدمه. اضغط على أي شكل عشان تختاره."));

        items.add(UItem.asHeader("معاينة"));
        items.add(UItem.asButton(previewRow, "شوف الشكل على شات"));
        items.add(UItem.asShadow("المعاينة بترسم الفقاعات بنفس الكود اللي الشات بيستخدمه، صادرة و واردة."));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        if (item.id == galleryRow) {
            presentFragment(new UltroShapesGalleryFragment());
        } else if (item.id == previewRow) {
            presentFragment(new UltroPreviewFragment());
        }
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }
}

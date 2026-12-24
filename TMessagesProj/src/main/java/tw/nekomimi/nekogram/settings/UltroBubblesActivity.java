package tw.nekomimi.nekogram.settings;

import android.view.View;
import android.view.ViewGroup;

import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import tw.nekomimi.nekogram.ultro.UltroBubbles;
import tw.nekomimi.nekogram.ultro.UltroPreviewFragment;

/**
 * MOD BY @ULTRO_N - bubble shape and the preview.
 *
 * One screen for the shape of a message. The shape is drawn by the app itself, so the same APK
 * looks the same on Android 9 and on newer versions.
 */
public class UltroBubblesActivity extends BaseNekoSettingsActivity {

    private final int shapeRow = rowId++;
    private final int radiusRow = rowId++;
    private final int previewRow = rowId++;

    @Override
    protected String getActionBarTitle() {
        return "أشكال الرسائل";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        UltroBubbles.ensureLoaded();

        items.add(UItem.asHeader("شكل الفقاعة"));
        items.add(TextSettingsCellFactory.of(shapeRow, "الشكل", UltroBubbles.SHAPE_NAMES[UltroBubbles.shape]));
        items.add(UItem.asShadow(UltroBubbles.SHAPE_DESCRIPTIONS[UltroBubbles.shape] + ". اضغط على الصف عشان تغيّر الشكل."));

        items.add(UItem.asHeader("الزوايا"));
        items.add(TextSettingsCellFactory.of(radiusRow, "نضافة الزوايا", UltroBubbles.radiusDp + "dp"));
        items.add(UItem.asShadow("بتنطبق على شكل بدون ذيل. باقي الأشكال ليها زواياها الخاصة."));

        items.add(UItem.asHeader("معاينة"));
        items.add(UItem.asButton(previewRow, "شوف الشكل على شات"));
        items.add(UItem.asShadow("المعاينة بترسم الفقاعات بنفس الكود اللي الشات بيستخدمه."));
    }

    private UItem switchOf(UItem item) {
        return tap(item);
    }

    private UItem tap(UItem item) {
        final int id = item.id;
        item.bind = view -> {
            View sw = findSwitch(view);
            if (sw != null) {
                sw.setOnClickListener(v -> handleRow(id));
            }
        };
        return item;
    }

    private static View findSwitch(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findSwitch(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
            return null;
        }
        String name = view.getClass().getSimpleName();
        return name.equals("Switch") || name.equals("CheckBox") ? view : null;
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        handleRow(item.id);
    }

    private void handleRow(int id) {
        if (id == shapeRow) {
            UltroBubbles.shape = (UltroBubbles.shape + 1) % UltroBubbles.SHAPE_NAMES.length;
            apply();
        } else if (id == radiusRow) {
            int next = UltroBubbles.radiusDp + 4;
            if (next > 24) {
                next = 10;
            }
            UltroBubbles.radiusDp = next;
            apply();
        } else if (id == previewRow) {
            presentFragment(new UltroPreviewFragment());
        }
    }

    private void apply() {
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

package tw.nekomimi.nekogram.settings;

import android.view.View;

import org.telegram.messenger.ContactsController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;
import java.util.List;

import tw.nekomimi.nekogram.NekoConfig;

/**
 * MOD BY @ULTRO_N - chats where ghost mode is switched off.
 */
public class GhostExceptionsActivity extends BaseNekoSettingsActivity {

    private static final int LIST_START = 1000;

    private final int addRow = rowId++;

    @Override
    protected String getActionBarTitle() {
        return "Ghost exceptions";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Chats that ignore ghost mode"));
        items.add(TextSettingsCellFactory.of(addRow, "Add a chat"));

        List<Long> exceptions = NekoConfig.getGhostExceptions();
        int index = 0;
        for (Long dialogId : exceptions) {
            CharSequence name = getDialogName(dialogId);
            items.add(TextSettingsCellFactory.of(LIST_START + index, name != null ? name : String.valueOf(dialogId), "Tap to remove"));
            index++;
        }
        if (exceptions.isEmpty()) {
            items.add(UItem.asShadow("No chats yet. Ghost mode applies everywhere."));
        } else {
            items.add(UItem.asShadow("In these chats Telegram behaves normally: read receipts, typing and online status are sent."));
        }
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        if (item.id == addRow) {
            showChatPicker();
            return;
        }
        if (item.id >= LIST_START) {
            List<Long> exceptions = NekoConfig.getGhostExceptions();
            int index = item.id - LIST_START;
            if (index >= 0 && index < exceptions.size()) {
                NekoConfig.removeGhostException(exceptions.get(index));
                refresh();
            }
        }
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private CharSequence getDialogName(long dialogId) {
        if (dialogId > 0) {
            TLRPC.User user = getMessagesController().getUser(dialogId);
            if (user == null) {
                return null;
            }
            return ContactsController.formatName(user);
        }
        TLRPC.Chat chat = getMessagesController().getChat(-dialogId);
        if (chat == null) {
            return null;
        }
        return chat.title;
    }

    private void showChatPicker() {
        if (getParentActivity() == null) {
            return;
        }
        ArrayList<TLRPC.Dialog> dialogs = getMessagesController().getAllDialogs();
        final ArrayList<Long> ids = new ArrayList<>();
        final ArrayList<CharSequence> names = new ArrayList<>();
        for (TLRPC.Dialog dialog : dialogs) {
            if (dialog instanceof TLRPC.TL_dialogFolder) {
                continue;
            }
            if (NekoConfig.isGhostException(dialog.id)) {
                continue;
            }
            CharSequence name = getDialogName(dialog.id);
            if (name == null) {
                continue;
            }
            ids.add(dialog.id);
            names.add(name);
            if (names.size() >= 300) {
                break;
            }
        }
        if (names.isEmpty()) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourcesProvider);
        builder.setTitle("Ignore ghost mode in...");
        builder.setItems(names.toArray(new CharSequence[0]), (dialog, which) -> {
            NekoConfig.addGhostException(ids.get(which));
            refresh();
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }
}

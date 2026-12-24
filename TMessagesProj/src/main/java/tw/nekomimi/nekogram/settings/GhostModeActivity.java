package tw.nekomimi.nekogram.settings;

import android.view.View;
import android.view.ViewGroup;

import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import tw.nekomimi.nekogram.NekoConfig;
import tw.nekomimi.nekogram.ghost.GhostModeUtils;

/**
 * MOD BY @ULTRO_N
 *
 * Every option here is a plain switch and every switch applies to all accounts, because the
 * interception happens at the connection layer rather than per account.
 * Long-press a row to lock it, so the master switch leaves that row alone.
 */
public class GhostModeActivity extends BaseNekoSettingsActivity {

    private final int creditsChannelRow = rowId++;

    private final int statusRow = rowId++;
    private final int masterRow = rowId++;

    private final int noReadRow = rowId++;
    private final int noStoriesRow = rowId++;
    private final int noOnlineRow = rowId++;
    private final int noTypingRow = rowId++;
    private final int noUploadRow = rowId++;
    private final int autoOfflineRow = rowId++;
    private final int readOnInteractRow = rowId++;
    private final int antiDeleteRow = rowId++;

    private final int exceptionsRow = rowId++;
    private final int indicatorRow = rowId++;
    private final int bubblesRow = rowId++;

    @Override
    protected String getActionBarTitle() {
        return "MOD BY @ULTRO_N";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("MOD BY @ULTRO_N"));
        items.add(UItem.asShadow("تطوير: دب روسي (@ULTRO_N)"));
        items.add(UItem.asButton(creditsChannelRow, "قناة التحديثات: @ULTRON_S"));

        if (NekoConfig.ghostIndicator) {
            items.add(TextSettingsCellFactory.of(statusRow, "Ghost status", NekoConfig.isGhostActive() ? "active" : "off"));
        }

        items.add(tap(switchOf(UItem.asCheck(masterRow, "Ghost mode", "Turns every option below on or off at once.")
                .setChecked(NekoConfig.ghostMaster))));
        items.add(UItem.asShadow("A locked option keeps its own value when you use this switch."));

        items.add(UItem.asHeader("Ghost options"));
        items.add(tap(switchOf(UItem.asCheck(noReadRow, "Don't read messages", "No read receipts, in private chats, groups and channels.")
                .setChecked(NekoConfig.ghostNoRead)
                .setEnabled(!NekoConfig.ghostLockNoRead))));
        items.add(tap(switchOf(UItem.asCheck(noStoriesRow, "Don't read stories", "No story read marks and no story view counts.")
                .setChecked(NekoConfig.ghostNoReadStories)
                .setEnabled(!NekoConfig.ghostLockNoReadStories))));
        items.add(tap(switchOf(UItem.asCheck(noOnlineRow, "Stay offline", "The app never tells Telegram you are online.")
                .setChecked(NekoConfig.ghostNoOnline)
                .setEnabled(!NekoConfig.ghostLockNoOnline))));
        items.add(tap(switchOf(UItem.asCheck(noTypingRow, "Don't send typing", "Nobody sees \"typing...\" from you.")
                .setChecked(NekoConfig.ghostNoTyping)
                .setEnabled(!NekoConfig.ghostLockNoTyping))));
        items.add(tap(switchOf(UItem.asCheck(noUploadRow, "Hide upload progress", "Nobody sees you uploading a photo, video, file or voice note.")
                .setChecked(NekoConfig.ghostNoUpload)
                .setEnabled(!NekoConfig.ghostLockNoUpload))));
        items.add(tap(switchOf(UItem.asCheck(autoOfflineRow, "Go offline after sending", "Sends an offline status a moment after each message you send.")
                .setChecked(NekoConfig.ghostAutoOffline)
                .setEnabled(!NekoConfig.ghostLockAutoOffline))));
        items.add(tap(switchOf(UItem.asCheck(readOnInteractRow, "Read on interact", "Marks the chat read when you send a message in it, even with read receipts off.")
                .setChecked(NekoConfig.ghostReadOnInteract)
                .setEnabled(!NekoConfig.ghostLockReadOnInteract))));
        items.add(tap(switchOf(UItem.asCheck(antiDeleteRow, "Keep deleted messages", "A message the other side deletes stays in the chat, marked as deleted, and its media stays available.")
                .setChecked(NekoConfig.ghostAntiDelete)
                .setEnabled(!NekoConfig.ghostLockAntiDelete))));
        items.add(UItem.asShadow("Options apply to every account signed in on this app. Long-press any option to lock or unlock it."));

        items.add(UItem.asHeader("Exceptions"));
        items.add(TextSettingsCellFactory.of(exceptionsRow, "Chats that ignore ghost mode", String.valueOf(NekoConfig.getGhostExceptions().size())));
        items.add(UItem.asShadow("In the chats you add there, Telegram behaves normally: receipts, typing and online status are sent."));

        items.add(UItem.asHeader("المظهر"));
        items.add(UItem.asButton(bubblesRow, "أشكال الرسائل و الثيم الزجاجي"));
        items.add(UItem.asShadow("شكل الفقاعة و الزجاج و المعاينة. نفس الشكل على كل إصدارات أندرويد."));

        items.add(UItem.asHeader("Status indicator"));
        items.add(tap(switchOf(UItem.asCheck(indicatorRow, "Show ghost status here", "Adds the status line at the top of this screen.")
                .setChecked(NekoConfig.ghostIndicator))));
        items.add(UItem.asShadow("Ghost mode intercepts requests inside the app before they reach Telegram's servers. Nothing is uploaded anywhere."));
    }

    /**
     * A TextCheckCell's switch is drawn but has no listener of its own, so tapping the switch
     * itself would only move the thumb and change nothing. This wires the switch to the same
     * handler as the row, so both work.
     */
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
        if (id == creditsChannelRow) {
            Browser.openUrl(getParentActivity(), "https://t.me/ULTRON_S");
        } else if (id == masterRow) {
            NekoConfig.toggleGhostMaster();
            if (!NekoConfig.ghostNoOnline) {
                GhostModeUtils.sendOnlineStatus();
            }
            refresh();
        } else if (id == noReadRow) {
            if (NekoConfig.ghostLockNoRead) {
                return;
            }
            NekoConfig.toggleGhostNoRead();
            refresh();
        } else if (id == noStoriesRow) {
            if (NekoConfig.ghostLockNoReadStories) {
                return;
            }
            NekoConfig.toggleGhostNoReadStories();
            refresh();
        } else if (id == noOnlineRow) {
            if (NekoConfig.ghostLockNoOnline) {
                return;
            }
            NekoConfig.toggleGhostNoOnline();
            if (!NekoConfig.ghostNoOnline) {
                GhostModeUtils.sendOnlineStatus();
            }
            refresh();
        } else if (id == noTypingRow) {
            if (NekoConfig.ghostLockNoTyping) {
                return;
            }
            NekoConfig.toggleGhostNoTyping();
            refresh();
        } else if (id == noUploadRow) {
            if (NekoConfig.ghostLockNoUpload) {
                return;
            }
            NekoConfig.toggleGhostNoUpload();
            refresh();
        } else if (id == autoOfflineRow) {
            if (NekoConfig.ghostLockAutoOffline) {
                return;
            }
            NekoConfig.toggleGhostAutoOffline();
            refresh();
        } else if (id == readOnInteractRow) {
            if (NekoConfig.ghostLockReadOnInteract) {
                return;
            }
            NekoConfig.toggleGhostReadOnInteract();
            refresh();
        } else if (id == antiDeleteRow) {
            if (NekoConfig.ghostLockAntiDelete) {
                return;
            }
            NekoConfig.toggleGhostAntiDelete();
            refresh();
        } else if (id == indicatorRow) {
            NekoConfig.toggleGhostIndicator();
            refresh();
        } else if (id == exceptionsRow) {
            presentFragment(new GhostExceptionsActivity());
        } else if (id == bubblesRow) {
            presentFragment(new UltroBubblesActivity());
        }
    }

    @Override
    protected boolean onItemLongClick(UItem item, View view, int position, float x, float y) {
        final int id = item.id;
        boolean locked;
        if (id == noReadRow) {
            NekoConfig.toggleGhostLockNoRead();
            locked = NekoConfig.ghostLockNoRead;
        } else if (id == noStoriesRow) {
            NekoConfig.toggleGhostLockNoReadStories();
            locked = NekoConfig.ghostLockNoReadStories;
        } else if (id == noOnlineRow) {
            NekoConfig.toggleGhostLockNoOnline();
            locked = NekoConfig.ghostLockNoOnline;
        } else if (id == noTypingRow) {
            NekoConfig.toggleGhostLockNoTyping();
            locked = NekoConfig.ghostLockNoTyping;
        } else if (id == noUploadRow) {
            NekoConfig.toggleGhostLockNoUpload();
            locked = NekoConfig.ghostLockNoUpload;
        } else if (id == autoOfflineRow) {
            NekoConfig.toggleGhostLockAutoOffline();
            locked = NekoConfig.ghostLockAutoOffline;
        } else if (id == readOnInteractRow) {
            NekoConfig.toggleGhostLockReadOnInteract();
            locked = NekoConfig.ghostLockReadOnInteract;
        } else if (id == antiDeleteRow) {
            NekoConfig.toggleGhostLockAntiDelete();
            locked = NekoConfig.ghostLockAntiDelete;
        } else {
            return super.onItemLongClick(item, view, position, x, y);
        }
        BulletinFactory.of(this).createSuccessBulletin(locked ? "Option locked" : "Option unlocked").show();
        refresh();
        return true;
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }
}

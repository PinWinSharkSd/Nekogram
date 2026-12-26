package tw.nekomimi.nekogram.ghost;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.LongSparseArray;

import org.telegram.SQLite.SQLiteCursor;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.UserConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;

/**
 * MOD BY @ULTRO_N - which messages were deleted by the other side.
 *
 * Keyed by chat AND message id. There is deliberately no id-only lookup: message ids repeat in
 * every chat, so an id-only map marks the wrong chat's message (that was the 13.4.6 bug).
 *
 * Nothing here touches a MessageObject or a message text. The chat cell asks this store while it
 * binds and draws the mark itself.
 *
 * The in-memory copy is dropped when the chat closes; the copy on disk is what survives a restart.
 */
public final class KeptDeletedStore {

    private static final int MAX_PER_DIALOG = 500;
    private static final int MAX_DIALOGS = 100;

    private static final LongSparseArray<LinkedHashSet<Integer>> memory = new LongSparseArray<>();
    private static final HashSet<Long> loaded = new HashSet<>();

    private KeptDeletedStore() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("ultro_kept_deleted", Context.MODE_PRIVATE);
    }

    private static String key(long dialogId) {
        return "d" + dialogId;
    }

    /** Exact: the update told us which chat it was. */
    public static synchronized void mark(long dialogId, ArrayList<Integer> ids) {
        if (dialogId == 0 || ids == null || ids.isEmpty()) {
            return;
        }
        LinkedHashSet<Integer> set = setFor(dialogId);
        for (int i = 0; i < ids.size(); i++) {
            Integer id = ids.get(i);
            if (id != null) {
                set.remove(id);
                set.add(id);
            }
        }
        while (set.size() > MAX_PER_DIALOG) {
            Integer eldest = set.iterator().next();
            set.remove(eldest);
        }
        save(dialogId, set);
    }

    /**
     * Private chats and groups: the update carries no dialog id, so ask the database which chat
     * holds those message ids instead of guessing from a shared map.
     */
    public static void markUnresolved(ArrayList<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        final ArrayList<Integer> copy = new ArrayList<>(ids);
        final int account = UserConfig.selectedAccount;
        try {
            MessagesStorage.getInstance(account).getStorageQueue().postRunnable(() -> {
                SQLiteCursor cursor = null;
                try {
                    String in = TextUtils.join(",", copy);
                    LongSparseArray<ArrayList<Integer>> byDialog = new LongSparseArray<>();
                    cursor = MessagesStorage.getInstance(account).getDatabase()
                            .queryFinalized("SELECT uid, mid FROM messages_v2 WHERE mid IN (" + in + ")");
                    while (cursor.next()) {
                        long uid = cursor.longValue(0);
                        int mid = cursor.intValue(1);
                        ArrayList<Integer> list = byDialog.get(uid);
                        if (list == null) {
                            list = new ArrayList<>();
                            byDialog.put(uid, list);
                        }
                        list.add(mid);
                    }
                    for (int i = 0; i < byDialog.size(); i++) {
                        mark(byDialog.keyAt(i), byDialog.valueAt(i));
                    }
                } catch (Throwable t) {
                    FileLog.e(t);
                } finally {
                    if (cursor != null) {
                        cursor.dispose();
                    }
                }
            });
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }

    public static synchronized boolean isKept(long dialogId, int messageId) {
        if (dialogId == 0) {
            return false;
        }
        return setFor(dialogId).contains(messageId);
    }

    /** Called when the chat closes: the memory copy goes, the disk copy stays. */
    public static synchronized void clearDialog(long dialogId) {
        memory.remove(dialogId);
        loaded.remove(dialogId);
    }

    private static LinkedHashSet<Integer> setFor(long dialogId) {
        LinkedHashSet<Integer> set = memory.get(dialogId);
        if (set == null) {
            set = new LinkedHashSet<>();
            if (!loaded.contains(dialogId)) {
                loaded.add(dialogId);
                try {
                    for (String value : prefs().getStringSet(key(dialogId), Collections.<String>emptySet())) {
                        try {
                            set.add(Integer.parseInt(value));
                        } catch (Exception ignore) {
                        }
                    }
                } catch (Throwable t) {
                    FileLog.e(t);
                }
            }
            memory.put(dialogId, set);
        }
        return set;
    }

    private static void save(long dialogId, LinkedHashSet<Integer> set) {
        try {
            HashSet<String> values = new HashSet<>();
            for (Integer id : set) {
                values.add(String.valueOf(id));
            }
            SharedPreferences preferences = prefs();
            preferences.edit().putStringSet(key(dialogId), values).apply();

            if (preferences.getAll().size() > MAX_DIALOGS) {
                String keep = key(dialogId);
                for (String existing : new ArrayList<>(preferences.getAll().keySet())) {
                    if (existing.equals(keep)) {
                        continue;
                    }
                    preferences.edit().remove(existing).apply();
                    if (preferences.getAll().size() <= MAX_DIALOGS) {
                        break;
                    }
                }
            }
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }
}

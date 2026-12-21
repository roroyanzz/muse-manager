package id.roroyanz.musemanager;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class ProfileStore {
    static final int MAX_PROFILES = 12;

    static final class Profile {
        String id;
        String name;
        int slot;
        Profile(String id, String name, int slot) {
            this.id = id;
            this.name = name;
            this.slot = slot;
        }
    }

    private final File file;

    ProfileStore(Context context) {
        file = new File(context.getFilesDir(), "profiles.json");
    }

    List<Profile> load() {
        List<Profile> result = new ArrayList<>();
        if (!file.exists()) {
            result.add(new Profile(UUID.randomUUID().toString(), "Joko", 0));
            result.add(new Profile(UUID.randomUUID().toString(), "Mamat", 1));
            save(result);
            return result;
        }
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] bytes = in.readAllBytes();
            JSONArray array = new JSONArray(new String(bytes, StandardCharsets.UTF_8));
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                int slot = item.optInt("slot", -1);
                String name = item.optString("name", "").trim();
                if (slot >= 0 && slot < MAX_PROFILES && !name.isEmpty()) {
                    result.add(new Profile(item.optString("id", UUID.randomUUID().toString()), name, slot));
                }
            }
        } catch (Exception ignored) {
            // File rusak tidak boleh membuat aplikasi crash. User bisa tambah profil lagi.
        }
        return result;
    }

    boolean save(List<Profile> profiles) {
        try {
            JSONArray array = new JSONArray();
            for (Profile p : profiles) {
                JSONObject item = new JSONObject();
                item.put("id", p.id);
                item.put("name", p.name);
                item.put("slot", p.slot);
                array.put(item);
            }
            File tmp = new File(file.getParentFile(), "profiles.json.tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(array.toString().getBytes(StandardCharsets.UTF_8));
                out.getFD().sync();
            }
            return tmp.renameTo(file);
        } catch (Exception e) {
            return false;
        }
    }

    static int firstFreeSlot(List<Profile> profiles) {
        boolean[] used = new boolean[MAX_PROFILES];
        for (Profile p : profiles) used[p.slot] = true;
        for (int i = 0; i < MAX_PROFILES; i++) if (!used[i]) return i;
        return -1;
    }
}

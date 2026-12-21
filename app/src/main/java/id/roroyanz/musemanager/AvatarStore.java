package id.roroyanz.musemanager;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import java.io.FileOutputStream;

/**
 * Foto profil disimpan sebagai PNG kecil di penyimpanan internal aplikasi,
 * satu file per slot. File yang sama terbaca dari proses utama dan
 * proses slot karena masih satu aplikasi. Tidak ada kata sandi atau
 * cookie yang disimpan di sini, hanya foto hasil sinkron/pilihan pengguna.
 */
final class AvatarStore {
    private static final int MAX_EDGE = 256;

    private AvatarStore() {}

    private static File dir(Context context) {
        File dir = new File(context.getFilesDir(), "avatars");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private static File fileFor(Context context, int slot) {
        return new File(dir(context), "slot_" + slot + ".png");
    }

    static boolean exists(Context context, int slot) {
        File file = fileFor(context, slot);
        return file.exists() && file.length() > 0;
    }

    static Bitmap load(Context context, int slot) {
        File file = fileFor(context, slot);
        if (!file.exists()) return null;
        try {
            return BitmapFactory.decodeFile(file.getAbsolutePath());
        } catch (Exception e) {
            return null;
        }
    }

    /** Simpan bitmap sebagai PNG, diskalakan maksimal 256px dan dipotong kotak tengah. */
    static boolean save(Context context, int slot, Bitmap source) {
        if (source == null || source.getWidth() < 8 || source.getHeight() < 8) return false;
        Bitmap square = centerCropSquare(source);
        Bitmap scaled = square;
        if (square.getWidth() > MAX_EDGE) {
            scaled = Bitmap.createScaledBitmap(square, MAX_EDGE, MAX_EDGE, true);
        }
        File target = fileFor(context, slot);
        File tmp = new File(dir(context), "slot_" + slot + ".png.tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            if (!scaled.compress(Bitmap.CompressFormat.PNG, 100, out)) return false;
            out.getFD().sync();
        } catch (Exception e) {
            return false;
        }
        if (target.exists() && !target.delete()) return false;
        return tmp.renameTo(target);
    }

    /** Dekode byte gambar dengan batas ukuran, lalu simpan. Null bila bukan gambar valid. */
    static boolean saveBytes(Context context, int slot, byte[] bytes) {
        if (bytes == null || bytes.length < 100 || bytes.length > 3_000_000) return false;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        if (bounds.outWidth < 8 || bounds.outHeight < 8
                || bounds.outWidth > 4096 || bounds.outHeight > 4096) {
            return false;
        }
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        return bitmap != null && save(context, slot, bitmap);
    }

    static void delete(Context context, int slot) {
        File file = fileFor(context, slot);
        if (file.exists()) file.delete();
        File tmp = new File(dir(context), "slot_" + slot + ".png.tmp");
        if (tmp.exists()) tmp.delete();
    }

    private static Bitmap centerCropSquare(Bitmap source) {
        int edge = Math.min(source.getWidth(), source.getHeight());
        int x = (source.getWidth() - edge) / 2;
        int y = (source.getHeight() - edge) / 2;
        if (x == 0 && y == 0 && edge == source.getWidth()) return source;
        return Bitmap.createBitmap(source, x, y, edge, edge);
    }
}

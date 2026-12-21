package id.roroyanz.musemanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.widget.Toast;
import java.io.File;
import java.util.Locale;
import java.util.List;
import java.util.UUID;

public class MainActivity extends Activity {
    private static final int REQUEST_CLEAR_PROFILE = 7001;
    private ProfileStore store;
    private List<ProfileStore.Profile> profiles;
    private LinearLayout list;
    private TextView empty;
    private String pendingDeleteId;
    private Updater updater;
    private LinearLayout updatePanel;
    private TextView updateTitle;
    private TextView updateMessage;
    private ProgressBar updateProgress;
    private android.widget.Button updatePrimary;
    private android.widget.Button updateSecondary;
    private Updater.UpdateInfo pendingUpdate;
    private File downloadedUpdate;
    private String themeSignature;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        boolean dark = ThemeSettings.apply(this);
        setTheme(dark ? R.style.AppTheme_Dark : R.style.AppTheme);
        super.onCreate(savedInstanceState);
        store = new ProfileStore(this);
        profiles = store.load();
        setContentView(buildScreen());
        renderProfiles();
        themeSignature = ThemeSettings.signature(this);
        updater = new Updater(this, updateListener);
        updater.check();
    }

    private View buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.PAPER);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.space(this, 20), Ui.space(this, 28), Ui.space(this, 20), Ui.space(this, 28));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView cat = new ImageView(this);
        cat.setImageResource(R.drawable.cat_mark);
        cat.setContentDescription("Kucing hitam");
        header.addView(cat, new LinearLayout.LayoutParams(Ui.dp(this, 52), Ui.dp(this, 52)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(Ui.dp(this, 14), 0, 0, 0);
        titleBox.addView(Ui.text(this, "Muse Manager", 26, Ui.INK, true));
        titleBox.addView(Ui.text(this, "Pilih akun yang mau dibuka.", 15, Ui.MUTED, false));
        header.addView(titleBox, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        android.widget.Button settings = Ui.button(this, "Pengaturan", false);
        settings.setContentDescription("Buka pengaturan tampilan");
        settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        header.addView(settings, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48)));
        root.addView(header);

        TextView note = Ui.text(this,
                "Login tetap di halaman resmi Muse. Aplikasi ini tidak menyimpan password.",
                14, Ui.MUTED, false);
        note.setPadding(0, Ui.dp(this, 18), 0, Ui.dp(this, 18));
        root.addView(note);
        root.addView(buildUpdatePanel());

        empty = Ui.text(this,
                "Belum ada profil. Tambah profil dulu, lalu login di halaman Muse.",
                16, Ui.INK, false);
        empty.setBackground(Ui.box(this, Ui.SURFACE, Ui.LINE, 8));
        empty.setPadding(Ui.dp(this, 16), Ui.dp(this, 18), Ui.dp(this, 16), Ui.dp(this, 18));
        root.addView(empty);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        android.widget.Button add = Ui.button(this, "Tambah profil", true);
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 52));
        addParams.topMargin = Ui.dp(this, 18);
        root.addView(add, addParams);
        add.setOnClickListener(v -> showNameDialog(null));

        TextView limit = Ui.text(this, "Maksimal 12 profil dalam satu aplikasi.", 13, Ui.MUTED, false);
        limit.setGravity(Gravity.CENTER);
        limit.setPadding(0, Ui.dp(this, 10), 0, 0);
        root.addView(limit);
        return scroll;
    }


    private View buildUpdatePanel() {
        updatePanel = new LinearLayout(this);
        updatePanel.setOrientation(LinearLayout.VERTICAL);
        updatePanel.setBackground(Ui.box(this, Ui.SURFACE, Ui.LINE, 8));
        updatePanel.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.bottomMargin = Ui.dp(this, 18);
        updatePanel.setLayoutParams(panelParams);

        updateTitle = Ui.text(this, "Update aplikasi", 17, Ui.INK, true);
        updatePanel.addView(updateTitle);
        updateMessage = Ui.text(this, "Mengecek versi terbaru.", 14, Ui.MUTED, false);
        updateMessage.setPadding(0, Ui.dp(this, 5), 0, 0);
        updatePanel.addView(updateMessage);

        updateProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        updateProgress.setMax(100);
        updateProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.ACCENT_LINE));
        updateProgress.setVisibility(View.GONE);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 8));
        progressParams.topMargin = Ui.dp(this, 12);
        updatePanel.addView(updateProgress, progressParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsParams.topMargin = Ui.dp(this, 12);
        updatePanel.addView(actions, actionsParams);

        updateSecondary = Ui.button(this, "Nanti", false);
        updateSecondary.setVisibility(View.GONE);
        actions.addView(updateSecondary, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48)));
        updatePrimary = Ui.button(this, "Cek lagi", false);
        updatePrimary.setVisibility(View.GONE);
        LinearLayout.LayoutParams primaryParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48));
        primaryParams.leftMargin = Ui.dp(this, 10);
        actions.addView(updatePrimary, primaryParams);
        return updatePanel;
    }

    private final Updater.Listener updateListener = new Updater.Listener() {
        @Override public void onChecking() {
            updatePanel.setVisibility(View.VISIBLE);
            updateTitle.setText("Update aplikasi");
            updateMessage.setText("Mengecek versi terbaru. Profil tetap bisa dibuka.");
            updateProgress.setVisibility(View.VISIBLE);
            updateProgress.setIndeterminate(true);
            updatePrimary.setVisibility(View.GONE);
            updateSecondary.setVisibility(View.GONE);
        }

        @Override public void onNoUpdate(String versionName) {
            updateProgress.setVisibility(View.GONE);
            updateTitle.setText("Sudah versi terbaru");
            updateMessage.setText("Muse Manager " + versionName + " yang terpasang sudah paling baru.");
            updatePrimary.setText("Cek lagi");
            updatePrimary.setVisibility(View.VISIBLE);
            updatePrimary.setOnClickListener(v -> updater.check());
            updateSecondary.setVisibility(View.GONE);
        }

        @Override public void onUpdateAvailable(Updater.UpdateInfo info) {
            pendingUpdate = info;
            downloadedUpdate = null;
            updateProgress.setVisibility(View.GONE);
            updateTitle.setText("Update " + info.versionName + " tersedia");
            String size = info.apkSizeBytes > 0
                    ? " Ukuran APK " + formatBytes(info.apkSizeBytes) + "." : "";
            String notes = info.notes.isEmpty() ? "" : " " + info.notes;
            updateMessage.setText("Unduh dulu, lalu Android akan meminta izin instal." + size + notes);
            updatePrimary.setText("Unduh update");
            updatePrimary.setVisibility(View.VISIBLE);
            updatePrimary.setOnClickListener(v -> updater.download(info));
            updateSecondary.setText("Nanti");
            updateSecondary.setVisibility(View.VISIBLE);
            updateSecondary.setOnClickListener(v -> updatePanel.setVisibility(View.GONE));
        }

        @Override public void onCheckError(String message) {
            updateProgress.setVisibility(View.GONE);
            updateTitle.setText("Cek update gagal");
            updateMessage.setText(message + " Profil tetap bisa dibuka.");
            updatePrimary.setText("Coba lagi");
            updatePrimary.setVisibility(View.VISIBLE);
            updatePrimary.setOnClickListener(v -> updater.check());
            updateSecondary.setVisibility(View.GONE);
        }

        @Override public void onDownloadProgress(int percent) {
            updateTitle.setText("Mengunduh update");
            updateMessage.setText("Mengunduh dan menyiapkan file. " + percent + "%");
            updateProgress.setVisibility(View.VISIBLE);
            updateProgress.setIndeterminate(false);
            updateProgress.setProgress(percent);
            updatePrimary.setVisibility(View.GONE);
            updateSecondary.setVisibility(View.GONE);
        }

        @Override public void onDownloadReady(Updater.UpdateInfo info, File apk) {
            pendingUpdate = info;
            downloadedUpdate = apk;
            updateProgress.setVisibility(View.GONE);
            updateTitle.setText("Update siap dipasang");
            updateMessage.setText(updater.canInstall()
                    ? "SHA-256 cocok. Ketuk Pasang update, lalu konfirmasi di installer Android."
                    : "SHA-256 cocok. Android perlu izin instal dari Muse Manager dulu.");
            updatePrimary.setText(updater.canInstall() ? "Pasang update" : "Izinkan instal");
            updatePrimary.setVisibility(View.VISIBLE);
            updatePrimary.setOnClickListener(v -> updater.openInstaller(apk));
            updateSecondary.setText("Nanti");
            updateSecondary.setVisibility(View.VISIBLE);
            updateSecondary.setOnClickListener(v -> updatePanel.setVisibility(View.GONE));
        }

        @Override public void onDownloadError(Updater.UpdateInfo info, String message) {
            updateProgress.setVisibility(View.GONE);
            updateTitle.setText("Unduhan update gagal");
            updateMessage.setText(message + " Profil tetap bisa dibuka.");
            updatePrimary.setText("Unduh lagi");
            updatePrimary.setVisibility(View.VISIBLE);
            updatePrimary.setOnClickListener(v -> updater.download(info));
            updateSecondary.setText("Nanti");
            updateSecondary.setVisibility(View.VISIBLE);
            updateSecondary.setOnClickListener(v -> updatePanel.setVisibility(View.GONE));
        }
    };

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.US, "%.0f KB", kb);
        return String.format(Locale.US, "%.1f MB", kb / 1024.0);
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        recreate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (themeSignature != null && !themeSignature.equals(ThemeSettings.signature(this))) {
            recreate();
            return;
        }
        if (downloadedUpdate != null && pendingUpdate != null && updater != null) {
            updateListener.onDownloadReady(pendingUpdate, downloadedUpdate);
        }
    }

    @Override
    protected void onDestroy() {
        if (updater != null) updater.shutdown();
        super.onDestroy();
    }

    private void renderProfiles() {
        list.removeAllViews();
        empty.setVisibility(profiles.isEmpty() ? View.VISIBLE : View.GONE);
        for (ProfileStore.Profile profile : profiles) {
            list.addView(profileRow(profile));
        }
    }

    private View profileRow(ProfileStore.Profile profile) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.box(this, Ui.SURFACE, Ui.LINE, 8));
        row.setPadding(Ui.space(this, 14), Ui.space(this, 12), Ui.space(this, 10), Ui.space(this, 12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = Ui.dp(this, 10);
        row.setLayoutParams(params);
        row.setMinimumHeight(Math.max(Ui.dp(this, 64), Ui.space(this, 72)));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription("Buka profil " + profile.name);
        row.setOnClickListener(v -> openProfile(profile));

        TextView initial = Ui.text(this, initialOf(profile.name), 20, android.graphics.Color.WHITE, true);
        initial.setGravity(Gravity.CENTER);
        initial.setBackground(Ui.box(this, Ui.INK, android.graphics.Color.TRANSPARENT, 4));
        row.addView(initial, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 8), 0);
        labels.addView(Ui.text(this, profile.name, 19, Ui.INK, true));
        labels.addView(Ui.text(this, "Ketuk untuk membuka. Sesi terpisah.", 13, Ui.MUTED, false));
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        android.widget.Button manage = Ui.button(this, "Atur", false);
        manage.setContentDescription("Atur profil " + profile.name);
        LinearLayout.LayoutParams manageParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48));
        manageParams.leftMargin = Ui.dp(this, 8);
        manage.setOnClickListener(v -> showManageDialog(profile));
        row.addView(manage, manageParams);
        return row;
    }

    private String initialOf(String name) {
        String trimmed = name.trim();
        return trimmed.isEmpty() ? "?" : trimmed.substring(0, 1).toUpperCase();
    }

    private void openProfile(ProfileStore.Profile profile) {
        Intent intent = new Intent(this, SlotActivities.classForSlot(profile.slot));
        intent.putExtra(SlotActivity.EXTRA_PROFILE_NAME, profile.name);
        intent.putExtra(SlotActivity.EXTRA_PROFILE_ID, profile.id);
        intent.putExtra(SlotActivity.EXTRA_SLOT, profile.slot);
        startActivity(intent);
    }

    private void showNameDialog(ProfileStore.Profile existing) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setHint("Nama profil");
        input.setText(existing == null ? "" : existing.name);
        input.setSelectAllOnFocus(true);
        int pad = Ui.dp(this, 20);
        input.setPadding(pad, Ui.dp(this, 12), pad, Ui.dp(this, 12));

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Tambah profil" : "Ganti nama profil")
                .setMessage(existing == null
                        ? "Kasih nama bebas. Login akunnya nanti di halaman Muse."
                        : "Nama baru hanya mengubah label profil.")
                .setView(input)
                .setNegativeButton("Batal", null)
                .setPositiveButton(existing == null ? "Tambah" : "Simpan", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Nama profil belum diisi.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existing == null) {
                        int slot = ProfileStore.firstFreeSlot(profiles);
                        if (slot < 0) {
                            Toast.makeText(this, "Sudah 12 profil. Hapus satu dulu.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        profiles.add(new ProfileStore.Profile(UUID.randomUUID().toString(), name, slot));
                    } else {
                        existing.name = name;
                    }
                    if (!store.save(profiles)) {
                        Toast.makeText(this, "Profil gagal disimpan.", Toast.LENGTH_LONG).show();
                    }
                    renderProfiles();
                })
                .show();
    }

    private void showManageDialog(ProfileStore.Profile profile) {
        new AlertDialog.Builder(this)
                .setTitle(profile.name)
                .setItems(new CharSequence[]{"Ganti nama", "Hapus profil"}, (dialog, which) -> {
                    if (which == 0) showNameDialog(profile);
                    else confirmDelete(profile);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void confirmDelete(ProfileStore.Profile profile) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus " + profile.name + "?")
                .setMessage("Profil dan sesi login di slot ini akan dihapus dari aplikasi.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) -> {
                    pendingDeleteId = profile.id;
                    Intent intent = new Intent(this, SlotActivities.classForSlot(profile.slot));
                    intent.putExtra(SlotActivity.EXTRA_PROFILE_NAME, profile.name);
                    intent.putExtra(SlotActivity.EXTRA_PROFILE_ID, profile.id);
                    intent.putExtra(SlotActivity.EXTRA_SLOT, profile.slot);
                    intent.putExtra(SlotActivity.EXTRA_CLEAR_ONLY, true);
                    startActivityForResult(intent, REQUEST_CLEAR_PROFILE);
                })
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_CLEAR_PROFILE) return;
        if (resultCode == RESULT_OK && pendingDeleteId != null) {
            profiles.removeIf(p -> p.id.equals(pendingDeleteId));
            store.save(profiles);
            renderProfiles();
            Toast.makeText(this, "Profil sudah dihapus.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Profil belum dihapus.", Toast.LENGTH_SHORT).show();
        }
        pendingDeleteId = null;
    }
}

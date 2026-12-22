package id.roroyanz.musemanager;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Pengaturan tampilan v1.9. Layar awal ringkas: satu baris per pengaturan
 * berisi nama di kiri dan nilai aktif di kanan. Ketuk baris membuka lembar
 * pemilih di bawah layar untuk satu pengaturan itu saja, jadi tidak ada
 * lagi tumpukan radio yang memenuhi layar. Semua nilai tersimpan otomatis
 * dan langsung diterapkan, sama seperti versi sebelumnya.
 */
public class SettingsActivity extends Activity {

    /** Satu pengaturan: judul, catatan, label pilihan, indeks aktif, penyimpan. */
    private static final class Setting {
        final String title;
        final String note;
        final String[] labels;
        final int[] swatches; // null bila bukan pilihan warna
        final int selected;
        final java.util.function.IntConsumer save;

        Setting(String title, String note, String[] labels, int selected,
                java.util.function.IntConsumer save) {
            this(title, note, labels, null, selected, save);
        }

        Setting(String title, String note, String[] labels, int[] swatches, int selected,
                java.util.function.IntConsumer save) {
            this.title = title;
            this.note = note;
            this.labels = labels;
            this.swatches = swatches;
            this.selected = selected;
            this.save = save;
        }

        String valueLabel() {
            return labels[Math.max(0, Math.min(selected, labels.length - 1))];
        }
    }

    private LinearLayout currentCard;
    private boolean firstRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        boolean dark = ThemeSettings.apply(this);
        setTheme(dark ? R.style.AppTheme_Dark : R.style.AppTheme);
        super.onCreate(savedInstanceState);
        setContentView(buildScreen());
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        recreate();
    }

    private View buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.PAPER);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 20), Ui.dp(this, 32));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            root.setPadding(Ui.dp(this, 20), Ui.dp(this, 16) + insets.getSystemWindowInsetTop(),
                    Ui.dp(this, 20), Ui.dp(this, 32) + insets.getSystemWindowInsetBottom());
            return insets;
        });

        root.addView(buildHeader());
        root.addView(buildPreview());

        addGroup(root, "Tampilan");
        addSettingRow(new Setting("Mode tampilan",
                "Ikuti sistem memakai mode terang atau gelap dari HP.",
                new String[]{"Ikuti sistem", "Terang", "Gelap"},
                indexOf(new String[]{ThemeSettings.MODE_SYSTEM, ThemeSettings.MODE_LIGHT,
                        ThemeSettings.MODE_DARK}, ThemeSettings.mode(this)),
                i -> ThemeSettings.saveMode(this,
                        new String[]{ThemeSettings.MODE_SYSTEM, ThemeSettings.MODE_LIGHT,
                                ThemeSettings.MODE_DARK}[i])));
        int[] swatches = new int[ThemeSettings.ACCENT_IDS.length];
        for (int i = 0; i < swatches.length; i++) {
            swatches[i] = ThemeSettings.accentColor(ThemeSettings.ACCENT_IDS[i]);
        }
        addSettingRow(new Setting("Warna aksen",
                "Dipakai untuk tombol utama dan pilihan aktif.",
                ThemeSettings.ACCENT_LABELS, swatches,
                indexOf(ThemeSettings.ACCENT_IDS, ThemeSettings.accent(this)),
                i -> ThemeSettings.saveAccent(this, ThemeSettings.ACCENT_IDS[i])));

        addGroup(root, "Keterbacaan");
        addSettingRow(new Setting("Ukuran teks",
                "Hanya teks aplikasi manager, bukan isi halaman Muse.",
                new String[]{"Kecil", "Normal", "Besar"},
                indexOf(new String[]{"small", "normal", "large"}, ThemeSettings.textSize(this)),
                i -> ThemeSettings.saveTextSize(this,
                        new String[]{"small", "normal", "large"}[i])));
        addSettingRow(new Setting("Kepadatan tampilan",
                "Jarak antar elemen. Target sentuh tetap minimal 48dp.",
                new String[]{"Rapat", "Nyaman", "Lega"},
                indexOf(new String[]{"compact", "comfortable", "roomy"},
                        ThemeSettings.density(this)),
                i -> ThemeSettings.saveDensity(this,
                        new String[]{"compact", "comfortable", "roomy"}[i])));

        addGroup(root, "Profil");
        addSettingRow(new Setting("Tata letak profil", null,
                new String[]{"Daftar", "Grid dua kolom"},
                indexOf(new String[]{"list", "grid"}, ThemeSettings.profileLayout(this)),
                i -> ThemeSettings.saveProfileLayout(this, new String[]{"list", "grid"}[i])));
        addSettingRow(new Setting("Bentuk foto profil", null,
                new String[]{"Lingkaran", "Kotak membulat"},
                indexOf(new String[]{"circle", "rounded"}, ThemeSettings.avatarShape(this)),
                i -> ThemeSettings.saveAvatarShape(this,
                        new String[]{"circle", "rounded"}[i])));
        addSettingRow(new Setting("Ukuran foto profil", null,
                new String[]{"Kecil", "Normal", "Besar"},
                indexOf(new String[]{"small", "normal", "large"},
                        ThemeSettings.avatarSize(this)),
                i -> ThemeSettings.saveAvatarSize(this,
                        new String[]{"small", "normal", "large"}[i])));
        addSettingRow(new Setting("Label status sesi", "Teks kecil di bawah nama profil.",
                new String[]{"Tampilkan", "Sembunyikan"},
                ThemeSettings.showStatus(this) ? 0 : 1,
                i -> ThemeSettings.saveShowStatus(this, i == 0)));
        addSettingRow(new Setting("Gaya baris", null,
                new String[]{"Berbingkai", "Datar"},
                indexOf(new String[]{"framed", "flat"}, ThemeSettings.rowStyle(this)),
                i -> ThemeSettings.saveRowStyle(this, new String[]{"framed", "flat"}[i])));
        addSettingRow(new Setting("Sudut tampilan", "Radius sudut baris, panel, dan tombol.",
                new String[]{"Tajam", "Lembut", "Membulat"},
                indexOf(new String[]{"sharp", "soft", "round"},
                        ThemeSettings.cornerRadius(this)),
                i -> ThemeSettings.saveCornerRadius(this,
                        new String[]{"sharp", "soft", "round"}[i])));

        addGroup(root, "Gerak");
        addSettingRow(new Setting("Animasi", "Transisi masuk daftar profil dan panel.",
                new String[]{"Animasi hidup", "Kurangi gerak"},
                indexOf(new String[]{"on", "reduced"}, ThemeSettings.motion(this)),
                i -> ThemeSettings.saveMotion(this, new String[]{"on", "reduced"}[i])));

        TextView footer = Ui.text(this,
                "Semua pilihan tersimpan otomatis di HP ini.", 13, Ui.MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(Ui.dp(this, 16), Ui.dp(this, 24), Ui.dp(this, 16), 0);
        root.addView(footer);
        return scroll;
    }

    private static int indexOf(String[] values, String current) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(current)) return i;
        }
        return 0;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageButton back = Ui.iconButton(this, R.drawable.ic_back,
                "Kembali ke daftar akun", Ui.INK);
        back.setOnClickListener(v -> finish());
        header.addView(back, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 8), 0, 0, 0);
        titles.addView(Ui.singleLine(Ui.text(this, "Pengaturan", 28, Ui.INK, true)));
        TextView subtitle = Ui.singleLine(
                Ui.text(this, "Ketuk baris untuk mengubah", 14, Ui.MUTED, false));
        subtitle.setPadding(0, Ui.dp(this, 3), 0, 0);
        titles.addView(subtitle);
        header.addView(titles, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Ui.animateIn(header);
        return header;
    }

    /** Pratinjau ringkas satu baris: contoh profil dan tombol utama. */
    private View buildPreview() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.box(this, Ui.SURFACE, Ui.LINE, 18));
        card.setElevation(Ui.dp(this, 1));
        card.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = Ui.dp(this, 18);
        card.setLayoutParams(params);
        card.addView(Ui.avatarView(this, "Joko", 0, Ui.AVATAR_DP));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 12), 0);
        labels.addView(Ui.singleLine(Ui.text(this, "Joko", 17, Ui.INK, true)));
        if (Ui.SHOW_STATUS) {
            TextView status = Ui.singleLine(Ui.text(this, "Sesi terpisah", 13, Ui.MUTED, false));
            status.setPadding(0, Ui.dp(this, 3), 0, 0);
            labels.addView(status);
        }
        card.addView(labels, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button sample = Ui.button(this, "Buka", true);
        sample.setContentDescription("Contoh tombol utama, kembali ke daftar akun");
        sample.setOnClickListener(v -> finish());
        card.addView(sample, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48)));
        return card;
    }

    private void addGroup(LinearLayout root, String title) {
        TextView heading = Ui.eyebrow(this, title);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headingParams.topMargin = Ui.dp(this, 24);
        headingParams.leftMargin = Ui.dp(this, 4);
        headingParams.bottomMargin = Ui.dp(this, 8);
        root.addView(heading, headingParams);
        currentCard = new LinearLayout(this);
        currentCard.setOrientation(LinearLayout.VERTICAL);
        currentCard.setBackground(Ui.box(this, Ui.SURFACE, Ui.LINE, 18));
        currentCard.setElevation(Ui.dp(this, 1));
        // Potong latar tekan baris mengikuti sudut kartu.
        currentCard.setClipToOutline(true);
        currentCard.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                        Ui.dp(SettingsActivity.this, 18));
            }
        });
        root.addView(currentCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        firstRow = true;
    }

    /** Baris ringkas: nama pengaturan kiri, nilai aktif dan chevron kanan. */
    private void addSettingRow(Setting setting) {
        if (!firstRow) currentCard.addView(Ui.insetDivider(this, 16));
        firstRow = false;

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Ui.dp(this, 52));
        row.setPadding(Ui.dp(this, 16), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        row.setBackground(Ui.stateBox(this, Color.TRANSPARENT, Color.TRANSPARENT, 0,
                Ui.blend(Ui.SURFACE, Ui.INK, 0.07f), Ui.ACCENT_LINE));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(setting.title + ", " + setting.valueLabel()
                + ". Ketuk untuk mengubah.");
        row.setOnClickListener(v -> showPicker(setting));

        TextView title = Ui.singleLine(Ui.text(this, setting.title, 16, Ui.INK, false));
        title.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        if (setting.swatches != null) {
            View swatch = new View(this);
            swatch.setBackground(Ui.box(this, setting.swatches[setting.selected],
                    Color.TRANSPARENT, 999));
            swatch.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams swatchParams =
                    new LinearLayout.LayoutParams(Ui.dp(this, 18), Ui.dp(this, 18));
            swatchParams.rightMargin = Ui.dp(this, 8);
            row.addView(swatch, swatchParams);
        }
        TextView value = Ui.singleLine(Ui.text(this, setting.valueLabel(), 15, Ui.MUTED, false));
        value.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(value);

        ImageView chevron = new ImageView(this);
        chevron.setImageResource(R.drawable.ic_chevron);
        chevron.setImageTintList(ColorStateList.valueOf(Ui.MUTED));
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(chevron, new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24)));

        currentCard.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** Lembar pemilih bawah untuk satu pengaturan. */
    private void showPicker(Setting setting) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(Ui.SURFACE);
        float r = Ui.dp(this, 24);
        background.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(background);
        sheet.setPadding(Ui.dp(this, 20), Ui.dp(this, 10), Ui.dp(this, 20), Ui.dp(this, 20));

        View handle = new View(this);
        handle.setBackground(Ui.box(this, Ui.LINE, Color.TRANSPARENT, 999));
        handle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams handleParams =
                new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = Ui.dp(this, 16);
        sheet.addView(handle, handleParams);

        sheet.addView(Ui.text(this, setting.title, 20, Ui.INK, true));
        if (setting.note != null) {
            TextView note = Ui.text(this, setting.note, 14, Ui.MUTED, false);
            note.setPadding(0, Ui.dp(this, 6), 0, 0);
            sheet.addView(note);
        }

        LinearLayout options = new LinearLayout(this);
        options.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams optionsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        optionsParams.topMargin = Ui.dp(this, 16);
        sheet.addView(options, optionsParams);

        for (int i = 0; i < setting.labels.length; i++) {
            final int index = i;
            boolean selected = i == setting.selected;
            LinearLayout option = new LinearLayout(this);
            option.setOrientation(LinearLayout.HORIZONTAL);
            option.setGravity(Gravity.CENTER_VERTICAL);
            option.setMinimumHeight(Ui.dp(this, 56));
            option.setPadding(Ui.dp(this, 16), Ui.dp(this, 8), Ui.dp(this, 12), Ui.dp(this, 8));
            option.setBackground(Ui.stateBox(this,
                    selected ? Ui.ACCENT_SOFT : Color.TRANSPARENT, Color.TRANSPARENT, 14,
                    Ui.blend(Ui.SURFACE, Ui.INK, 0.07f), Ui.ACCENT_LINE));
            option.setClickable(true);
            option.setFocusable(true);
            option.setContentDescription(setting.labels[i] + (selected ? ", dipilih" : ""));
            option.setOnClickListener(v -> {
                setting.save.accept(index);
                dialog.dismiss();
                recreate();
            });
            if (setting.swatches != null) {
                View swatch = new View(this);
                swatch.setBackground(Ui.box(this, setting.swatches[i],
                        Color.TRANSPARENT, 999));
                swatch.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                LinearLayout.LayoutParams swatchParams =
                        new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24));
                swatchParams.rightMargin = Ui.dp(this, 14);
                option.addView(swatch, swatchParams);
            }
            TextView label = Ui.text(this, setting.labels[i], 16, Ui.INK, selected);
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            option.addView(label, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            if (selected) {
                ImageView check = new ImageView(this);
                check.setImageResource(R.drawable.ic_check);
                check.setImageTintList(ColorStateList.valueOf(Ui.ACCENT_LINE));
                check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                option.addView(check,
                        new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24)));
            }
            LinearLayout.LayoutParams optionParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            optionParams.bottomMargin = Ui.dp(this, 4);
            options.addView(option, optionParams);
        }

        Button cancel = Ui.button(this, "Batal", false);
        cancel.setOnClickListener(v -> dialog.dismiss());
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelParams.topMargin = Ui.dp(this, 12);
        sheet.addView(cancel, cancelParams);

        dialog.setContentView(sheet);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            if (Ui.MOTION_ON) {
                window.setWindowAnimations(android.R.style.Animation_InputMethod);
            }
        }
        dialog.show();
    }
}

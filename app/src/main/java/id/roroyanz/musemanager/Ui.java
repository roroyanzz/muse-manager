package id.roroyanz.musemanager;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

final class Ui {
    // Nilai awal sama dengan palet terang di DESIGN.md. ThemeSettings.apply
    // menggantinya sebelum layar dibangun, termasuk untuk mode gelap.
    static int PAPER = Color.rgb(238, 243, 240);
    static int SURFACE = Color.rgb(255, 255, 255);
    static int INK = Color.rgb(23, 32, 27);
    static int MUTED = Color.rgb(78, 92, 84);
    static int LINE = Color.rgb(205, 216, 209);
    static int ACCENT = Color.rgb(176, 62, 24);
    static int ACCENT_LINE = Color.rgb(176, 62, 24);
    static int ACCENT_DARK = Color.rgb(138, 45, 16);
    static int HERO = Color.rgb(23, 32, 27);
    static int HERO_TEXT = Color.rgb(248, 250, 247);
    static int HERO_MUTED = Color.rgb(196, 209, 201);
    static int ACCENT_SOFT = Color.rgb(246, 226, 216);
    static int SUCCESS = Color.rgb(38, 128, 72);
    static int DANGER = Color.rgb(176, 42, 38);

    static float TEXT_SCALE = 1.0f;
    static float DENSITY = 1.0f;

    // Diisi ThemeSettings.apply dari pilihan pengguna di Pengaturan.
    static boolean PROFILE_GRID = false;
    static boolean AVATAR_CIRCLE = true;
    static int AVATAR_DP = 52;
    static boolean SHOW_STATUS = true;
    static boolean ROW_FLAT = false;
    static boolean MOTION_ON = true;
    static int RADIUS_ROW = 8;
    static int RADIUS_BUTTON = 6;

    private Ui() {}

    static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    static int space(Context context, int value) {
        return Math.max(1, Math.round(dp(context, value) * DENSITY));
    }

    static GradientDrawable box(Context context, int fill, int stroke, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(context, radiusDp));
        if (stroke != Color.TRANSPARENT) drawable.setStroke(dp(context, 1), stroke);
        return drawable;
    }

    /**
     * Latar dengan state tekan, fokus, dan nonaktif yang terlihat. Latar
     * kustom tanpa state akan menimpa umpan balik bawaan Android.
     */
    static StateListDrawable stateBox(Context context, int fill, int stroke, int radiusDp,
                                      int pressedFill, int focusStroke) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled},
                box(context, blend(fill, PAPER, 0.55f), LINE, radiusDp));
        states.addState(new int[]{android.R.attr.state_pressed},
                box(context, pressedFill, stroke, radiusDp));
        states.addState(new int[]{android.R.attr.state_focused},
                thickBox(context, fill, focusStroke, radiusDp));
        states.addState(new int[]{}, box(context, fill, stroke, radiusDp));
        return states;
    }

    private static GradientDrawable thickBox(Context context, int fill, int stroke, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(context, radiusDp));
        drawable.setStroke(dp(context, 2), stroke);
        return drawable;
    }

    /** Campur dua warna, dipakai untuk state tekan dan nonaktif. */
    static int blend(int from, int to, float amount) {
        float keep = 1f - amount;
        return Color.rgb(
                Math.round(Color.red(from) * keep + Color.red(to) * amount),
                Math.round(Color.green(from) * keep + Color.green(to) * amount),
                Math.round(Color.blue(from) * keep + Color.blue(to) * amount));
    }

    static TextView text(Context context, String value, int sp, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sp * TEXT_SCALE);
        view.setTextColor(color);
        view.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif",
                bold ? Typeface.BOLD : Typeface.NORMAL));
        view.setLineSpacing(0, 1.18f);
        view.setIncludeFontPadding(false);
        return view;
    }

    static Button button(Context context, String label, boolean primary) {
        Button button = new Button(context);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(15 * TEXT_SCALE);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(new ColorStateList(
                new int[][]{{-android.R.attr.state_enabled}, {}},
                new int[]{MUTED, primary ? Color.WHITE : INK}));
        button.setBackground(primary
                ? stateBox(context, ACCENT, ACCENT_DARK, RADIUS_BUTTON,
                        ACCENT_DARK, ACCENT_LINE)
                : stateBox(context, SURFACE, LINE, RADIUS_BUTTON,
                        blend(SURFACE, INK, 0.08f), ACCENT_LINE));
        button.setMinHeight(dp(context, 52));
        button.setMinimumHeight(dp(context, 52));
        button.setLetterSpacing(0.01f);
        button.setElevation(dp(context, primary ? 3 : 0));
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, 8));
        // Label boleh dua baris supaya tidak terpotong pada teks besar.
        button.setMaxLines(2);
        button.setEllipsize(TextUtils.TruncateAt.END);
        return button;
    }

    /** Tombol ikon vektor sendiri, target sentuh 48dp, nama aksesibel wajib. */
    static ImageButton iconButton(Context context, int iconRes, String description, int tint) {
        ImageButton button = new ImageButton(context);
        button.setImageResource(iconRes);
        button.setImageTintList(ColorStateList.valueOf(tint));
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setContentDescription(description);
        // Tombol ikon ghost: tanpa bingkai kotak, state tekan tetap terlihat.
        button.setBackground(stateBox(context, Color.TRANSPARENT, Color.TRANSPARENT,
                999, blend(PAPER, INK, 0.09f), ACCENT_LINE));
        button.setMinimumWidth(dp(context, 48));
        button.setMinimumHeight(dp(context, 48));
        button.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 12));
        return button;
    }

    /** Teks satu baris yang memotong rapi, bukan pecah per kata. */
    static TextView singleLine(TextView view) {
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    interface ActionListener {
        void onAction(String label);
    }

    /**
     * Dialog aksi dengan isi yang bisa digulir. Semua aksi tampil sebagai
     * tombol penuh, jadi tidak ada pilihan yang tersembunyi di bawah
     * penjelasan seperti pada AlertDialog pesan plus daftar. Tombol Batal
     * juga tombol aplikasi sendiri supaya warna mengikuti aksen dan mode.
     */
    static void showActionDialog(Context context, String title, String message,
                                 List<String> actions, String primaryAction,
                                 ActionListener listener) {
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(false);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(context, 20), dp(context, 8), dp(context, 20), dp(context, 8));
        if (message != null && !message.isEmpty()) {
            TextView detail = text(context, message, 15, MUTED, false);
            detail.setPadding(0, 0, 0, dp(context, 14));
            content.addView(detail);
        }
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(scroll)
                .create();
        for (String action : actions) {
            Button button = button(context, action, action.equals(primaryAction));
            if (action.startsWith("Hapus")) {
                button.setTextColor(DANGER);
                button.setBackground(stateBox(context, blend(DANGER, SURFACE, 0.90f),
                        Color.TRANSPARENT, RADIUS_BUTTON,
                        blend(DANGER, SURFACE, 0.80f), DANGER));
            }
            button.setOnClickListener(v -> {
                dialog.dismiss();
                listener.onAction(action);
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(context, 10);
            content.addView(button, params);
        }
        Button cancel = button(context, "Batal", false);
        cancel.setOnClickListener(v -> dialog.dismiss());
        content.addView(cancel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    /**
     * Foto profil: gambar hasil sinkron atau pilihan pengguna bila ada,
     * kalau belum ada tampil inisial nama. Bentuk mengikuti pengaturan.
     * Inisial selalu di atas hijau tinta gelap agar kontrasnya lulus AA
     * pada mode terang dan gelap.
     */
    static FrameLayout avatarView(Context context, String name, int slot, int sizeDp) {
        FrameLayout frame = new FrameLayout(context);
        int size = dp(context, sizeDp);
        int ring = Math.max(2, dp(context, 2));
        frame.setPadding(ring, ring, ring, ring);
        frame.setBackground(box(context, LINE, Color.TRANSPARENT,
                AVATAR_CIRCLE ? sizeDp / 2 : Math.min(RADIUS_ROW, 14)));
        frame.setLayoutParams(new FrameLayout.LayoutParams(size, size));
        frame.setContentDescription("Foto profil " + name);

        Bitmap bitmap = AvatarStore.load(context, slot);
        if (bitmap != null) {
            ImageView image = new ImageView(context);
            image.setImageBitmap(bitmap);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            clipShape(context, image);
            frame.addView(image, new FrameLayout.LayoutParams(size - ring * 2, size - ring * 2));
        } else {
            TextView initial = text(context, initialOf(name),
                    Math.max(16, sizeDp / 2), HERO_TEXT, true);
            initial.setGravity(Gravity.CENTER);
            initial.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            initial.setBackground(box(context, HERO, Color.TRANSPARENT,
                    AVATAR_CIRCLE ? sizeDp / 2 : Math.min(RADIUS_ROW, 12)));
            frame.addView(initial, new FrameLayout.LayoutParams(size - ring * 2, size - ring * 2));
        }
        return frame;
    }

    private static void clipShape(Context context, View view) {
        final int radius = AVATAR_CIRCLE ? Integer.MAX_VALUE / 2 : dp(context, Math.min(RADIUS_ROW, 12));
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                int r = Math.min(radius, Math.min(v.getWidth(), v.getHeight()) / 2);
                outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), r);
            }
        });
        view.setClipToOutline(true);
    }

    static String initialOf(String name) {
        String trimmed = name == null ? "" : name.trim();
        return trimmed.isEmpty() ? "?" : trimmed.substring(0, 1).toUpperCase();
    }

    /** Latar baris atau panel mengikuti gaya baris dan radius pilihan pengguna. */
    static Drawable rowBackground(Context context) {
        if (ROW_FLAT) {
            return stateBox(context, PAPER, Color.TRANSPARENT, RADIUS_ROW,
                    blend(PAPER, INK, 0.07f), ACCENT_LINE);
        }
        return stateBox(context, SURFACE, LINE, RADIUS_ROW,
                blend(SURFACE, INK, 0.06f), ACCENT_LINE);
    }

    /** Label bagian kecil huruf besar berjarak, hierarki tanpa kotak tambahan. */
    static TextView eyebrow(Context context, String value) {
        TextView view = text(context, value.toUpperCase(java.util.Locale.forLanguageTag("id")),
                12, MUTED, true);
        view.setLetterSpacing(0.12f);
        return view;
    }

    /** Titik status kecil, misalnya sesi terpisah yang aktif. */
    static View statusDot(Context context) {
        View dot = new View(context);
        dot.setBackground(box(context, SUCCESS, Color.TRANSPARENT, 999));
        dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return dot;
    }

    /** Pemisah inset di dalam daftar berkelompok. */
    static View insetDivider(Context context, int leftDp) {
        View divider = new View(context);
        divider.setBackgroundColor(LINE);
        divider.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1)));
        params.leftMargin = dp(context, leftDp);
        divider.setLayoutParams(params);
        return divider;
    }

    /**
     * Transisi masuk singkat untuk satu titik fokus per layar, sesuai dial
     * MOTION 1. Mati bila pengguna memilih Kurangi gerak.
     */
    static void animateIn(View view) {
        if (!MOTION_ON) return;
        view.setAlpha(0f);
        view.setTranslationY(dp(view.getContext(), 8));
        view.animate().alpha(1f).translationY(0f).setDuration(180)
                .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
    }
}

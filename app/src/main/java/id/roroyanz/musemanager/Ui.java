package id.roroyanz.musemanager;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

final class Ui {
    static int PAPER = Color.rgb(246, 241, 231);
    static int SURFACE = Color.rgb(255, 252, 245);
    static int INK = Color.rgb(29, 27, 22);
    static int MUTED = Color.rgb(82, 76, 66);
    static int LINE = Color.rgb(216, 207, 190);
    static int ACCENT = Color.rgb(176, 62, 24);
    static int ACCENT_LINE = Color.rgb(176, 62, 24);
    static int ACCENT_DARK = Color.rgb(138, 45, 16);
    static int HERO = Color.rgb(23, 32, 27);
    static int HERO_TEXT = Color.rgb(248, 250, 247);
    static int HERO_MUTED = Color.rgb(196, 209, 201);

    static float TEXT_SCALE = 1.0f;
    static float DENSITY = 1.0f;

    // Diisi ThemeSettings.apply dari pilihan user di Pengaturan.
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

    static TextView text(Context context, String value, int sp, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sp * TEXT_SCALE);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        view.setLineSpacing(0, 1.12f);
        return view;
    }

    static Button button(Context context, String label, boolean primary) {
        Button button = new Button(context);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(15 * TEXT_SCALE);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(primary ? Color.WHITE : INK);
        button.setBackground(box(context, primary ? ACCENT : SURFACE, primary ? ACCENT_DARK : LINE, RADIUS_BUTTON));
        button.setMinHeight(dp(context, 48));
        button.setMinimumHeight(dp(context, 48));
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        return button;
    }

    /** Tombol ikon ringkas untuk header sempit; target sentuh tetap 48dp. */
    static Button iconButton(Context context, String glyph, String description) {
        Button button = button(context, glyph, false);
        button.setTextSize(20 * TEXT_SCALE);
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(dp(context, 48));
        button.setMinimumWidth(dp(context, 48));
        button.setContentDescription(description);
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
     * penjelasan seperti pada AlertDialog pesan plus daftar.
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
                .setNegativeButton("Batal", null)
                .create();
        for (String action : actions) {
            Button button = button(context, action, action.equals(primaryAction));
            button.setGravity(Gravity.CENTER);
            button.setOnClickListener(v -> {
                dialog.dismiss();
                listener.onAction(action);
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 52));
            params.bottomMargin = dp(context, 10);
            content.addView(button, params);
        }
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    /**
     * Foto profil: gambar hasil sinkron/pilihan user bila ada, kalau belum
     * ada tampil inisial nama. Bentuk mengikuti pengaturan foto profil.
     */
    static FrameLayout avatarView(Context context, String name, int slot, int sizeDp) {
        FrameLayout frame = new FrameLayout(context);
        int size = dp(context, sizeDp);
        frame.setLayoutParams(new FrameLayout.LayoutParams(size, size));
        frame.setContentDescription("Foto profil " + name);

        Bitmap bitmap = AvatarStore.load(context, slot);
        if (bitmap != null) {
            ImageView image = new ImageView(context);
            image.setImageBitmap(bitmap);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setContentDescription("Foto profil " + name);
            clipShape(context, image);
            frame.addView(image, new FrameLayout.LayoutParams(size, size));
        } else {
            TextView initial = text(context, initialOf(name), Math.max(16, sizeDp / 2), Color.WHITE, true);
            initial.setGravity(Gravity.CENTER);
            initial.setBackground(box(context, INK, Color.TRANSPARENT,
                    AVATAR_CIRCLE ? sizeDp / 2 : Math.min(RADIUS_ROW, 12)));
            frame.addView(initial, new FrameLayout.LayoutParams(size, size));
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

    /** Latar baris/panel mengikuti gaya baris dan radius pilihan user. */
    static GradientDrawable rowBackground(Context context) {
        if (ROW_FLAT) {
            return box(context, PAPER, Color.TRANSPARENT, RADIUS_ROW);
        }
        return box(context, SURFACE, LINE, RADIUS_ROW);
    }

    /** Transisi masuk sederhana; mati bila user memilih kurangi gerak. */
    static void animateIn(View view, int index) {
        if (!MOTION_ON) return;
        view.setAlpha(0f);
        view.setTranslationY(dp(view.getContext(), 12));
        view.setScaleX(0.99f);
        view.setScaleY(0.99f);
        view.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setDuration(260)
                .setStartDelay(Math.min(index, 8) * 40L)
                .start();
    }
}

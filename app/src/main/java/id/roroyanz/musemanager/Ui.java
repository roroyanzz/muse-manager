package id.roroyanz.musemanager;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.TextView;

final class Ui {
    static int PAPER = Color.rgb(246, 241, 231);
    static int SURFACE = Color.rgb(255, 252, 245);
    static int INK = Color.rgb(29, 27, 22);
    static int MUTED = Color.rgb(82, 76, 66);
    static int LINE = Color.rgb(216, 207, 190);
    static int ACCENT = Color.rgb(176, 62, 24);
    static int ACCENT_LINE = Color.rgb(176, 62, 24);
    static int ACCENT_DARK = Color.rgb(138, 45, 16);

    static float TEXT_SCALE = 1.0f;
    static float DENSITY = 1.0f;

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
        button.setBackground(box(context, primary ? ACCENT : SURFACE, primary ? ACCENT_DARK : LINE, 6));
        button.setMinHeight(dp(context, 48));
        button.setMinimumHeight(dp(context, 48));
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        return button;
    }
}

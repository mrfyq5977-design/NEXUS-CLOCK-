
package com.nexus.clock;

import android.app.Activity;
import android.app.WallpaperManager;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.*;

public class MainActivity extends Activity {

    private ClockView clockView;
    private SharedPreferences preferences;

    private int styleIndex;
    private int faceIndex;
    private int clockPosition;

    private TextView positionValue;

    private final int[] faces = {
        Color.rgb(20, 29, 46),
        Color.rgb(17, 48, 83),
        Color.rgb(91, 65, 43),
        Color.rgb(238, 240, 244),
        Color.rgb(20, 65, 52),
        Color.BLACK
    };

    private final int[] textColors = {
        Color.WHITE,
        Color.WHITE,
        Color.WHITE,
        Color.BLACK,
        Color.WHITE,
        Color.WHITE
    };

    private final int BG = Color.rgb(8, 14, 27);
    private final int PANEL = Color.rgb(16, 27, 45);
    private final int GREEN = Color.rgb(0, 220, 150);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(145, 163, 185);

    private int dp(float value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(BG);
        window.setNavigationBarColor(BG);

        preferences = getSharedPreferences(
            "NEXUS_CLOCK_SETTINGS",
            MODE_PRIVATE
        );

        styleIndex = preferences.getInt("style", 0);
        faceIndex = preferences.getInt("face", 0);
        clockPosition = preferences.getInt("position", 50);

        createInterface();
    }

    private GradientDrawable shape(
        int color,
        int radius,
        int strokeColor
    ) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        if (strokeColor != Color.TRANSPARENT) {
            drawable.setStroke(dp(1), strokeColor);
        }

        return drawable;
    }

    private TextView text(
        String value,
        int size,
        int color,
        boolean bold
    ) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);

        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return view;
    }

    private void createInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(15), dp(10), dp(15), dp(10));
        root.setBackgroundColor(BG);

        // رأس التطبيق
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(0, dp(4), 0, dp(8));

        TextView title = text(
            "NEXUS CLOCK",
            27,
            WHITE,
            true
        );

        TextView subtitle = text(
            "TIME • DESIGN • YOUR STYLE",
            10,
            MUTED,
            true
        );

        subtitle.setLetterSpacing(0.15f);

        header.addView(title,
            new LinearLayout.LayoutParams(-1, dp(38)));

        header.addView(subtitle,
            new LinearLayout.LayoutParams(-1, dp(22)));

        root.addView(header,
            new LinearLayout.LayoutParams(-1, dp(65)));

        // بطاقة الساعة
        FrameLayout clockPanel = new FrameLayout(this);

        clockPanel.setBackground(
            shape(PANEL, 25, Color.rgb(35, 58, 82))
        );

        clockPanel.setClipToOutline(true);
        clockPanel.setElevation(dp(5));

        clockView = new ClockView(this);

        clockView.setClockStyle(styleIndex);

        clockView.setFaceColor(
            faces[faceIndex],
            textColors[faceIndex]
        );

        clockView.setClockPosition(
            (clockPosition - 50) * 2
        );

        FrameLayout.LayoutParams clockInside =
            new FrameLayout.LayoutParams(-1, -1);

        clockInside.setMargins(
            dp(5), dp(5), dp(5), dp(5)
        );

        clockPanel.addView(clockView, clockInside);

        LinearLayout.LayoutParams clockPanelParams =
            new LinearLayout.LayoutParams(-1, 0, 0.62f);

        clockPanelParams.setMargins(
            0, dp(5), 0, dp(15)
        );

        root.addView(clockPanel, clockPanelParams);

        // عنوان التحكم
        TextView controlTitle = text(
            "CUSTOMIZE YOUR CLOCK",
            11,
            MUTED,
            true
        );

        controlTitle.setGravity(Gravity.CENTER_VERTICAL);

        root.addView(controlTitle,
            new LinearLayout.LayoutParams(-1, dp(27)));

        // الأزرار الأربعة
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        controls.setWeightSum(4);

        LinearLayout styleButton = createTile(
            "◈", "الشكل"
        );

        LinearLayout faceButton = createTile(
            "◉", "الوجه"
        );

        LinearLayout positionButton = createTile(
            "↕", "الموضع"
        );

        LinearLayout wallpaperButton = createTile(
            "▣", "الخلفية"
        );

        controls.addView(styleButton, tileParams());
        controls.addView(faceButton, tileParams());
        controls.addView(positionButton, tileParams());
        controls.addView(wallpaperButton, tileParams());

        root.addView(controls,
            new LinearLayout.LayoutParams(-1, dp(86)));

        // مسافة مرنة ترفع شريط التحكم قليلًا
        View spacer = new View(this);

        root.addView(spacer,
            new LinearLayout.LayoutParams(-1, 0, 0.38f));

        // قسم تحريك الساعة
        LinearLayout positionPanel = new LinearLayout(this);
        positionPanel.setOrientation(LinearLayout.VERTICAL);
        positionPanel.setPadding(
            dp(12), dp(7), dp(12), dp(4)
        );

        positionPanel.setBackground(
            shape(Color.rgb(15, 26, 43), 17,
                Color.rgb(32, 53, 75))
        );

        LinearLayout positionHeader = new LinearLayout(this);
        positionHeader.setGravity(Gravity.CENTER_VERTICAL);
        positionHeader.setOrientation(LinearLayout.HORIZONTAL);

        TextView positionLabel = text(
            "موضع الساعة",
            13,
            WHITE,
            true
        );

        positionLabel.setGravity(Gravity.CENTER_VERTICAL);

        positionValue = text(
            clockPosition + "%",
            12,
            GREEN,
            true
        );

        positionHeader.addView(positionLabel,
            new LinearLayout.LayoutParams(0, dp(25), 1));

        positionHeader.addView(positionValue,
            new LinearLayout.LayoutParams(dp(55), dp(25)));

        positionPanel.addView(positionHeader);

        SeekBar positionBar = new SeekBar(this);
        positionBar.setMax(100);
        positionBar.setProgress(clockPosition);

        positionBar.setProgressTintList(
            ColorStateList.valueOf(GREEN)
        );

        positionBar.setThumbTintList(
            ColorStateList.valueOf(GREEN)
        );

        positionBar.setProgressBackgroundTintList(
            ColorStateList.valueOf(
                Color.rgb(55, 73, 94)
            )
        );

        positionBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                @Override
                public void onProgressChanged(
                    SeekBar bar,
                    int progress,
                    boolean fromUser
                ) {
                    clockPosition = progress;

                    positionValue.setText(
                        progress + "%"
                    );

                    clockView.setClockPosition(
                        (progress - 50) * 2
                    );

                    if (fromUser) {
                        saveSettings();
                    }
                }

                @Override
                public void onStartTrackingTouch(
                    SeekBar bar
                ) {}

                @Override
                public void onStopTrackingTouch(
                    SeekBar bar
                ) {
                    saveSettings();
                }
            }
        );

        positionPanel.addView(positionBar,
            new LinearLayout.LayoutParams(-1, dp(35)));

        root.addView(positionPanel,
            new LinearLayout.LayoutParams(-1, dp(75)));

        // أحداث الأزرار
        styleButton.setOnClickListener(v -> {
            styleIndex = (styleIndex + 1) % 4;
            clockView.setClockStyle(styleIndex);
            saveSettings();
            showMessage("تم تغيير شكل الساعة");
        });

        faceButton.setOnClickListener(v -> {
            faceIndex = (faceIndex + 1) % faces.length;

            clockView.setFaceColor(
                faces[faceIndex],
                textColors[faceIndex]
            );

            saveSettings();
            showMessage("تم تغيير وجه الساعة");
        });

        positionButton.setOnClickListener(v -> {
            clockPosition = (clockPosition + 25) % 101;

            positionBar.setProgress(clockPosition);

            clockView.setClockPosition(
                (clockPosition - 50) * 2
            );

            positionValue.setText(
                clockPosition + "%"
            );

            saveSettings();
        });

        wallpaperButton.setOnClickListener(
            v -> openLiveWallpaper()
        );

        setContentView(root);
    }

    // تصميم بطاقة الزر
    private LinearLayout createTile(
        String symbol,
        String label
    ) {

        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setClickable(true);
        tile.setFocusable(true);
        tile.setElevation(dp(4));

        GradientDrawable background = shape(
            Color.rgb(23, 42, 64),
            17,
            Color.rgb(48, 76, 103)
        );

        RippleDrawable ripple = new RippleDrawable(
            ColorStateList.valueOf(
                Color.argb(65, 0, 220, 150)
            ),
            background,
            null
        );

        tile.setBackground(ripple);

        TextView icon = text(
            symbol,
            25,
            GREEN,
            true
        );

        TextView name = text(
            label,
            12,
            WHITE,
            true
        );

        tile.addView(icon,
            new LinearLayout.LayoutParams(-1, dp(38)));

        tile.addView(name,
            new LinearLayout.LayoutParams(-1, dp(25)));

        return tile;
    }

    private LinearLayout.LayoutParams tileParams() {

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, dp(78), 1);

        params.setMargins(
            dp(4), dp(3), dp(4), dp(3)
        );

        return params;
    }

    // فتح شاشة الخلفية الحية
    private void openLiveWallpaper() {

        ComponentName wallpaperComponent =
            new ComponentName(
                this,
                NexusWallpaperService.class
            );

        Intent liveIntent = new Intent(
            WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER
        );

        liveIntent.putExtra(
            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
            wallpaperComponent
        );

        try {
            startActivity(liveIntent);
            return;

        } catch (Exception firstError) {
            android.util.Log.e(
                "NEXUS_CLOCK",
                "Live wallpaper preview failed",
                firstError
            );
        }

        try {
            Intent chooser = new Intent(
                WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER
            );

            startActivity(chooser);
            return;

        } catch (Exception secondError) {
            android.util.Log.e(
                "NEXUS_CLOCK",
                "Wallpaper chooser failed",
                secondError
            );
        }

        try {
            Intent systemWallpaper = new Intent(
                Intent.ACTION_SET_WALLPAPER
            );

            startActivity(systemWallpaper);

        } catch (Exception finalError) {

            android.util.Log.e(
                "NEXUS_CLOCK",
                "System wallpaper screen failed",
                finalError
            );

            showMessage(
                "تعذر فتح شاشة الخلفيات في الهاتف"
            );
        }
    }

    private void saveSettings() {

        preferences.edit()
            .putInt("style", styleIndex)
            .putInt("face", faceIndex)
            .putInt("position", clockPosition)
            .apply();
    }

    private void showMessage(String message) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show();
    }
}

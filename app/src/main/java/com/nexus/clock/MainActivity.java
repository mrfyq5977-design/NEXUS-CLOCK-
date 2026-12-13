
package com.nexus.clock;

import android.app.Activity;
import android.app.WallpaperManager;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.ActivityNotFoundException;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    private ClockView clockView;
    private SharedPreferences preferences;

    private int styleIndex, faceIndex, clockPosition;

    private final int[] faces = {
        Color.rgb(20,29,46),
        Color.rgb(17,48,83),
        Color.rgb(91,65,43),
        Color.rgb(238,240,244),
        Color.rgb(20,65,52),
        Color.BLACK
    };

    private final int[] textColors = {
        Color.WHITE, Color.WHITE, Color.WHITE,
        Color.BLACK, Color.WHITE, Color.WHITE
    };

    private int dp(float value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences(
            "NEXUS_CLOCK_SETTINGS", MODE_PRIVATE
        );

        styleIndex = preferences.getInt("style", 0);
        faceIndex = preferences.getInt("face", 0);
        clockPosition = preferences.getInt("position", 50);

        createInterface();
    }

    private void createInterface() {

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        mainLayout.setPadding(dp(10), dp(8), dp(10), dp(8));
        mainLayout.setBackgroundColor(Color.rgb(10,15,28));

        TextView title = new TextView(this);
        title.setText("NEXUS CLOCK");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);

        mainLayout.addView(title,
            new LinearLayout.LayoutParams(-1, dp(55)));

        clockView = new ClockView(this);
        clockView.setClockStyle(styleIndex);
        clockView.setFaceColor(
            faces[faceIndex], textColors[faceIndex]
        );
        clockView.setClockPosition(
            (clockPosition - 50) * 2
        );

        // مساحة الساعة
        LinearLayout.LayoutParams clockParams =
            new LinearLayout.LayoutParams(-1, 0, 0.65f);

        clockParams.setMargins(0, dp(4), 0, dp(4));
        mainLayout.addView(clockView, clockParams);

        // الأزرار الأربعة بجانب بعضها
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        controls.setWeightSum(4);

        Button styleButton = createButton("الشكل");
        Button faceButton = createButton("الوجه");
        Button positionButton = createButton("الموضع");
        Button wallpaperButton = createButton("الخلفية");

        controls.addView(styleButton, buttonParams());
        controls.addView(faceButton, buttonParams());
        controls.addView(positionButton, buttonParams());
        controls.addView(wallpaperButton, buttonParams());

        mainLayout.addView(controls,
            new LinearLayout.LayoutParams(-1, dp(82)));

        // مساحة فارغة لرفع الأزرار عن أسفل الشاشة
        View spacer = new View(this);
        mainLayout.addView(spacer,
            new LinearLayout.LayoutParams(-1, 0, 0.35f));

        // شريط تحريك الساعة
        SeekBar positionBar = new SeekBar(this);
        positionBar.setMax(100);
        positionBar.setProgress(clockPosition);

        positionBar.setProgressTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(0,220,150)
            )
        );

        positionBar.setThumbTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(0,220,150)
            )
        );

        positionBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                public void onProgressChanged(
                    SeekBar bar, int progress, boolean user
                ) {
                    clockPosition = progress;

                    clockView.setClockPosition(
                        (progress - 50) * 2
                    );

                    if (user) saveSettings();
                }

                public void onStartTrackingTouch(SeekBar bar) {}

                public void onStopTrackingTouch(SeekBar bar) {
                    saveSettings();
                }
            }
        );

        mainLayout.addView(positionBar,
            new LinearLayout.LayoutParams(-1, dp(42)));

        // تغيير الشكل
        styleButton.setOnClickListener(v -> {
            styleIndex = (styleIndex + 1) % 4;
            clockView.setClockStyle(styleIndex);
            saveSettings();
        });

        // تغيير لون وجه الساعة
        faceButton.setOnClickListener(v -> {
            faceIndex = (faceIndex + 1) % faces.length;

            clockView.setFaceColor(
                faces[faceIndex], textColors[faceIndex]
            );

            saveSettings();
        });

        // تغيير موضع الساعة
        positionButton.setOnClickListener(v -> {
            clockPosition = (clockPosition + 25) % 101;
            positionBar.setProgress(clockPosition);

            clockView.setClockPosition(
                (clockPosition - 50) * 2
            );

            saveSettings();
        });

        // فتح إعداد تعيين الخلفية الحية
        wallpaperButton.setOnClickListener(v -> openLiveWallpaper());

        setContentView(mainLayout);
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, dp(74), 1);

        params.setMargins(dp(3), dp(3), dp(3), dp(3));
        return params;
    }

    private Button createButton(String text) {

        Button button = new Button(this);

        button.setText(text);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setTypeface(null, 1);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(2), dp(2), dp(2), dp(2));
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setStateListAnimator(null);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(35,55,80));
        background.setCornerRadius(dp(13));
        background.setStroke(dp(1), Color.rgb(55,85,115));

        button.setBackground(background);
        button.setElevation(dp(3));

        return button;
    }

    private void openLiveWallpaper() {

        try {
            Intent intent = new Intent(
                WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER
            );

            intent.putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                new ComponentName(
                    this,
                    NexusWallpaperService.class
                )
            );

            startActivity(intent);

        } catch (ActivityNotFoundException e) {

            try {
                startActivity(new Intent(
                    WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER
                ));
            } catch (Exception error) {
                Toast.makeText(
                    this,
                    "تعذر فتح إعداد الخلفية",
                    Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void saveSettings() {
        preferences.edit()
            .putInt("style", styleIndex)
            .putInt("face", faceIndex)
            .putInt("position", clockPosition)
            .apply();
    }
}

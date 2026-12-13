
package com.nexus.clock;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.content.SharedPreferences;

public class MainActivity extends Activity {

    private ClockView clockView;
    private LinearLayout mainLayout;
    private SharedPreferences preferences;

    private int styleIndex;
    private int faceIndex;
    private int clockPosition;

    private TextView styleLabel;
    private TextView faceLabel;
    private TextView positionLabel;

    private final String[] styles = {
        "العصر الحجري | Stone Age",
        "العصر الكلاسيكي | Classic",
        "العصر القديم | Vintage",
        "العصر الحديث | Modern"
    };

    private final String[] faces = {
        "داكن | Dark",
        "أزرق | Blue",
        "بني حجري | Stone",
        "أبيض | White",
        "أخضر | Green",
        "أسود | Black"
    };

    private final int[] faceColors = {
        Color.rgb(20, 29, 46),
        Color.rgb(17, 48, 83),
        Color.rgb(91, 65, 43),
        Color.rgb(238, 240, 244),
        Color.rgb(20, 65, 52),
        Color.rgb(5, 5, 8)
    };

    private final int[] textColors = {
        Color.WHITE,
        Color.WHITE,
        Color.WHITE,
        Color.BLACK,
        Color.WHITE,
        Color.WHITE
    };

    private int appBackground = Color.rgb(10, 15, 28);
    private int accentColor = Color.rgb(0, 220, 150);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences(
            "NEXUS_CLOCK_SETTINGS",
            MODE_PRIVATE
        );

        // استرجاع الإعدادات المحفوظة
        styleIndex = preferences.getInt("style", 0);
        faceIndex = preferences.getInt("face", 0);
        clockPosition = preferences.getInt("position", 50);

        createInterface();
    }

    private void createInterface() {

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(18, 12, 18, 15);
        mainLayout.setBackgroundColor(appBackground);

        TextView title = new TextView(this);
        title.setText("NEXUS CLOCK");
        title.setTextSize(27);
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(0.15f);

        mainLayout.addView(title,
            new LinearLayout.LayoutParams(
                -1, 65
            )
        );

        clockView = new ClockView(this);

        clockView.setClockStyle(styleIndex);
        clockView.setFaceColor(
            faceColors[faceIndex],
            textColors[faceIndex]
        );

        clockView.setClockPosition(
            (clockPosition - 50) * 2
        );

        LinearLayout.LayoutParams clockParams =
            new LinearLayout.LayoutParams(
                -1, 0, 1
            );

        clockParams.setMargins(0, 5, 0, 5);

        mainLayout.addView(clockView, clockParams);

        // عنوان التصاميم
        TextView designTitle = createLabel(
            "تصميم الساعة | CLOCK DESIGN"
        );

        mainLayout.addView(designTitle);

        styleLabel = createLabel(
            styles[styleIndex]
        );

        mainLayout.addView(styleLabel);

        Button styleButton = createButton(
            "تغيير شكل الساعة | Change Clock"
        );

        styleButton.setOnClickListener(v -> {
            styleIndex = (styleIndex + 1) % styles.length;

            clockView.setClockStyle(styleIndex);

            styleLabel.setText(styles[styleIndex]);

            saveSettings();
        });

        mainLayout.addView(styleButton);

        // خلفية وجه الساعة
        faceLabel = createLabel(
            faces[faceIndex]
        );

        mainLayout.addView(faceLabel);

        Button faceButton = createButton(
            "تغيير وجه الساعة | Change Face"
        );

        faceButton.setOnClickListener(v -> {

            faceIndex = (faceIndex + 1) % faces.length;

            clockView.setFaceColor(
                faceColors[faceIndex],
                textColors[faceIndex]
            );

            faceLabel.setText(faces[faceIndex]);

            saveSettings();
        });

        mainLayout.addView(faceButton);

        // تحريك الساعة للأعلى والأسفل
        positionLabel = createLabel(
            "موضع الساعة | CLOCK POSITION"
        );

        mainLayout.addView(positionLabel);

        SeekBar positionBar = new SeekBar(this);

        positionBar.setMax(100);
        positionBar.setProgress(clockPosition);
        positionBar.setProgressTintList(
            android.content.res.ColorStateList.valueOf(
                accentColor
            )
        );

        positionBar.setThumbTintList(
            android.content.res.ColorStateList.valueOf(
                accentColor
            )
        );

        positionBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                @Override
                public void onProgressChanged(
                    SeekBar seekBar,
                    int progress,
                    boolean fromUser
                ) {
                    clockPosition = progress;

                    clockView.setClockPosition(
                        (progress - 50) * 2
                    );

                    positionLabel.setText(
                        "موضع الساعة: " +
                        (progress < 50
                            ? "أعلى | UP"
                            : progress > 50
                                ? "أسفل | DOWN"
                                : "الوسط | CENTER")
                    );

                    if (fromUser) {
                        saveSettings();
                    }
                }

                @Override
                public void onStartTrackingTouch(
                    SeekBar seekBar
                ) {}

                @Override
                public void onStopTrackingTouch(
                    SeekBar seekBar
                ) {
                    saveSettings();
                }
            }
        );

        mainLayout.addView(positionBar,
            new LinearLayout.LayoutParams(
                -1, 55
            )
        );

        // زر إعادة ضبط الموضع
        Button resetButton = createButton(
            "إعادة ضبط الموضع | Reset Position"
        );

        resetButton.setOnClickListener(v -> {
            clockPosition = 50;
            positionBar.setProgress(50);
            clockView.setClockPosition(0);
            saveSettings();
        });

        mainLayout.addView(resetButton);

        setContentView(mainLayout);
    }

    private TextView createLabel(String text) {

        TextView label = new TextView(this);

        label.setText(text);
        label.setTextSize(13);
        label.setTextColor(Color.LTGRAY);
        label.setGravity(Gravity.CENTER);
        label.setPadding(2, 5, 2, 5);

        return label;
    }

    private Button createButton(String text) {

        Button button = new Button(this);

        button.setText(text);
        button.setTextSize(13);
        button.setAllCaps(false);

        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(28, 43, 63)
            )
        );

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                -1, 49
            );

        params.setMargins(3, 3, 3, 3);

        button.setLayoutParams(params);

        return button;
    }

    private void saveSettings() {

        preferences.edit()
            .putInt("style", styleIndex)
            .putInt("face", faceIndex)
            .putInt("position", clockPosition)
            .apply();
    }
}

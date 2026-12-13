
package com.nexus.clock;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;

public class MainActivity extends Activity {

    private ClockView clockView;
    private LinearLayout mainLayout;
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

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(12, 8, 12, 10);
        mainLayout.setBackgroundColor(Color.rgb(10,15,28));

        TextView title = new TextView(this);
        title.setText("NEXUS CLOCK");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);

        mainLayout.addView(title,
            new LinearLayout.LayoutParams(-1, 55));

        clockView = new ClockView(this);
        clockView.setClockStyle(styleIndex);
        clockView.setFaceColor(
            faces[faceIndex], textColors[faceIndex]
        );
        clockView.setClockPosition(
            (clockPosition - 50) * 2
        );

        LinearLayout.LayoutParams clockParams =
            new LinearLayout.LayoutParams(-1, 0, 1);

        clockParams.setMargins(0, 5, 0, 8);
        mainLayout.addView(clockView, clockParams);

        // الأزرار الثلاثة بجانب بعضها
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        controls.setWeightSum(3);

        Button styleButton = createButton("الشكل\nSTYLE");
        Button faceButton = createButton("الوجه\nFACE");
        Button positionButton = createButton("الموضع\nMOVE");

        controls.addView(styleButton, buttonParams());
        controls.addView(faceButton, buttonParams());
        controls.addView(positionButton, buttonParams());

        mainLayout.addView(controls,
            new LinearLayout.LayoutParams(-1, 58));

        // تحريك الساعة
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
            new LinearLayout.LayoutParams(-1, 42));

        styleButton.setOnClickListener(v -> {
            styleIndex = (styleIndex + 1) % 4;
            clockView.setClockStyle(styleIndex);
            saveSettings();
        });

        faceButton.setOnClickListener(v -> {
            faceIndex = (faceIndex + 1) % faces.length;
            clockView.setFaceColor(
                faces[faceIndex], textColors[faceIndex]
            );
            saveSettings();
        });

        positionButton.setOnClickListener(v -> {
            clockPosition = (clockPosition + 25) % 101;
            positionBar.setProgress(clockPosition);
            clockView.setClockPosition(
                (clockPosition - 50) * 2
            );
            saveSettings();
        });

        setContentView(mainLayout);
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, 54, 1);

        params.setMargins(3, 2, 3, 2);
        return params;
    }

    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(11);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);

        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(35,55,80)
            )
        );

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

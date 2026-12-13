
package com.nexus.clock;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private ClockView clockView;
    private LinearLayout mainLayout;
    private boolean darkMode = true;
    private int colorIndex = 0;

    private final int[] colors = {
        Color.rgb(0, 220, 150),
        Color.CYAN,
        Color.YELLOW,
        Color.MAGENTA,
        Color.WHITE,
        Color.rgb(255, 120, 50)
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(20, 30, 20, 20);
        mainLayout.setBackgroundColor(Color.rgb(10, 15, 28));

        TextView title = new TextView(this);
        title.setText("NEXUS CLOCK");
        title.setTextSize(27);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(0.15f);

        mainLayout.addView(title,
            new LinearLayout.LayoutParams(
                -1, 90
            )
        );

        clockView = new ClockView(this);

        LinearLayout.LayoutParams clockParams =
            new LinearLayout.LayoutParams(
                -1, 0, 1
            );

        clockParams.setMargins(0, 10, 0, 10);
        mainLayout.addView(clockView, clockParams);

        Button colorButton = createButton("تغيير لون الساعة");
        colorButton.setOnClickListener(v -> {
            colorIndex = (colorIndex + 1) % colors.length;
            clockView.setClockColor(colors[colorIndex]);
        });

        mainLayout.addView(colorButton);

        Button themeButton = createButton("تغيير الخلفية");
        themeButton.setOnClickListener(v -> {
            darkMode = !darkMode;

            int background = darkMode
                ? Color.rgb(10, 15, 28)
                : Color.rgb(240, 244, 250);

            int textColor = darkMode
                ? Color.WHITE
                : Color.BLACK;

            mainLayout.setBackgroundColor(background);
            title.setTextColor(textColor);
            clockView.setBackgroundColor(background);
        });

        mainLayout.addView(themeButton);

        setContentView(mainLayout);
    }

    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(16);
        button.setAllCaps(false);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                -1, 60
            );

        params.setMargins(5, 8, 5, 8);
        button.setLayoutParams(params);

        return button;
    }
}

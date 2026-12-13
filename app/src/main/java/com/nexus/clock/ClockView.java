
package com.nexus.clock;

import android.content.Context;
import android.view.View;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.RectF;

import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class ClockView extends View {

    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int clockColor = Color.rgb(0, 220, 150);
    private int faceColor = Color.rgb(20, 29, 46);
    private int numberColor = Color.WHITE;

    private int styleIndex = 0;
    private float verticalOffset = 0;

    private final String[] romanNumbers = {
        "XII", "I", "II", "III",
        "IV", "V", "VI", "VII",
        "VIII", "IX", "X", "XI"
    };

    public ClockView(Context context) {
        super(context);

        setBackgroundColor(Color.TRANSPARENT);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    // تغيير تصميم الساعة
    public void setClockStyle(int style) {
        styleIndex = style;
        invalidate();
    }

    // تغيير خلفية وجه الساعة
    public void setFaceColor(
        int backgroundColor,
        int foregroundColor
    ) {
        faceColor = backgroundColor;
        numberColor = foregroundColor;
        invalidate();
    }

    // تغيير ارتفاع الساعة
    public void setClockPosition(float offset) {
        verticalOffset = offset;
        invalidate();
    }

    private void setPaint(
        int color,
        float stroke,
        Paint.Style style
    ) {
        paint.setColor(color);
        paint.setStrokeWidth(stroke);
        paint.setStyle(style);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setTypeface(Typeface.DEFAULT);
    }

    private void drawCircle(
        Canvas canvas,
        float x,
        float y,
        float radius,
        int color,
        float stroke,
        Paint.Style style
    ) {
        setPaint(color, stroke, style);
        canvas.drawCircle(x, y, radius, paint);
    }

    private void drawHand(
        Canvas canvas,
        float cx,
        float cy,
        float length,
        float degrees,
        float stroke,
        int color
    ) {
        double angle = Math.toRadians(degrees - 90);

        float x = cx +
            (float)Math.cos(angle) * length;

        float y = cy +
            (float)Math.sin(angle) * length;

        setPaint(color, stroke, Paint.Style.STROKE);

        canvas.drawLine(cx, cy, x, y, paint);
    }

    private void drawNumber(
        Canvas canvas,
        String number,
        float x,
        float y,
        float size,
        int color,
        boolean bold
    ) {
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);

        paint.setTypeface(
            bold
                ? Typeface.create(
                    Typeface.DEFAULT,
                    Typeface.BOLD
                )
                : Typeface.DEFAULT
        );

        canvas.drawText(number, x, y, paint);
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();

        float cx = width / 2f;

        float radius = Math.min(
            width * 0.40f,
            height * 0.27f
        );

        if (radius <= 0) return;

        float cy = height * 0.38f + verticalOffset;

        // منع خروج الساعة عن المساحة
        cy = Math.max(
            radius + 8,
            Math.min(height - radius - 115, cy)
        );

        // خلفية وجه الساعة
        drawCircle(
            canvas,
            cx,
            cy,
            radius,
            faceColor,
            0,
            Paint.Style.FILL
        );

        // الإطار الخارجي
        drawCircle(
            canvas,
            cx,
            cy,
            radius,
            styleIndex == 0
                ? Color.rgb(180, 150, 95)
                : clockColor,
            styleIndex == 0 ? 9 : 5,
            Paint.Style.STROKE
        );

        // تصميم العصر الحجري
        if (styleIndex == 0) {

            drawCircle(
                canvas,
                cx,
                cy,
                radius * 0.91f,
                Color.rgb(190, 155, 100),
                2,
                Paint.Style.STROKE
            );

            drawCircle(
                canvas,
                cx,
                cy,
                radius * 0.84f,
                Color.rgb(120, 100, 75),
                3,
                Paint.Style.STROKE
            );
        }

        // تصميم الساعة الكلاسيكية
        if (styleIndex == 1) {

            drawCircle(
                canvas,
                cx,
                cy,
                radius * 0.93f,
                Color.rgb(220, 190, 130),
                3,
                Paint.Style.STROKE
            );
        }

        // تصميم الساعة القديمة
        if (styleIndex == 2) {

            drawCircle(
                canvas,
                cx,
                cy,
                radius * 0.94f,
                Color.rgb(200, 170, 110),
                2,
                Paint.Style.STROKE
            );
        }

        // علامات الدقائق
        for (int i = 0; i < 60; i++) {

            double angle = Math.toRadians(
                i * 6 - 90
            );

            float start = radius * 0.89f;

            float end = (i % 5 == 0)
                ? radius * 0.76f
                : radius * 0.84f;

            float x1 = cx +
                (float)Math.cos(angle) * start;

            float y1 = cy +
                (float)Math.sin(angle) * start;

            float x2 = cx +
                (float)Math.cos(angle) * end;

            float y2 = cy +
                (float)Math.sin(angle) * end;

            int tickColor =
                styleIndex == 0
                    ? Color.rgb(220, 185, 125)
                    : numberColor;

            setPaint(
                tickColor,
                i % 5 == 0 ? 4 : 1.5f,
                Paint.Style.STROKE
            );

            canvas.drawLine(x1, y1, x2, y2, paint);
        }

        // أرقام الساعة
        for (int i = 1; i <= 12; i++) {

            double angle = Math.toRadians(
                i * 30 - 90
            );

            float distance = radius * 0.64f;

            float x = cx +
                (float)Math.cos(angle) * distance;

            float y = cy +
                (float)Math.sin(angle) * distance
                + radius * 0.045f;

            String number;

            if (styleIndex == 0) {
                number = String.valueOf(i);
            } else if (styleIndex == 1) {
                number = romanNumbers[i % 12];
            } else if (styleIndex == 2) {
                number = String.valueOf(i);
            } else {
                number = String.valueOf(i);
            }

            drawNumber(
                canvas,
                number,
                x,
                y,
                radius * (
                    styleIndex == 1 ? 0.105f : 0.13f
                ),
                styleIndex == 0
                    ? Color.rgb(235, 205, 155)
                    : numberColor,
                true
            );
        }

        // الوقت الحالي
        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR);
        int minute = calendar.get(Calendar.MINUTE);
        int second = calendar.get(Calendar.SECOND);

        if (hour == 0) hour = 12;

        // عقرب الساعات
        drawHand(
            canvas,
            cx,
            cy,
            radius * 0.46f,
            (hour + minute / 60f) * 30f,
            8,
            numberColor
        );

        // عقرب الدقائق
        drawHand(
            canvas,
            cx,
            cy,
            radius * 0.68f,
            (minute + second / 60f) * 6f,
            5,
            clockColor
        );

        // عقرب الثواني
        drawHand(
            canvas,
            cx,
            cy,
            radius * 0.78f,
            second * 6f,
            2,
            Color.RED
        );

        // مركز الساعة
        drawCircle(
            canvas,
            cx,
            cy,
            radius * 0.055f,
            clockColor,
            0,
            Paint.Style.FILL
        );

        // الوقت بالإنجليزية
        String englishTime =
            new SimpleDateFormat(
                "hh:mm:ss a",
                Locale.ENGLISH
            ).format(calendar.getTime());

        // الوقت بالعربية
        String arabicTime =
            new SimpleDateFormat(
                "hh:mm:ss a",
                new Locale("ar")
            ).format(calendar.getTime());

        float textStart = cy + radius + 38;

        drawNumber(
            canvas,
            englishTime,
            cx,
            textStart,
            radius * 0.15f,
            clockColor,
            true
        );

        drawNumber(
            canvas,
            arabicTime,
            cx,
            textStart + 31,
            radius * 0.13f,
            numberColor,
            true
        );

        // التاريخ الإنجليزي
        String englishDate =
            new SimpleDateFormat(
                "EEEE, dd MMMM yyyy",
                Locale.ENGLISH
            ).format(calendar.getTime());

        // التاريخ العربي
        String arabicDate =
            new SimpleDateFormat(
                "EEEE، dd MMMM yyyy",
                new Locale("ar")
            ).format(calendar.getTime());

        drawNumber(
            canvas,
            englishDate,
            cx,
            textStart + 65,
            radius * 0.075f,
            numberColor,
            false
        );

        drawNumber(
            canvas,
            arabicDate,
            cx,
            textStart + 88,
            radius * 0.075f,
            numberColor,
            false
        );

        // تحديث الوقت كل ثانية
        postInvalidateDelayed(1000);
    }
}

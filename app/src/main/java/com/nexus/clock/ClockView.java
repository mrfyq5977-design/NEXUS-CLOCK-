
package com.nexus.clock;

import android.content.Context;
import android.view.View;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;

import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class ClockView extends View {

    private Paint paint;
    private int clockColor = Color.rgb(0, 220, 150);

    public ClockView(Context context) {
        super(context);

        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setClockColor(int color) {
        clockColor = color;
        invalidate();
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
        paint.setColor(color);
        paint.setStrokeWidth(stroke);
        paint.setStyle(style);
        canvas.drawCircle(x, y, radius, paint);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();

        float centerX = width / 2f;
        float centerY = height * 0.43f;

        float radius = Math.min(width * 0.40f,
                                height * 0.35f);

        if (radius <= 0) return;

        // خلفية الساعة
        drawCircle(
            canvas, centerX, centerY,
            radius, Color.rgb(20, 29, 46),
            0, Paint.Style.FILL
        );

        // إطار الساعة
        drawCircle(
            canvas, centerX, centerY,
            radius, clockColor,
            5, Paint.Style.STROKE
        );

        // علامات الأرقام
        for (int i = 0; i < 60; i++) {

            double angle = Math.toRadians(i * 6 - 90);

            float start = radius * 0.86f;

            float end = (i % 5 == 0)
                ? radius * 0.73f
                : radius * 0.80f;

            float x1 = centerX +
                (float)Math.cos(angle) * start;

            float y1 = centerY +
                (float)Math.sin(angle) * start;

            float x2 = centerX +
                (float)Math.cos(angle) * end;

            float y2 = centerY +
                (float)Math.sin(angle) * end;

            paint.setColor(i % 5 == 0
                ? Color.WHITE : Color.GRAY);

            paint.setStrokeWidth(i % 5 == 0 ? 4 : 2);
            canvas.drawLine(x1, y1, x2, y2, paint);
        }

        // أرقام الساعة
        paint.setColor(Color.WHITE);
        paint.setTextSize(radius * 0.14f);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextAlign(Paint.Align.CENTER);

        for (int i = 1; i <= 12; i++) {

            double angle = Math.toRadians(i * 30 - 90);

            float x = centerX +
                (float)Math.cos(angle) * radius * 0.62f;

            float y = centerY +
                (float)Math.sin(angle) * radius * 0.62f
                + radius * 0.05f;

            canvas.drawText(
                String.valueOf(i), x, y, paint
            );
        }

        // الوقت الحالي
        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR);
        int minute = calendar.get(Calendar.MINUTE);
        int second = calendar.get(Calendar.SECOND);

        // عقرب الساعات
        drawHand(
            canvas, centerX, centerY,
            radius * 0.48f,
            (hour + minute / 60f) * 30f,
            9, Color.WHITE
        );

        // عقرب الدقائق
        drawHand(
            canvas, centerX, centerY,
            radius * 0.68f,
            (minute + second / 60f) * 6f,
            6, clockColor
        );

        // عقرب الثواني
        drawHand(
            canvas, centerX, centerY,
            radius * 0.78f,
            second * 6f,
            2, Color.RED
        );

        // مركز العقارب
        drawCircle(
            canvas, centerX, centerY,
            radius * 0.055f,
            clockColor, 0, Paint.Style.FILL
        );

        // الوقت الرقمي
        String digitalTime =
            new SimpleDateFormat(
                "hh:mm:ss a",
                Locale.getDefault()
            ).format(calendar.getTime());

        paint.setColor(clockColor);
        paint.setTextSize(radius * 0.19f);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextAlign(Paint.Align.CENTER);

        canvas.drawText(
            digitalTime,
            centerX,
            centerY + radius + 75,
            paint
        );

        // التاريخ
        String date =
            new SimpleDateFormat(
                "EEEE, dd MMMM yyyy",
                Locale.getDefault()
            ).format(calendar.getTime());

        paint.setColor(Color.LTGRAY);
        paint.setTextSize(radius * 0.09f);
        paint.setTypeface(Typeface.DEFAULT);

        canvas.drawText(
            date,
            centerX,
            centerY + radius + 115,
            paint
        );

        // تحديث الساعة كل ثانية
        postInvalidateDelayed(1000);
    }

    private void drawHand(
        Canvas canvas,
        float centerX,
        float centerY,
        float length,
        float degrees,
        float stroke,
        int color
    ) {
        double angle = Math.toRadians(degrees - 90);

        float endX = centerX +
            (float)Math.cos(angle) * length;

        float endY = centerY +
            (float)Math.sin(angle) * length;

        paint.setColor(color);
        paint.setStrokeWidth(stroke);
        paint.setStrokeCap(Paint.Cap.ROUND);

        canvas.drawLine(
            centerX, centerY,
            endX, endY,
            paint
        );
    }
}

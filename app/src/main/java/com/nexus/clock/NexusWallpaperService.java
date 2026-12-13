
package com.nexus.clock;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class NexusWallpaperService extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new ClockEngine();
    }

    private class ClockEngine extends Engine {

        private final Handler handler =
            new Handler(Looper.getMainLooper());

        private final Paint paint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

        private boolean visible = false;
        private boolean surfaceReady = false;

        private final Runnable drawTask = new Runnable() {
            @Override
            public void run() {
                if (!visible || !surfaceReady) return;

                drawClock();

                if (visible && surfaceReady) {
                    handler.postDelayed(this, 1000);
                }
            }
        };

        @Override
        public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            handler.removeCallbacks(drawTask);

            if (visible && surfaceReady) {
                handler.post(drawTask);
            }
        }

        @Override
        public void onSurfaceChanged(
            SurfaceHolder holder,
            int format,
            int width,
            int height
        ) {
            super.onSurfaceChanged(
                holder, format, width, height
            );

            surfaceReady = true;

            handler.removeCallbacks(drawTask);

            if (visible) {
                handler.post(drawTask);
            } else {
                drawClock();
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            surfaceReady = false;
            handler.removeCallbacks(drawTask);

            super.onSurfaceDestroyed(holder);
        }

        private void drawClock() {

            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;

            try {
                canvas = holder.lockCanvas();

                if (canvas == null) return;

                int width = canvas.getWidth();
                int height = canvas.getHeight();

                if (width <= 0 || height <= 0) return;

                SharedPreferences prefs =
                    NexusWallpaperService.this
                    .getSharedPreferences(
                        "NEXUS_CLOCK_SETTINGS",
                        MODE_PRIVATE
                    );

                int[] faces = {
                    Color.rgb(20,29,46),
                    Color.rgb(17,48,83),
                    Color.rgb(91,65,43),
                    Color.rgb(238,240,244),
                    Color.rgb(20,65,52),
                    Color.BLACK
                };

                int[] textColors = {
                    Color.WHITE,
                    Color.WHITE,
                    Color.WHITE,
                    Color.BLACK,
                    Color.WHITE,
                    Color.WHITE
                };

                int face = prefs.getInt("face", 0);
                face = Math.max(0, Math.min(face, 5));

                int style = prefs.getInt("style", 0);
                int position = prefs.getInt("position", 50);

                int background = faces[face];
                int foreground = textColors[face];

                canvas.drawColor(Color.rgb(10,15,28));

                float cx = width / 2f;
                float cy = height / 2f
                    + (position - 50) * 2f;

                float radius = Math.min(
                    width * 0.36f,
                    height * 0.25f
                );

                radius = Math.max(40, radius);

                // وجه الساعة
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(background);

                canvas.drawCircle(cx, cy, radius, paint);

                // الإطار الخارجي
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(5);

                paint.setColor(
                    style == 0
                        ? Color.rgb(190,150,95)
                        : Color.rgb(0,220,150)
                );

                canvas.drawCircle(cx, cy, radius, paint);

                Calendar calendar = Calendar.getInstance();

                int hour = calendar.get(Calendar.HOUR);
                int minute = calendar.get(Calendar.MINUTE);
                int second = calendar.get(Calendar.SECOND);

                if (hour == 0) hour = 12;

                // علامات الساعة
                for (int i = 0; i < 60; i++) {

                    double angle =
                        Math.toRadians(i * 6 - 90);

                    float start = radius * 0.87f;

                    float end = radius *
                        (i % 5 == 0 ? 0.75f : 0.82f);

                    float x1 = cx +
                        (float)Math.cos(angle) * start;

                    float y1 = cy +
                        (float)Math.sin(angle) * start;

                    float x2 = cx +
                        (float)Math.cos(angle) * end;

                    float y2 = cy +
                        (float)Math.sin(angle) * end;

                    paint.setColor(foreground);
                    paint.setStrokeWidth(
                        i % 5 == 0 ? 4 : 1.5f
                    );

                    canvas.drawLine(x1,y1,x2,y2,paint);
                }

                // أرقام الساعة
                paint.setStyle(Paint.Style.FILL);
                paint.setTypeface(Typeface.DEFAULT_BOLD);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(radius * 0.13f);
                paint.setColor(foreground);

                String[] roman = {
                    "XII","I","II","III","IV","V",
                    "VI","VII","VIII","IX","X","XI"
                };

                for (int i = 1; i <= 12; i++) {

                    double angle =
                        Math.toRadians(i * 30 - 90);

                    float x = cx +
                        (float)Math.cos(angle) * radius * 0.63f;

                    float y = cy +
                        (float)Math.sin(angle) * radius * 0.63f
                        + radius * 0.045f;

                    String number = style == 1
                        ? roman[i % 12]
                        : String.valueOf(i);

                    canvas.drawText(number, x, y, paint);
                }

                // عقرب الساعات
                drawHand(
                    canvas, cx, cy,
                    radius * 0.45f,
                    (hour + minute / 60f) * 30f,
                    8, foreground
                );

                // عقرب الدقائق
                drawHand(
                    canvas, cx, cy,
                    radius * 0.67f,
                    (minute + second / 60f) * 6f,
                    5, Color.rgb(0,220,150)
                );

                // عقرب الثواني
                drawHand(
                    canvas, cx, cy,
                    radius * 0.78f,
                    second * 6f,
                    2, Color.RED
                );

                // مركز الساعة
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.rgb(0,220,150));

                canvas.drawCircle(
                    cx, cy, radius * 0.055f, paint
                );

                // الوقت
                String englishTime =
                    new SimpleDateFormat(
                        "hh:mm:ss a",
                        Locale.ENGLISH
                    ).format(calendar.getTime());

                String arabicTime =
                    new SimpleDateFormat(
                        "hh:mm:ss a",
                        new Locale("ar")
                    ).format(calendar.getTime());

                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.DEFAULT_BOLD);
                paint.setTextSize(32);
                paint.setColor(Color.rgb(0,220,150));

                canvas.drawText(
                    englishTime,
                    cx,
                    cy + radius + 65,
                    paint
                );

                paint.setTextSize(27);
                paint.setColor(foreground);

                canvas.drawText(
                    arabicTime,
                    cx,
                    cy + radius + 105,
                    paint
                );

                // التاريخ
                String englishDate =
                    new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy",
                        Locale.ENGLISH
                    ).format(calendar.getTime());

                String arabicDate =
                    new SimpleDateFormat(
                        "EEEE، dd MMMM yyyy",
                        new Locale("ar")
                    ).format(calendar.getTime());

                paint.setTextSize(18);

                canvas.drawText(
                    englishDate,
                    cx,
                    cy + radius + 145,
                    paint
                );

                canvas.drawText(
                    arabicDate,
                    cx,
                    cy + radius + 175,
                    paint
                );

            } catch (Exception e) {

                android.util.Log.e(
                    "NEXUS_CLOCK",
                    "Wallpaper drawing error",
                    e
                );

            } finally {

                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas);
                    } catch (Exception e) {
                        android.util.Log.e(
                            "NEXUS_CLOCK",
                            "Canvas unlock error",
                            e
                        );
                    }
                }
            }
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

            double angle =
                Math.toRadians(degrees - 90);

            paint.setColor(color);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStyle(Paint.Style.STROKE);

            canvas.drawLine(
                cx,
                cy,
                cx + (float)Math.cos(angle) * length,
                cy + (float)Math.sin(angle) * length,
                paint
            );
        }

        @Override
        public void onDestroy() {
            visible = false;
            surfaceReady = false;

            handler.removeCallbacks(drawTask);

            super.onDestroy();
        }
    }
}

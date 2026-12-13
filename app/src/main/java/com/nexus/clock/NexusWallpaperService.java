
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

        private final Paint paint = new Paint(
            Paint.ANTI_ALIAS_FLAG
        );

        private boolean visible = false;

        private final Runnable drawTask = new Runnable() {
            @Override
            public void run() {
                drawClock();

                if (visible) {
                    handler.postDelayed(this, 1000);
                }
            }
        };

        @Override
        public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;

            handler.removeCallbacks(drawTask);

            if (visible) {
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

            drawClock();
        }

        private void drawClock() {

            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;

            try {
                canvas = holder.lockCanvas();

                if (canvas == null) return;

                SharedPreferences prefs =
                    getSharedPreferences(
                        "NEXUS_CLOCK_SETTINGS",
                        MODE_PRIVATE
                    );

                int face = prefs.getInt("face", 0);

                int[] faces = {
                    Color.rgb(20,29,46),
                    Color.rgb(17,48,83),
                    Color.rgb(91,65,43),
                    Color.rgb(238,240,244),
                    Color.rgb(20,65,52),
                    Color.BLACK
                };

                int[] textColors = {
                    Color.WHITE, Color.WHITE,
                    Color.WHITE, Color.BLACK,
                    Color.WHITE, Color.WHITE
                };

                face = Math.max(0, Math.min(face, 5));

                int style = prefs.getInt("style", 0);

                int position = prefs.getInt("position", 50);

                int background = faces[face];
                int foreground = textColors[face];

                canvas.drawColor(Color.rgb(10,15,28));

                float cx = canvas.getWidth() / 2f;
                float cy = canvas.getHeight() / 2f
                    + (position - 50) * 2f;

                float radius = Math.min(
                    canvas.getWidth() * 0.36f,
                    canvas.getHeight() * 0.25f
                );

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(background);

                canvas.drawCircle(cx, cy, radius, paint);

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

                for (int i = 0; i < 60; i++) {

                    double angle = Math.toRadians(i * 6 - 90);

                    float start = radius * 0.87f;
                    float end = radius * (
                        i % 5 == 0 ? 0.75f : 0.82f
                    );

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

                paint.setStyle(Paint.Style.FILL);
                paint.setTypeface(Typeface.DEFAULT_BOLD);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(radius * 0.13f);
                paint.setColor(foreground);

                for (int i = 1; i <= 12; i++) {

                    double angle = Math.toRadians(i * 30 - 90);

                    float x = cx +
                        (float)Math.cos(angle) * radius * 0.63f;

                    float y = cy +
                        (float)Math.sin(angle) * radius * 0.63f
                        + radius * 0.045f;

                    String number = style == 1
                        ? new String[]{
                            "XII","I","II","III","IV","V",
                            "VI","VII","VIII","IX","X","XI"
                          }[i % 12]
                        : String.valueOf(i);

                    canvas.drawText(number,x,y,paint);
                }

                drawHand(canvas,cx,cy,
                    radius * 0.45f,
                    (hour + minute / 60f) * 30f,
                    8,foreground);

                drawHand(canvas,cx,cy,
                    radius * 0.67f,
                    (minute + second / 60f) * 6f,
                    5,Color.rgb(0,220,150));

                drawHand(canvas,cx,cy,
                    radius * 0.78f,
                    second * 6f,
                    2,Color.RED);

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.rgb(0,220,150));

                canvas.drawCircle(
                    cx,cy,radius * 0.055f,paint
                );

                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.DEFAULT_BOLD);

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

                paint.setTextSize(32);
                paint.setColor(Color.rgb(0,220,150));

                canvas.drawText(
                    englishTime,cx,cy+radius+65,paint
                );

                paint.setTextSize(27);
                paint.setColor(foreground);

                canvas.drawText(
                    arabicTime,cx,cy+radius+105,paint
                );

                paint.setTextSize(18);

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

                canvas.drawText(
                    englishDate,cx,cy+radius+145,paint
                );

                canvas.drawText(
                    arabicDate,cx,cy+radius+175,paint
                );

            } catch (Exception e) {
                android.util.Log.e(
                    "NEXUS_CLOCK",
                    "Wallpaper drawing error",
                    e
                );
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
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
            double angle = Math.toRadians(degrees - 90);

            paint.setColor(color);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStyle(Paint.Style.STROKE);

            canvas.drawLine(
                cx,
                cy,
                cx + (float)Math.cos(angle)*length,
                cy + (float)Math.sin(angle)*length,
                paint
            );
        }

        @Override
        public void onDestroy() {
            visible = false;
            handler.removeCallbacks(drawTask);
            super.onDestroy();
        }
    }
}


package com.nexus.clock;

import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.ComponentName;
import android.widget.RemoteViews;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class NexusClockWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(
        Context context,
        AppWidgetManager manager,
        int[] ids
    ) {
        updateAll(context, manager, ids);
        scheduleUpdates(context);
    }

    public static void updateAll(
        Context context,
        AppWidgetManager manager,
        int[] ids
    ) {
        for (int id : ids) {

            RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.clock_widget
            );

            Calendar calendar = Calendar.getInstance();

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

            String englishDate =
                new SimpleDateFormat(
                    "EEE, dd MMM yyyy",
                    Locale.ENGLISH
                ).format(calendar.getTime());

            String arabicDate =
                new SimpleDateFormat(
                    "EEEE، dd MMMM yyyy",
                    new Locale("ar")
                ).format(calendar.getTime());

            views.setTextViewText(
                R.id.widget_time_en,
                englishTime
            );

            views.setTextViewText(
                R.id.widget_time_ar,
                arabicTime
            );

            views.setTextViewText(
                R.id.widget_date_en,
                englishDate
            );

            views.setTextViewText(
                R.id.widget_date_ar,
                arabicDate
            );

            manager.updateAppWidget(id, views);
        }
    }

    private void scheduleUpdates(Context context) {

        Intent intent = new Intent(
            context,
            NexusClockWidget.class
        );

        intent.setAction(
            AppWidgetManager.ACTION_APPWIDGET_UPDATE
        );

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;

        if (android.os.Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent =
            PendingIntent.getBroadcast(
                context,
                100,
                intent,
                flags
            );

        AlarmManager alarm =
            (AlarmManager) context.getSystemService(
                Context.ALARM_SERVICE
            );

        if (alarm != null) {
            alarm.setInexactRepeating(
                AlarmManager.RTC,
                System.currentTimeMillis() + 60000,
                60000,
                pendingIntent
            );
        }
    }

    @Override
    public void onReceive(
        Context context,
        Intent intent
    ) {
        super.onReceive(context, intent);

        if (AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(
            intent.getAction()
        )) {
            AppWidgetManager manager =
                AppWidgetManager.getInstance(context);

            ComponentName component =
                new ComponentName(
                    context,
                    NexusClockWidget.class
                );

            int[] ids = manager.getAppWidgetIds(component);

            updateAll(context, manager, ids);

            if (ids.length > 0) {
                scheduleUpdates(context);
            }
        }
    }
}

package com.school.schedule;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class ScheduleWidget extends AppWidgetProvider {

    static final String ACTION_REFRESH = "com.school.schedule.REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            manager.updateAppWidget(id, build(context));
        }
        scheduleNextSwitch(context);
    }

    @Override
    public void onEnabled(Context context) {
        scheduleNextSwitch(context);
    }

    @Override
    public void onDisabled(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.cancel(refreshIntent(context));
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_REFRESH.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, ScheduleWidget.class));
            for (int id : ids) {
                manager.updateAppWidget(id, build(context));
            }
            scheduleNextSwitch(context);
        }
    }

    private static PendingIntent refreshIntent(Context c) {
        Intent i = new Intent(c, ScheduleWidget.class);
        i.setAction(ACTION_REFRESH);
        return PendingIntent.getBroadcast(c, 1, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /** Будильник на ближайшие 13:50 по Тбилиси: тогда виджет переключается на следующий день. */
    static void scheduleNextSwitch(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        long at = Schedule.nextSwitchMillis();
        PendingIntent pi = refreshIntent(c);
        try {
            if (am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            }
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }

    private static int viewId(Context c, String name) {
        return c.getResources().getIdentifier(name, "id", c.getPackageName());
    }

    static RemoteViews build(Context c) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget);
        int[] shown = Schedule.shownDay();
        int d = shown[0];

        rv.setTextViewText(R.id.day_title, Schedule.DAYS_FULL[d]);
        rv.setTextViewText(R.id.day_sub, Schedule.relativeLabel(shown[1]));

        for (int r = 0; r < 7; r++) {
            String[] lesson = Schedule.WEEK[d][r];
            rv.setTextViewText(viewId(c, "t" + r), Schedule.widgetName(lesson));
            rv.setTextViewText(viewId(c, "m" + r), Schedule.timeRange(r));
        }

        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                c, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        rv.setOnClickPendingIntent(R.id.root, pi);
        return rv;
    }
}

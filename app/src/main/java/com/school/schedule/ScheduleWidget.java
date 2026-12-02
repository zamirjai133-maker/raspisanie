package com.school.schedule;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class ScheduleWidget extends AppWidgetProvider {

    private static final int TEXT_TODAY = 0xFF111113;
    private static final int TEXT_NORMAL = 0xFFE4E4E7;
    private static final int TEXT_HEADER = 0xB3FFFFFF;

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            manager.updateAppWidget(id, build(context));
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, ScheduleWidget.class));
            for (int id : ids) {
                manager.updateAppWidget(id, build(context));
            }
        }
    }

    private static int viewId(Context c, String name) {
        return c.getResources().getIdentifier(name, "id", c.getPackageName());
    }

    static RemoteViews build(Context c) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget);
        int today = Schedule.todayIndex();

        for (int d = 0; d < 5; d++) {
            boolean isToday = (d == today);

            int h = viewId(c, "h" + d);
            rv.setTextViewText(h, Schedule.DAYS[d]);
            rv.setInt(h, "setBackgroundResource", isToday ? R.drawable.cell_today : R.drawable.hdr_normal);
            rv.setTextColor(h, isToday ? TEXT_TODAY : TEXT_HEADER);

            for (int r = 0; r < 7; r++) {
                String[] lesson = Schedule.WEEK[d][r];
                int cell = viewId(c, "c" + d + r);
                rv.setTextViewText(cell, Schedule.widgetLabel(lesson));
                rv.setInt(cell, "setBackgroundResource", isToday ? R.drawable.cell_today : R.drawable.cell_normal);
                rv.setTextColor(cell, isToday ? TEXT_TODAY : TEXT_NORMAL);
            }
        }

        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                c, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        rv.setOnClickPendingIntent(R.id.root, pi);
        return rv;
    }
}

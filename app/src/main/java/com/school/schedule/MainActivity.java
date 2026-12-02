package com.school.schedule;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private int dp(float v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int today = Schedule.todayIndex();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF141733);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(24), dp(16), dp(32));
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(text("Расписание", 32, 0xFFFFFFFF, true));

        TextView hint = text("Виджет: зажмите пустое место на рабочем столе → Виджеты → Расписание", 14, 0x99FFFFFF, false);
        hint.setPadding(0, dp(4), 0, dp(8));
        root.addView(hint);

        for (int d = 0; d < 5; d++) {
            boolean isToday = (d == today);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(14), dp(16), dp(14));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(20));
            bg.setColor(isToday ? 0x33FFFFFF : 0x1AFFFFFF);
            if (isToday) bg.setStroke(dp(2), Schedule.DAY_COLORS[d]);
            card.setBackground(bg);

            String title = Schedule.DAYS_FULL[d] + (isToday ? " · сегодня" : "");
            TextView dayTitle = text(title, 18, Schedule.DAY_COLORS[d], true);
            dayTitle.setPadding(0, 0, 0, dp(6));
            card.addView(dayTitle);

            for (int r = 0; r < 7; r++) {
                String[] lesson = Schedule.WEEK[d][r];

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, dp(3), 0, dp(3));

                TextView num = text(String.valueOf(r + 1), 14, 0x80FFFFFF, true);
                num.setGravity(Gravity.CENTER);
                row.addView(num, new LinearLayout.LayoutParams(dp(26), ViewGroup.LayoutParams.WRAP_CONTENT));

                TextView name = text(Schedule.appLabel(lesson), 16, Schedule.color(lesson[0]), true);
                row.addView(name);

                card.addView(row);
            }

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(12);
            root.addView(card, lp);
        }

        setContentView(scroll);
    }
}

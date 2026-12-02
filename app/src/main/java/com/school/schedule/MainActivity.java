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

        int[] shown = Schedule.shownDay();
        int today = shown[0];

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0B0C);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(24), dp(16), dp(32));
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(text("Расписание", 32, 0xFFF2F2F4, true));

        TextView hint = text("Виджет: зажмите пустое место на рабочем столе → Виджеты → Расписание", 14, 0x80FFFFFF, false);
        hint.setPadding(0, dp(4), 0, dp(8));
        root.addView(hint);

        for (int d = 0; d < 5; d++) {
            boolean isToday = (d == today);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(18), dp(14), dp(18), dp(14));
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    isToday ? new int[]{0xFFF6F6F7, 0xFFB4B4B9} : new int[]{0xFF2C2C30, 0xFF161618});
            bg.setCornerRadius(dp(24));
            bg.setStroke(dp(1), isToday ? 0x80FFFFFF : 0x2EFFFFFF);
            card.setBackground(bg);

            int titleColor = isToday ? 0xFF111113 : 0xFFF2F2F4;
            int numColor = isToday ? 0x80111113 : 0x73FFFFFF;
            int nameColor = isToday ? 0xFF111113 : 0xFFDADADD;

            String rel = Schedule.relativeLabel(shown[1]);
            String title = Schedule.DAYS_FULL[d] + (isToday && !rel.isEmpty() ? " · " + rel : "");
            TextView dayTitle = text(title, 18, titleColor, true);
            dayTitle.setPadding(0, 0, 0, dp(6));
            card.addView(dayTitle);

            for (int r = 0; r < 7; r++) {
                String[] lesson = Schedule.WEEK[d][r];

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, dp(3), 0, dp(3));

                TextView num = text(String.valueOf(r + 1), 14, numColor, true);
                num.setGravity(Gravity.CENTER);
                row.addView(num, new LinearLayout.LayoutParams(dp(26), ViewGroup.LayoutParams.WRAP_CONTENT));

                row.addView(text(Schedule.appLabel(lesson), 16, nameColor, false),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(text(Schedule.timeRange(r), 14, numColor, false));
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

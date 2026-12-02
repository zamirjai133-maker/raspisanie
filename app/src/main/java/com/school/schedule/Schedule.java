package com.school.schedule;

import java.util.Calendar;

/**
 * Расписание. ЧТОБЫ ИЗМЕНИТЬ УРОКИ — правьте только массив WEEK ниже.
 * Каждый урок: l("Полное название", "Коротко для виджета", "пометка", "пометка коротко").
 */
final class Schedule {
    private Schedule() {}

    static final String[] DAYS = {"Пн", "Вт", "Ср", "Чт", "Пт"};
    static final String[] DAYS_FULL = {"Понедельник", "Вторник", "Среда", "Четверг", "Пятница"};
    static final int[] DAY_COLORS = {0xFFFF8787, 0xFF74C0FC, 0xFFFFC078, 0xFFB197FC, 0xFF63E6BE};

    private static String[] l(String full, String shortName, String tag, String tagShort) {
        return new String[]{full, shortName, tag, tagShort};
    }

    // Предметы
    private static final String[] GEO   = l("Грузинский", "Груз.", "", "");
    private static final String[] ENG   = l("Английский", "Англ.", "", "");
    private static final String[] RUS   = l("Русский", "Рус.", "", "");
    private static final String[] MAT   = l("Математика", "Мат.", "", "");
    private static final String[] GEOG  = l("География", "Геогр.", "", "");
    private static final String[] HIS   = l("История", "Ист.", "", "");
    private static final String[] HIS_W = l("История", "Ист.", "всеобщая", "всеоб.");
    private static final String[] HIS_G = l("История", "Ист.", "Грузии", "Грузии");
    private static final String[] CIV   = l("Граждан.", "Гражд.", "", "");
    private static final String[] SPORT = l("Спорт", "Спорт", "", "");
    private static final String[] BIO   = l("Биология", "Биол.", "", "");
    private static final String[] CHEM  = l("Химия", "Хим.", "", "");
    private static final String[] PHYS  = l("Физика", "Физ.", "", "");
    private static final String[] PROJ  = l("Проект", "Проект", "", "");
    private static final String[] PROJ_ART = l("Проект", "Проект", "иск.", "иск.");

    // Неделя: 5 дней по 7 уроков
    static final String[][][] WEEK = {
        /* Пн */ {GEO, ENG, RUS, MAT, GEOG, HIS, CIV},
        /* Вт */ {SPORT, GEO, BIO, MAT, RUS, HIS_W, PROJ_ART},
        /* Ср */ {GEO, RUS, BIO, HIS_G, CHEM, MAT, PHYS},
        /* Чт */ {GEOG, RUS, GEO, SPORT, ENG, MAT, HIS_G},
        /* Пт */ {MAT, GEO, CIV, PROJ, RUS, PHYS, CHEM},
    };

    /** Цвет предмета (по полному названию). */
    static int color(String full) {
        switch (full) {
            case "Грузинский": return 0xFFFF6B6B;
            case "Английский": return 0xFF4DABF7;
            case "Русский":    return 0xFFFFA94D;
            case "Математика": return 0xFF9775FA;
            case "География":  return 0xFF51CF66;
            case "История":    return 0xFFF06595;
            case "Граждан.":   return 0xFF20C997;
            case "Спорт":      return 0xFFFFD43B;
            case "Биология":   return 0xFFA9E34B;
            case "Химия":      return 0xFF22D3EE;
            case "Физика":     return 0xFF748FFC;
            case "Проект":     return 0xFFE599F7;
            default:           return 0xFFCCCCCC;
        }
    }

    /** Подпись для ячейки виджета (в одну или две строки). */
    static String widgetLabel(String[] lesson) {
        return lesson[3].isEmpty() ? lesson[1] : lesson[1] + "\n" + lesson[3];
    }

    /** Подпись для экрана приложения. */
    static String appLabel(String[] lesson) {
        return lesson[2].isEmpty() ? lesson[0] : lesson[0] + " (" + lesson[2] + ")";
    }

    /** 0..4 для Пн..Пт, -1 в выходные. */
    static int todayIndex() {
        int dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        if (dow >= Calendar.MONDAY && dow <= Calendar.FRIDAY) {
            return dow - Calendar.MONDAY;
        }
        return -1;
    }

    // ---------- Время и переключение дня (всё по времени Грузии) ----------

    static final java.util.TimeZone TZ = java.util.TimeZone.getTimeZone("Asia/Tbilisi");
    /** После этого времени виджет показывает СЛЕДУЮЩИЙ учебный день. */
    static final int SWITCH_HOUR = 13;
    static final int SWITCH_MINUTE = 50;
    /** Начало уроков 8:30. */
    static final int SCHOOL_START = 8 * 60 + 30;
    /** Перемена между уроками, минут. Сейчас 0 — поменяйте, если перемены есть. */
    static final int BREAK_MIN = 0;

    private static int lessonLength(int r) {
        return r < 5 ? 40 : 45;   // уроки 1–5 по 40 минут, 6–7 по 45
    }

    private static String clock(int minutes) {
        int m = minutes % 60;
        return (minutes / 60) + ":" + (m < 10 ? "0" : "") + m;
    }

    /** Например "8:30–9:10" для урока r (0 = первый). */
    static String timeRange(int r) {
        int start = SCHOOL_START;
        for (int i = 0; i < r; i++) {
            start += lessonLength(i) + BREAK_MIN;
        }
        return clock(start) + "–" + clock(start + lessonLength(r));
    }

    /**
     * Какой день показывать. Возвращает {индекс 0..4 (Пн..Пт), на сколько дней вперёд от сегодня}.
     * До 13:50 — сегодняшний день, после 13:50 — следующий. Суббота и воскресенье дают понедельник.
     */
    static int[] shownDay() {
        return shownDay(Calendar.getInstance(TZ));
    }

    static int[] shownDay(Calendar now) {
        Calendar c = (Calendar) now.clone();
        int mins = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
        int add = (mins >= SWITCH_HOUR * 60 + SWITCH_MINUTE) ? 1 : 0;
        c.add(Calendar.DAY_OF_MONTH, add);
        int dow = c.get(Calendar.DAY_OF_WEEK);
        if (dow == Calendar.SATURDAY) {
            c.add(Calendar.DAY_OF_MONTH, 2);
            add += 2;
        } else if (dow == Calendar.SUNDAY) {
            c.add(Calendar.DAY_OF_MONTH, 1);
            add += 1;
        }
        return new int[]{c.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY, add};
    }

    static String relativeLabel(int addDays) {
        if (addDays == 0) return "сегодня";
        if (addDays == 1) return "завтра";
        return "";
    }

    /** Ближайший момент 13:50 по Тбилиси (в миллисекундах), строго в будущем. */
    static long nextSwitchMillis() {
        return nextSwitchMillis(Calendar.getInstance(TZ));
    }

    static long nextSwitchMillis(Calendar now) {
        Calendar t = Calendar.getInstance(TZ);
        t.setTimeInMillis(now.getTimeInMillis());
        t.set(Calendar.HOUR_OF_DAY, SWITCH_HOUR);
        t.set(Calendar.MINUTE, SWITCH_MINUTE);
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);
        if (!t.after(now)) {
            t.add(Calendar.DAY_OF_MONTH, 1);
        }
        return t.getTimeInMillis();
    }

    /** Название для виджета: "История · Грузии". */
    static String widgetName(String[] lesson) {
        return lesson[3].isEmpty() ? lesson[0] : lesson[0] + " · " + lesson[3];
    }
}

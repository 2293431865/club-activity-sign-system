package com.club.util;

import com.club.exception.BizException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 时间解析工具：兼容前端 ISO8601（如 2026-03-08T00:00:00.000Z）
 * 与数据库常用格式（yyyy-MM-dd HH:mm:ss）。
 */
public final class TimeUtil {

    private TimeUtil() {}

    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 解析日期时间字符串，无法解析时返回 null（不抛异常） */
    public static Date parse(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        String t = text.trim();
        if (t.contains("T")) {
            // ISO8601（带 Z 或毫秒）
            try {
                return Date.from(Instant.parse(t).atZone(ZoneId.systemDefault()).toInstant());
            } catch (Exception ignore) {
                // 继续走 LocalDateTime / 标准格式
            }
            try {
                LocalDateTime ldt = LocalDateTime.parse(t.substring(0, 19));
                return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
            } catch (Exception ignore) {
                return null;
            }
        }
        SimpleDateFormat sdf = new SimpleDateFormat(PATTERN);
        sdf.setLenient(false);
        try {
            String plain = t.replace("T", " ").replace("Z", "");
            return sdf.parse(plain.substring(0, Math.min(19, plain.length())));
        } catch (ParseException | IndexOutOfBoundsException e) {
            return null;
        }
    }

    /**
     * 将前端 ISO8601（带 T/Z、UTC）时间规范化为 MySQL DATETIME 可接受的
     * yyyy-MM-dd HH:mm:ss（按系统默认时区还原本地墙钟）；解析失败时保留原值。
     */
    public static String toDbDateTime(String text) {
        Date d = parse(text);
        if (d == null) return text;
        SimpleDateFormat f = new SimpleDateFormat(PATTERN);
        return f.format(d);
    }

    /** 校验活动时间逻辑：开始 <= 结束，截止 <= 开始；不合法抛业务异常 */
    public static void validateActivityTime(String start, String end, String deadline) {
        Date s = parse(start);
        Date e = parse(end);
        Date d = parse(deadline);
        if (s != null && e != null && e.before(s)) {
            throw new BizException("结束时间不能早于开始时间");
        }
        if (d != null && s != null && d.after(s)) {
            throw new BizException("报名截止时间不能晚于活动开始时间");
        }
    }
}

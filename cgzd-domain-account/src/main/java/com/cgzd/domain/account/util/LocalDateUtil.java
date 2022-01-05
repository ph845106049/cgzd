package com.cgzd.domain.account.util;

import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class LocalDateUtil {
    public static String yyyy_MM_dd_hh_mm_ss = "yyyy-MM-dd HH:mm:ss";
    public static DateTimeFormatter formatter = DateTimeFormatter.ofPattern(yyyy_MM_dd_hh_mm_ss);

    public static Date string2Date(String dateStr) {
        if(StringUtils.isEmpty(dateStr)){
            return null;
        }
        //获取系统默认时区
        ZoneId zoneId = ZoneId.systemDefault();

        //时区的日期和时间
        ZonedDateTime zonedDateTime = LocalDateTime.parse(dateStr, formatter).atZone(zoneId);
        //获取时刻
        return Date.from(zonedDateTime.toInstant());
    }

    public static LocalDate string2LocalDate(String dateStr){
        if(StringUtils.isEmpty(dateStr)){
            return null;
        }
        //获取系统默认时区
        ZoneId zoneId = ZoneId.systemDefault();

        //时区的日期和时间
        return LocalDate.parse(dateStr, formatter);
    }

    public static String localDateTime2String(LocalDateTime localDateTime){
        if(localDateTime==null){
            return "";
        }
        return localDateTime.format(formatter);
    }
}

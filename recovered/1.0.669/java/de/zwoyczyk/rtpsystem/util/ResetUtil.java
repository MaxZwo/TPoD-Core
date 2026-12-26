package de.zwoyczyk.rtpsystem.util;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public final class ResetUtil {
   private static final DateTimeFormatter FULL_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'");
   private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm 'Uhr'");

   private ResetUtil() {
   }

   public static LocalDateTime getNextReset(RtpSystemPlugin plugin) {
      LocalDateTime now = LocalDateTime.now();
      int hour = plugin.getConfig().getInt("farmworld.reset.hour", 23);
      int minute = plugin.getConfig().getInt("farmworld.reset.minute", 59);
      hour = Math.max(0, Math.min(23, hour));
      minute = Math.max(0, Math.min(59, minute));
      YearMonth currentMonth = YearMonth.from(now);
      LocalDate lastDayOfCurrentMonth = currentMonth.atEndOfMonth();
      LocalDateTime resetThisMonth = LocalDateTime.of(lastDayOfCurrentMonth, LocalTime.of(hour, minute));
      if (now.isBefore(resetThisMonth)) {
         return resetThisMonth;
      }

      YearMonth nextMonth = currentMonth.plusMonths(1L);
      LocalDate lastDayOfNextMonth = nextMonth.atEndOfMonth();
      return LocalDateTime.of(lastDayOfNextMonth, LocalTime.of(hour, minute));
   }

   public static String getMenuResetText(RtpSystemPlugin plugin) {
      LocalDateTime reset = getNextReset(plugin);
      return reset.toLocalDate().equals(LocalDate.now()) ? "Heute, " + reset.format(TIME_FORMAT) : reset.format(FULL_FORMAT);
   }
}

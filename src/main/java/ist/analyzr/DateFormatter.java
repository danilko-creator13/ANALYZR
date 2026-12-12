package ist.analyzr;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

public class DateFormatter {

    private static final DateTimeFormatter OUTPUT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String format(String inputDate) {
        try {
            LocalDateTime dateTime = LocalDateTime.ofInstant(
                    Instant.parse(inputDate),
                    ZoneId.systemDefault()
            );

            return dateTime.format(OUTPUT_FORMATTER);
        } catch (DateTimeParseException exception) {
            return inputDate;
        }
    }
}

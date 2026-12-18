package umonaz.omnibus.utils;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

public class HangulGenerator {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH시 mm분 ss초").withZone(KstTime.ZONE);

    public static String getHangulDate(final Timestamp timestamp) {
        return FORMAT.format(timestamp.toInstant());
    }
}

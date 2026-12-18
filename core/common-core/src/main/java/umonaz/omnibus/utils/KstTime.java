package umonaz.omnibus.utils;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class KstTime {

    public static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    private static final DateTimeFormatter ISO_OFFSET =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX").withZone(ZONE);

    private KstTime() {}

    public static String iso(final Timestamp timestamp) {
        return Objects.isNull(timestamp) ? null : ISO_OFFSET.format(timestamp.toInstant());
    }

    public static String iso(final LocalDateTime dateTime) {
        return Objects.isNull(dateTime) ? null : ISO_OFFSET.format(dateTime.atZone(ZONE));
    }
}

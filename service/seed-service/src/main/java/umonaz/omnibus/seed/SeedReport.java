package umonaz.omnibus.seed;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;
import umonaz.omnibus.seed.util.SeedProgress;

@Component
@RequiredArgsConstructor
public class SeedReport {

    private static final int WIDTH = 76;

    private static final int LABEL_WIDTH = 34;

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public void print(
            final int scannedImages,
            final int specImages,
            final int sweptObjects,
            final Map<String, Integer> inserted,
            final Duration elapsed) {

        StringBuilder report = new StringBuilder("\n");

        header(report);
        resources(report, scannedImages, specImages, sweptObjects);
        database(report, inserted);
        result(report, inserted, elapsed);

        System.out.println(report);
        System.out.flush();
    }

    private void header(final StringBuilder report) {
        String title = "OMNIBUS SEED REPORT";
        String stamp = LocalDateTime.now().format(TIMESTAMP);

        report.append("  ╭").append("─".repeat(WIDTH)).append("╮\n");
        report.append("  │  ")
                .append(SeedProgress.pad(title, WIDTH - 4 - stamp.length()))
                .append(stamp)
                .append("  │\n");
        report.append("  ╰").append("─".repeat(WIDTH)).append("╯\n\n");
    }

    private void resources(
            final StringBuilder report, final int scannedImages, final int specImages, final int sweptObjects) {

        report.append("  RESOURCES\n");
        line(report, "폴더에서 찾은 이미지", scannedImages, "개");
        line(report, "버킷에 올린 이미지", scannedImages, "개");
        line(report, "명세가 참조하는 이미지", specImages, "개");
        line(report, "버킷에서 지운 옛 오브젝트", sweptObjects, "개");
        report.append('\n');
    }

    private void line(final StringBuilder report, final String label, final int value, final String unit) {
        report.append("    ")
                .append(SeedProgress.pad(label, LABEL_WIDTH))
                .append(String.format("%8d %s%n", value, unit));
    }

    private void database(final StringBuilder report, final Map<String, Integer> inserted) {
        report.append("  DATABASE\n");
        report.append("    ").append(String.format("%-40s %10s %10s   %s%n", "TABLE", "NEW", "TOTAL", "STATUS"));
        report.append("    ").append("─".repeat(WIDTH - 2)).append('\n');

        Map<String, Integer> ordered = new TreeMap<>(inserted);
        Map<String, Long> totals = totals(ordered.keySet());

        ordered.forEach((table, count) -> report.append("    ")
                .append(String.format(
                        "%-40s %10d %10d   %s%n", table, count, totals.get(table), count > 0 ? "NEW" : "UNCHANGED")));

        report.append("    ").append("─".repeat(WIDTH - 2)).append('\n');
        report.append("    ")
                .append(String.format(
                        "%-40s %10d %10d%n",
                        "TOTAL",
                        inserted.values().stream().mapToInt(Integer::intValue).sum(),
                        totals.values().stream().mapToLong(Long::longValue).sum()));
        report.append('\n');
    }

    private void result(final StringBuilder report, final Map<String, Integer> inserted, final Duration elapsed) {
        int total = inserted.values().stream().mapToInt(Integer::intValue).sum();
        String verdict = total > 0 ? "SUCCESS · " + total + "건 반영" : "SUCCESS · 변경 없음 (이미 최신)";

        report.append("  RESULT   ")
                .append(green("●"))
                .append(' ')
                .append(SeedProgress.pad(verdict, LABEL_WIDTH + 20))
                .append(String.format("소요 %.3fs%n", elapsed.toMillis() / 1000.0));
    }

    private Map<String, Long> totals(final Iterable<String> tables) {
        Map<String, Long> totals = new LinkedHashMap<>();

        for (String table : tables) {
            Long count = jdbcTemplate.getJdbcTemplate().queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
            totals.put(table, Objects.isNull(count) ? 0L : count);
        }

        return totals;
    }

    private static String green(final String text) {
        return System.console() == null
                ? text
                : "\u001b[1;" + ProgressBarColorCode.GREEN.getCode() + "m" + text + "\u001b[0m";
    }
}

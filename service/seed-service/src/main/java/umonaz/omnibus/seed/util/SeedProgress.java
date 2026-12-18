package umonaz.omnibus.seed.util;

import java.io.PrintStream;
import java.time.Duration;
import java.util.Collection;
import java.util.Iterator;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;

public final class SeedProgress implements AutoCloseable {

    private static final int BAR_WIDTH = 24;

    private static final int LABEL_WIDTH = 24;

    private static final char[] PARTIAL_BLOCKS = {' ', '▏', '▎', '▍', '▌', '▋', '▊', '▉'};

    private static final char FULL_BLOCK = '█';

    private static final char TRACK = '░';

    private static final long REDRAW_INTERVAL_NANOS = 80_000_000L;

    private static final String RESET = "\u001b[0m";

    private static final String BOLD = "\u001b[1m";

    private static final String DIM = "\u001b[2m";

    private static final String SEPARATOR = "  │  ";

    private final PrintStream out = System.out;

    private final String taskName;

    private final String unit;

    private final long max;

    private final long startNanos = System.nanoTime();

    private final boolean animated = System.console() != null;

    private final String color;

    private long current;

    private String extraMessage = "";

    private long lastDrawNanos;

    private int lastLineLength;

    private SeedProgress(final String taskName, final ProgressBarColorCode color, final String unit, final long max) {
        this.taskName = taskName;
        this.unit = unit;
        this.color = animated ? "\u001b[1;" + color.getCode() + "m" : "";
        this.max = Math.max(max, 1L);
    }

    public static SeedProgress bar(
            final String taskName, final ProgressBarColorCode color, final String unit, final long total) {
        return new SeedProgress(taskName, color, unit, total);
    }

    public static <T> Iterable<T> track(
            final String taskName, final ProgressBarColorCode color, final String unit, final Collection<T> items) {

        return () -> {
            SeedProgress progress = new SeedProgress(taskName, color, unit, items.size());
            Iterator<T> source = items.iterator();

            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    if (source.hasNext()) {
                        return true;
                    }
                    progress.close();
                    return false;
                }

                @Override
                public T next() {
                    T item = source.next();
                    progress.step();
                    return item;
                }
            };
        };
    }

    public static void run(
            final String taskName,
            final ProgressBarColorCode color,
            final String unit,
            final long total,
            final Runnable work) {

        try (SeedProgress progress = bar(taskName, color, unit, total)) {
            work.run();
            progress.stepTo(total);
        }
    }

    public synchronized void step() {
        stepTo(current + 1);
    }

    public synchronized void stepTo(final long value) {
        current = Math.min(value, max);
        drawThrottled();
    }

    public synchronized void setExtraMessage(final String message) {
        extraMessage = message == null ? "" : message;
    }

    @Override
    public synchronized void close() {
        draw();
        out.println();
        out.flush();
    }

    private void drawThrottled() {
        if (!animated) {
            return;
        }

        long now = System.nanoTime();
        if (now - lastDrawNanos < REDRAW_INTERVAL_NANOS && current < max) {
            return;
        }

        lastDrawNanos = now;
        draw();
    }

    private void draw() {
        String line = render();

        if (animated) {
            out.print("\r" + line + " ".repeat(Math.max(0, lastLineLength - visibleLength(line))));
            out.flush();
            lastLineLength = visibleLength(line);
            return;
        }

        out.print(line);
    }

    private String render() {
        boolean done = current >= max;
        double ratio = (double) current / max;
        double elapsedSeconds = (System.nanoTime() - startNanos) / 1_000_000_000.0;
        double speed = elapsedSeconds > 0 ? current / elapsedSeconds : 0;

        StringBuilder line = new StringBuilder("  ")
                .append(done ? mark("✔", ProgressBarColorCode.GREEN) : mark("▶", ProgressBarColorCode.WHITE))
                .append(' ')
                .append(pad(taskName, LABEL_WIDTH))
                .append(color)
                .append(bar(ratio))
                .append(reset())
                .append(bold(String.format("%4d%%", Math.round(ratio * 100))))
                .append(dim(SEPARATOR))
                .append(String.format("%d/%d%s", current, max, unit))
                .append(dim(SEPARATOR))
                .append(String.format("%.1f/s", speed))
                .append(dim(SEPARATOR))
                .append(done ? String.format("%.1fs", elapsedSeconds) : "ETA " + eta(ratio, elapsedSeconds));

        if (!done && !extraMessage.isEmpty()) {
            line.append(dim(SEPARATOR)).append(dim(extraMessage));
        }

        return line.toString();
    }

    private static String bar(final double ratio) {
        double filled = ratio * BAR_WIDTH;
        int full = (int) filled;

        StringBuilder bar = new StringBuilder();
        bar.append(String.valueOf(FULL_BLOCK).repeat(Math.min(full, BAR_WIDTH)));

        if (full < BAR_WIDTH) {
            bar.append(PARTIAL_BLOCKS[(int) ((filled - full) * PARTIAL_BLOCKS.length)]);
            bar.append(String.valueOf(TRACK).repeat(BAR_WIDTH - full - 1));
        }

        return bar.toString();
    }

    public static String pad(final String text, final int width) {
        int occupied = text.codePoints().map(SeedProgress::columns).sum();

        return text + " ".repeat(Math.max(1, width - occupied));
    }

    private static int columns(final int codePoint) {
        return codePoint > 0x1100 ? 2 : 1;
    }

    private String eta(final double ratio, final double elapsedSeconds) {
        if (ratio <= 0) {
            return "?";
        }

        Duration remaining = Duration.ofSeconds((long) (elapsedSeconds / ratio - elapsedSeconds));

        return String.format("%d:%02d", remaining.toMinutes(), remaining.toSecondsPart());
    }

    private String mark(final String text, final ProgressBarColorCode code) {
        return animated ? "\u001b[1;" + code.getCode() + "m" + text + RESET : text;
    }

    private String bold(final String text) {
        return animated ? BOLD + text + RESET : text;
    }

    private String dim(final String text) {
        return animated ? DIM + text + RESET : text;
    }

    private String reset() {
        return animated ? RESET : "";
    }

    private static int visibleLength(final String line) {
        return line.replaceAll("\u001b\\[[0-9;]*m", "").length();
    }
}

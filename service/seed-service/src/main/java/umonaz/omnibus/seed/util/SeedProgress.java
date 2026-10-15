package umonaz.omnibus.seed.util;

import java.io.PrintStream;
import java.time.Duration;
import java.util.Collection;
import java.util.Iterator;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;

/**
 * 시드 각 단계의 진행률을 콘솔에 그린다.
 *
 * <p>단계 이름을 같은 너비로 맞춰서 여러 줄이 이어져도 막대가 세로로 정렬된다.
 *
 * <pre>
 *   ▶ 자원 업로드          ███████████████▌░░░░░░░░   62%  │  51/82개  │  14.3/s  │  ETA 0:02  │  handle_2_wood.png
 *   ✔ 자원 업로드          ████████████████████████  100%  │  82/82개  │  14.3/s  │  5.7s
 * </pre>
 *
 * <p>진행바 라이브러리를 쓰지 않는다. 필요한 게 한 줄 출력뿐인데 라이브러리 쪽 스타일 객체는 필드가 package-private 라 막대 모양을 재사용할 수도 없었다. 직접 그리면 포맷을
 * 원하는 대로 잡을 수 있고 의존성도 하나 준다.
 *
 * <p>터미널이 아니면(CI, 테스트) 덮어쓰기와 색을 모두 끄고 끝날 때 한 줄만 남긴다. 로그 파일이 같은 줄 수백 개와 제어 문자로 뒤덮이지 않게 하기 위함이다.
 */
public final class SeedProgress implements AutoCloseable {

    private static final int BAR_WIDTH = 24;

    /** 단계 이름을 이 너비로 맞춘다. 넘치면 그대로 두고 막대만 한 칸 밀린다. */
    private static final int LABEL_WIDTH = 24;

    /** 한 칸을 8등분해 부분 진행까지 표현한다. */
    private static final char[] PARTIAL_BLOCKS = {' ', '▏', '▎', '▍', '▌', '▋', '▊', '▉'};

    private static final char FULL_BLOCK = '█';

    /** 아직 안 간 구간. 공백으로 두면 막대 끝이 어디인지 안 보인다. */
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

    /** 완료 순서가 정해지지 않은 병렬 작업처럼 직접 step 을 불러야 할 때 쓴다. 반드시 try-with-resources 로 닫는다. */
    public static SeedProgress bar(
            final String taskName, final ProgressBarColorCode color, final String unit, final long total) {
        return new SeedProgress(taskName, color, unit, total);
    }

    /**
     * 컬렉션을 진행률 표시로 감싼다. 반환값을 향상된 for 문에 그대로 쓰면 된다.
     *
     * <p>루프 안에서 터진 예외는 삼키지 않고 그대로 올려보낸다. 시드가 반쯤 실패한 채로 성공한 척하는 것보다 즉시 죽는 편이 낫다.
     */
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

    /** 벌크 INSERT 처럼 한 번에 끝나는 작업을 한 줄로 표시한다. */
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
            // 앞 줄이 더 길었으면 잔상이 남는다. 남는 칸을 공백으로 덮는다.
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

    /**
     * 글자를 화면에서 차지하는 폭 기준으로 오른쪽 공백을 채운다.
     *
     * <p>한글은 콘솔에서 두 칸을 차지한다. String.format 의 {@code %-20s} 는 글자 수만 세기 때문에 한글이 섞이면 열이 어긋난다.
     */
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

    /** ANSI 제어 문자는 화면에서 폭을 차지하지 않는다. */
    private static int visibleLength(final String line) {
        return line.replaceAll("\u001b\\[[0-9;]*m", "").length();
    }
}

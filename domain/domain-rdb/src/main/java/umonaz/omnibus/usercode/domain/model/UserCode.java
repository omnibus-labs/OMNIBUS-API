package umonaz.omnibus.usercode.domain.model;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import umonaz.omnibus.usercode.exception.InvalidPrefixException;
import umonaz.omnibus.usercode.exception.InvalidUserCodeException;

/**
 * 회원가입 고유번호. {@code {PREFIX}-{SUFFIX}} 형태이며 앱 전역 검증식 {@code ^[A-Z]{2,10}-[0-9]{4}$} 과 호환된다.
 *
 * <p>prefix 는 영문 2~10자, suffix 는 1~9999 의 정수다. 서버는 suffix 를 정수로 다루고 API 경계에서만 4자리 zero-padding 문자열로
 * 주고받는다. 정수를 SSOT 로 두어야 "0042 와 42 가 같은 번호인가" 를 매번 따지지 않아도 된다.
 *
 * <p>prefix 는 항상 대문자로 정규화한다. 소문자를 허용하면 {@code apple-0001} 과 {@code APPLE-0001} 이 DB 유니크 제약상 서로 다른
 * 번호가 되어 사용자가 구분할 수 없는 중복이 생긴다.
 */
public record UserCode(String prefix, int suffix) {

    /** suffix 최솟값. 앱 mock 은 1000 부터 썼지만 서버는 1 부터 쓴다. */
    public static final int MIN_SUFFIX = 1;

    /** suffix 최댓값. 4자리 표기의 상한이자 prefix 당 최대 발급 수. */
    public static final int MAX_SUFFIX = 9999;

    /** prefix 하나가 담을 수 있는 고유번호 개수 (9999개). */
    public static final int CAPACITY_PER_PREFIX = MAX_SUFFIX - MIN_SUFFIX + 1;

    private static final Pattern PREFIX_PATTERN = Pattern.compile("^[A-Za-z]{2,10}$");

    private static final Pattern USER_CODE_PATTERN = Pattern.compile("^([A-Za-z]{2,10})-([0-9]{4})$");

    private static final Pattern SUFFIX_PATTERN = Pattern.compile("^[0-9]{4}$");

    public UserCode {
        prefix = normalizePrefix(prefix);
        if (suffix < MIN_SUFFIX || suffix > MAX_SUFFIX) {
            throw new InvalidUserCodeException();
        }
    }

    /**
     * prefix 형식을 검증하고 대문자로 정규화한다.
     *
     * @throws InvalidPrefixException 영문 2~10자가 아닌 경우
     */
    public static String normalizePrefix(final String rawPrefix) {
        if (Objects.isNull(rawPrefix) || !PREFIX_PATTERN.matcher(rawPrefix).matches()) {
            throw new InvalidPrefixException();
        }
        return rawPrefix.toUpperCase(Locale.ROOT);
    }

    /**
     * {@code APPLE-0042} 형태의 문자열을 파싱한다.
     *
     * @throws InvalidUserCodeException 형식이 어긋나거나 suffix 가 0000 인 경우
     */
    public static UserCode parse(final String rawUserCode) {
        if (Objects.isNull(rawUserCode)) {
            throw new InvalidUserCodeException();
        }
        final Matcher matcher = USER_CODE_PATTERN.matcher(rawUserCode);
        if (!matcher.matches()) {
            throw new InvalidUserCodeException();
        }
        return new UserCode(matcher.group(1), Integer.parseInt(matcher.group(2)));
    }

    /**
     * {@code "0042"} 형태의 4자리 문자열을 정수 suffix 로 바꾼다. excludeSuffixes 파싱용.
     *
     * @throws InvalidUserCodeException 4자리 숫자가 아니거나 범위를 벗어난 경우
     */
    public static int parseSuffix(final String paddedSuffix) {
        if (Objects.isNull(paddedSuffix)
                || !SUFFIX_PATTERN.matcher(paddedSuffix).matches()) {
            throw new InvalidUserCodeException();
        }
        final int parsed = Integer.parseInt(paddedSuffix);
        if (parsed < MIN_SUFFIX || parsed > MAX_SUFFIX) {
            throw new InvalidUserCodeException();
        }
        return parsed;
    }

    /** {@code 42 -> "0042"}. */
    public static String format(final int suffix) {
        return String.format("%04d", suffix);
    }

    /** 4자리로 zero-padding 한 suffix 표기. */
    public String paddedSuffix() {
        return format(suffix);
    }

    /** DB 와 API 에 그대로 쓰이는 최종 표기 ({@code APPLE-0042}). */
    public String value() {
        return prefix + "-" + paddedSuffix();
    }
}

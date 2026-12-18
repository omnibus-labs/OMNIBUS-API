package umonaz.omnibus.usercode.domain.model;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import umonaz.omnibus.usercode.exception.InvalidPrefixException;
import umonaz.omnibus.usercode.exception.InvalidUserCodeException;

public record UserCode(String prefix, int suffix) {

    public static final int MIN_SUFFIX = 1;

    public static final int MAX_SUFFIX = 9999;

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

    public static String normalizePrefix(final String rawPrefix) {
        if (Objects.isNull(rawPrefix) || !PREFIX_PATTERN.matcher(rawPrefix).matches()) {
            throw new InvalidPrefixException();
        }
        return rawPrefix.toUpperCase(Locale.ROOT);
    }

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

    public static String format(final int suffix) {
        return String.format("%04d", suffix);
    }

    public String paddedSuffix() {
        return format(suffix);
    }

    public String value() {
        return prefix + "-" + paddedSuffix();
    }
}

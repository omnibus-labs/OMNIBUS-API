package umonaz.omnibus.usercode.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import umonaz.omnibus.usercode.exception.InvalidPrefixException;
import umonaz.omnibus.usercode.exception.InvalidUserCodeException;

@DisplayName("UserCode")
class UserCodeTest {

    @Nested
    @DisplayName("normalizePrefix — prefix 정규화")
    class NormalizePrefix {

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"apple,APPLE", "APPLE,APPLE", "ApPlE,APPLE", "ab,AB", "abcdefghij,ABCDEFGHIJ"})
        @DisplayName("영문 2~10자를 대문자로 정규화한다")
        void normalizePrefix_upperCases(final String raw, final String expected) {
            assertThat(UserCode.normalizePrefix(raw)).isEqualTo(expected);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "A", "ABCDEFGHIJK", "APPLE1", "애플", "AP PLE", "AP-PLE"})
        @DisplayName("영문 2~10자가 아니면 INVALID_PREFIX")
        void normalizePrefix_rejectsInvalid(final String raw) {
            assertThatThrownBy(() -> UserCode.normalizePrefix(raw)).isInstanceOf(InvalidPrefixException.class);
        }
    }

    @Nested
    @DisplayName("value — 4자리 zero-padding 표기")
    class Value {

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"1,APPLE-0001", "42,APPLE-0042", "427,APPLE-0427", "1832,APPLE-1832", "9999,APPLE-9999"})
        @DisplayName("suffix 를 항상 4자리로 채운다")
        void value_padsSuffix(final int suffix, final String expected) {
            assertThat(new UserCode("APPLE", suffix).value()).isEqualTo(expected);
        }

        @Test
        @DisplayName("앱 전역 검증식과 호환된다")
        void value_matchesAppPattern() {
            assertThat(new UserCode("apple", 1).value()).matches("^[A-Z]{2,10}-[0-9]{4}$");
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, 10000})
        @DisplayName("suffix 가 1~9999 를 벗어나면 INVALID_USER_CODE")
        void value_rejectsOutOfRange(final int suffix) {
            assertThatThrownBy(() -> new UserCode("APPLE", suffix)).isInstanceOf(InvalidUserCodeException.class);
        }
    }

    @Nested
    @DisplayName("parse — 문자열 파싱")
    class Parse {

        @Test
        @DisplayName("prefix 와 suffix 를 분해하고 prefix 는 대문자로 정규화한다")
        void parse_splitsAndNormalizes() {
            UserCode parsed = UserCode.parse("apple-0042");

            assertThat(parsed.prefix()).isEqualTo("APPLE");
            assertThat(parsed.suffix()).isEqualTo(42);
            assertThat(parsed.value()).isEqualTo("APPLE-0042");
        }

        @Test
        @DisplayName("padding 표기가 달라도 같은 번호로 본다")
        void parse_treatsPaddingAsEqual() {
            assertThat(UserCode.parse("APPLE-0042")).isEqualTo(new UserCode("APPLE", 42));
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"APPLE", "APPLE-42", "APPLE-00042", "APPLE-0000", "A-0001", "APPLE_0001", "APPLE-ABCD"})
        @DisplayName("형식이 어긋나면 INVALID_USER_CODE")
        void parse_rejectsInvalid(final String raw) {
            assertThatThrownBy(() -> UserCode.parse(raw)).isInstanceOf(InvalidUserCodeException.class);
        }
    }

    @Nested
    @DisplayName("parseSuffix — 4자리 suffix 파싱")
    class ParseSuffix {

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"0001,1", "0427,427", "9999,9999"})
        @DisplayName("4자리 문자열을 정수로 바꾼다")
        void parseSuffix_parses(final String raw, final int expected) {
            assertThat(UserCode.parseSuffix(raw)).isEqualTo(expected);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"0000", "1", "42", "00042", "abcd", ""})
        @DisplayName("4자리 숫자가 아니거나 0000 이면 INVALID_USER_CODE")
        void parseSuffix_rejectsInvalid(final String raw) {
            assertThatThrownBy(() -> UserCode.parseSuffix(raw)).isInstanceOf(InvalidUserCodeException.class);
        }
    }

    @Test
    @DisplayName("prefix 하나는 9999개를 담는다")
    void capacity_is9999() {
        assertThat(UserCode.CAPACITY_PER_PREFIX).isEqualTo(9999);
    }
}

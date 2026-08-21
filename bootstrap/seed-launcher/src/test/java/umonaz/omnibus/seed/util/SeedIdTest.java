package umonaz.omnibus.seed.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SeedIdTest {

    @Test
    @DisplayName("같은 테이블과 이름이면 항상 같은 UUID 를 준다 — 재실행해도 기본키가 유지되는 근거")
    void of_sameInput_returnsSameUuid() {
        UUID first = SeedId.of(SeedId.DOOR_DECORATION, "퍼플_도어");
        UUID second = SeedId.of(SeedId.DOOR_DECORATION, "퍼플_도어");

        assertThat(first).isEqualTo(second);
    }

    @Test
    @DisplayName("이름이 다르면 다른 UUID 를 준다")
    void of_differentName_returnsDifferentUuid() {
        assertThat(SeedId.of(SeedId.DOOR_DECORATION, "퍼플_도어")).isNotEqualTo(SeedId.of(SeedId.DOOR_DECORATION, "그린_도어"));
    }

    @Test
    @DisplayName("이름이 같아도 테이블이 다르면 다른 UUID 를 준다")
    void of_differentTable_returnsDifferentUuid() {
        assertThat(SeedId.of(SeedId.INTERIOR, "RUG")).isNotEqualTo(SeedId.of(SeedId.INTERIOR_VARIANT, "RUG"));
    }

    @Test
    @DisplayName("UUID 를 16바이트로 변환한다")
    void generate_returns16Bytes() {
        byte[] bytes = UuidToBytesConverter.generate(UUID.randomUUID());

        assertThat(bytes).hasSize(16);
    }

    @Test
    @DisplayName("null UUID 는 null 로 변환한다 — 변형이 없는 소품의 외래키가 비어 있을 수 있다")
    void generate_null_returnsNull() {
        assertThat(UuidToBytesConverter.generate(null)).isNull();
    }
}

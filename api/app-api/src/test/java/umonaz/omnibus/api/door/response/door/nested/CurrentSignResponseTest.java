package umonaz.omnibus.api.door.response.door.nested;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.door.domain.model.CurrentSign;
import umonaz.omnibus.door.domain.model.vo.CurrentSignSetting;

class CurrentSignResponseTest {

    @Test
    @DisplayName("빈 리스트 입력 시 빈 리스트를 반환한다")
    void 빈_리스트_입력_시_빈_리스트_반환() {
        List<CurrentSignResponse> result = CurrentSignResponse.of(List.of());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("중복 없는 sign 목록은 모두 변환된다")
    void 중복_없는_sign_목록_모두_변환() {
        UUID signId1 = UUID.randomUUID();
        UUID signId2 = UUID.randomUUID();

        List<CurrentSignResponse> result = CurrentSignResponse.of(List.of(
                currentSign_생성(signId1, "sign1", "http://image1.png"),
                currentSign_생성(signId2, "sign2", "http://image2.png")));

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CurrentDecorationResponse::getId)
                .containsExactly(signId1.toString(), signId2.toString());
    }

    @Test
    @DisplayName("handle variants join fetch Cartesian product로 중복된 sign은 ID 기준으로 제거된다")
    void Cartesian_product로_중복된_sign_ID_기준_중복_제거() {
        UUID signId = UUID.randomUUID();
        Sign 동일_sign = sign_생성(signId, "sign", "http://image.png");

        // 같은 sign이 variants 수만큼 반복되는 Cartesian product 상황 재현
        List<CurrentSignResponse> result = CurrentSignResponse.of(List.of(
                currentSign_from(동일_sign),
                currentSign_from(동일_sign),
                currentSign_from(동일_sign)));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(signId.toString());
    }

    @Test
    @DisplayName("중복 sign 중 첫 번째 항목이 유지된다")
    void 중복_sign_중_첫_번째_항목_유지() {
        UUID signId = UUID.randomUUID();
        String 첫_번째_이미지_url = "http://first.png";
        String 두_번째_이미지_url = "http://second.png";

        Sign 첫_번째_sign = sign_생성(signId, "sign", 첫_번째_이미지_url);
        Sign 두_번째_sign = sign_생성(signId, "sign", 두_번째_이미지_url);

        List<CurrentSignResponse> result = CurrentSignResponse.of(List.of(
                currentSign_from(첫_번째_sign),
                currentSign_from(두_번째_sign)));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getImageUrl()).isEqualTo(첫_번째_이미지_url);
    }

    @Test
    @DisplayName("중복 sign이 혼재할 때 첫 삽입 순서가 유지된다")
    void 중복_sign_혼재_시_첫_삽입_순서_유지() {
        UUID signIdA = UUID.randomUUID();
        UUID signIdB = UUID.randomUUID();
        Sign signA = sign_생성(signIdA, "signA", "http://imageA.png");
        Sign signB = sign_생성(signIdB, "signB", "http://imageB.png");

        // A, B, A(중복) 순서 입력 → A, B 순서로 반환되어야 함
        List<CurrentSignResponse> result = CurrentSignResponse.of(List.of(
                currentSign_from(signA),
                currentSign_from(signB),
                currentSign_from(signA)));

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CurrentDecorationResponse::getId)
                .containsExactly(signIdA.toString(), signIdB.toString());
    }

    @Test
    @DisplayName("sign의 catalogId는 sign name으로 매핑된다")
    void sign_catalogId_name_매핑() {
        UUID signId = UUID.randomUUID();
        String signName = "행운의_네잎클로버";

        List<CurrentSignResponse> result = CurrentSignResponse.of(List.of(
                currentSign_생성(signId, signName, "http://image.png")));

        assertThat(result.get(0).getCatalogId()).isEqualTo(signName);
    }

    private Sign sign_생성(UUID signId, String signName, String imageUrl) {
        Asset image = mock(Asset.class);
        when(image.getFullURI()).thenReturn(imageUrl);

        Sign sign = mock(Sign.class);
        when(sign.getId()).thenReturn(signId);
        when(sign.getName()).thenReturn(signName);
        when(sign.getImage()).thenReturn(image);
        return sign;
    }

    private CurrentSign currentSign_from(Sign sign) {
        CurrentSignSetting setting = CurrentSignSetting.builder().build();
        CurrentSign cs = mock(CurrentSign.class);
        when(cs.getSign()).thenReturn(sign);
        when(cs.getCurrentSignSetting()).thenReturn(setting);
        return cs;
    }

    private CurrentSign currentSign_생성(UUID signId, String signName, String imageUrl) {
        return currentSign_from(sign_생성(signId, signName, imageUrl));
    }
}

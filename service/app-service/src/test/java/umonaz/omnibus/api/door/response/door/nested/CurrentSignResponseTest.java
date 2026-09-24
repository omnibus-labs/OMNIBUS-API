package umonaz.omnibus.api.door.response.door.nested;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.api.door.request.door.DoorRequest;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.door.domain.command.param.CurrentSignParam;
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
        assertThat(result)
                .extracting(CurrentDecorationResponse::getId)
                .containsExactly(signId1.toString(), signId2.toString());
    }

    @Test
    @DisplayName("handle variants join fetch Cartesian product로 중복된 sign은 ID 기준으로 제거된다")
    void Cartesian_product로_중복된_sign_ID_기준_중복_제거() {
        UUID signId = UUID.randomUUID();
        Sign 동일_sign = sign_생성(signId, "sign", "http://image.png");

        // 같은 sign이 variants 수만큼 반복되는 Cartesian product 상황 재현
        List<CurrentSignResponse> result = CurrentSignResponse.of(
                List.of(currentSign_from(동일_sign), currentSign_from(동일_sign), currentSign_from(동일_sign)));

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

        List<CurrentSignResponse> result =
                CurrentSignResponse.of(List.of(currentSign_from(첫_번째_sign), currentSign_from(두_번째_sign)));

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
        List<CurrentSignResponse> result = CurrentSignResponse.of(
                List.of(currentSign_from(signA), currentSign_from(signB), currentSign_from(signA)));

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(CurrentDecorationResponse::getId)
                .containsExactly(signIdA.toString(), signIdB.toString());
    }

    @Test
    @DisplayName("catalogId 는 카탈로그 표지판 UUID 다 — PATCH currentSign[].signId 에 그대로 넣을 수 있다")
    void catalogId는_카탈로그_UUID() {
        UUID signId = UUID.randomUUID();

        CurrentSignResponse result = CurrentSignResponse.of(
                        List.of(currentSign_생성(signId, "표지판 B", "http://image.png")))
                .get(0);

        assertThat(result.getCatalogId()).isEqualTo(signId.toString());
        assertThat(UUID.fromString(result.getCatalogId())).isEqualTo(signId);
        assertThat(result.getId()).isEqualTo(result.getCatalogId());
    }

    @Test
    @DisplayName("name 은 표지판 표시 이름이다")
    void name은_표시_이름() {
        CurrentSignResponse result = CurrentSignResponse.of(
                        List.of(currentSign_생성(UUID.randomUUID(), "표지판 B", "http://image.png")))
                .get(0);

        assertThat(result.getName()).isEqualTo("표지판 B");
    }

    @Nested
    @DisplayName("JSON 직렬화 — signs[] 원소")
    class Json {

        private final ObjectMapper objectMapper = new ObjectMapper();

        @Test
        @DisplayName("id·catalogId·name·imageUrl 뒤에 저장된 배치값이 같은 객체에 펼쳐진다")
        void 필드와_배치값() throws Exception {
            UUID signId = UUID.randomUUID();
            Map<String, Object> settings = new LinkedHashMap<>();
            settings.put("position", Map.of("dx", 0.4, "dy", 0.35));
            settings.put("width", 0.2);
            settings.put("aspectRatio", 1.0);

            JsonNode json = 직렬화(signId, "표지판 B", settings);

            assertThat(json.get("id").asText()).isEqualTo(signId.toString());
            assertThat(json.get("catalogId").asText()).isEqualTo(signId.toString());
            assertThat(json.get("name").asText()).isEqualTo("표지판 B");
            assertThat(json.get("imageUrl").asText()).isEqualTo("http://image.png");
            assertThat(json.get("position").get("dx").asDouble()).isEqualTo(0.4);
            assertThat(json.get("width").asDouble()).isEqualTo(0.2);
            assertThat(json.has("settings")).isFalse();
        }

        @Test
        @DisplayName("배치값에 옛 catalogId·name 키가 남아 있어도 응답에는 한 번만, 카탈로그 값으로 나간다")
        void 배치값의_같은_키는_덮지_못한다() throws Exception {
            UUID signId = UUID.randomUUID();
            Map<String, Object> settings = new LinkedHashMap<>();
            settings.put("catalogId", "표지판 B");
            settings.put("name", "옛 이름");
            settings.put("id", "not-a-uuid");
            settings.put("placedSignId", "placed-1");

            String raw = objectMapper.writeValueAsString(CurrentSignResponse.of(
                            List.of(currentSign_from(sign_생성(signId, "표지판 B", "http://image.png"), settings)))
                    .get(0));

            assertThat(raw.split("\"catalogId\"", -1)).hasSize(2);
            assertThat(raw.split("\"name\"", -1)).hasSize(2);
            JsonNode json = objectMapper.readTree(raw);
            assertThat(json.get("catalogId").asText()).isEqualTo(signId.toString());
            assertThat(json.get("id").asText()).isEqualTo(signId.toString());
            assertThat(json.get("name").asText()).isEqualTo("표지판 B");
            assertThat(json.get("placedSignId").asText()).isEqualTo("placed-1");
        }

        @Test
        @DisplayName("GET 응답을 그대로 PATCH 요청으로 바꿔 저장해도 표지판 종류·위치가 유지된다")
        void GET_PATCH_GET_왕복() throws Exception {
            UUID signId = UUID.randomUUID();
            Sign sign = sign_생성(signId, "표지판 B", "http://image.png");
            Map<String, Object> saved = new LinkedHashMap<>();
            saved.put("position", Map.of("dx", 0.4, "dy", 0.35));
            saved.put("width", 0.2);
            saved.put("aspectRatio", 1.0);

            // GET: 앱이 받은 표지판
            JsonNode got = objectMapper.valueToTree(CurrentSignResponse.of(List.of(currentSign_from(sign, saved)))
                    .get(0));

            // PATCH: 앱이 catalogId 를 signId 로, 배치값을 settings 로 보낸다
            ObjectNode settings = got.deepCopy();
            settings.remove(List.of("id", "catalogId", "name", "imageUrl"));
            ObjectNode signRequest = objectMapper.createObjectNode();
            signRequest.put("signId", got.get("catalogId").asText());
            signRequest.set("settings", settings);
            ObjectNode body = objectMapper.createObjectNode();
            body.set("currentSign", objectMapper.createArrayNode().add(signRequest));

            CurrentSignParam param = objectMapper
                    .readValue(body.toString(), DoorRequest.class)
                    .toCommand()
                    .currentSignParam()
                    .iterator()
                    .next();

            // 서버가 저장 경로에서 하는 일(DoorFacade#findCurrentSigns · CurrentSign.of)
            assertThat(UUID.fromString(param.signId())).isEqualTo(signId);
            CurrentSignSetting stored = param.toEntity().of(sign);

            // GET: 저장된 값으로 다시 조회
            JsonNode again = objectMapper.valueToTree(
                    CurrentSignResponse.of(List.of(currentSign_from(sign, stored.getSettings())))
                            .get(0));

            assertThat(again).isEqualTo(got);
        }

        private JsonNode 직렬화(final UUID signId, final String name, final Map<String, Object> settings) {
            return objectMapper.valueToTree(CurrentSignResponse.of(
                            List.of(currentSign_from(sign_생성(signId, name, "http://image.png"), settings)))
                    .get(0));
        }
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
        return currentSign_from(sign, new HashMap<>());
    }

    private CurrentSign currentSign_from(Sign sign, Map<String, Object> settings) {
        CurrentSignSetting setting =
                CurrentSignSetting.builder().settings(settings).build();
        CurrentSign cs = mock(CurrentSign.class);
        when(cs.getSign()).thenReturn(sign);
        when(cs.getCurrentSignSetting()).thenReturn(setting);
        return cs;
    }

    private CurrentSign currentSign_생성(UUID signId, String signName, String imageUrl) {
        return currentSign_from(sign_생성(signId, signName, imageUrl));
    }
}

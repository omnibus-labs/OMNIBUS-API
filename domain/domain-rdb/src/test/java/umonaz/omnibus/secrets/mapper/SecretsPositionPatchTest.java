package umonaz.omnibus.secrets.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.command.param.PositionParam;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;
import umonaz.omnibus.secrets.rdb.core.vo.Position;
import umonaz.omnibus.secrets.rdb.entity.Secrets;

@DisplayName("SecretsMapper.patchMap — 비밀 위치 수정")
class SecretsPositionPatchTest {

    private final SecretsMapper secretsMapper = new SecretsMapperImpl();

    @Test
    @DisplayName("위치를 보내면 저장된 좌표를 덮어쓴다")
    void positionIsApplied() {
        Secrets stored = storedSecret(0.1, 0.2);

        secretsMapper.patchMap(
                stored,
                SecretsCommand.builder()
                        .positionParam(PositionParam.builder().dx(0.42).dy(0.18).build())
                        .build());

        assertThat(stored.getPosition().getDx()).isEqualTo(0.42);
        assertThat(stored.getPosition().getDy()).isEqualTo(0.18);
    }

    @Test
    @DisplayName("위치만 보내면 본문과 타입은 건드리지 않는다")
    void positionOnlyKeepsOtherFields() {
        Secrets stored = storedSecret(0.1, 0.2);

        secretsMapper.patchMap(
                stored,
                SecretsCommand.builder()
                        .positionParam(PositionParam.builder().dx(0.42).dy(0.18).build())
                        .build());

        assertThat(stored.getText()).isEqualTo("여기 비밀이 하나 있어요");
        assertThat(stored.getType()).isEqualTo(SecretsType.TEXT);
    }

    @Test
    @DisplayName("위치를 보내지 않으면 저장된 좌표를 그대로 둔다")
    void nullPositionKeepsStoredValue() {
        Secrets stored = storedSecret(0.1, 0.2);

        secretsMapper.patchMap(stored, SecretsCommand.builder().text("본문만 수정").build());

        assertThat(stored.getText()).isEqualTo("본문만 수정");
        assertThat(stored.getPosition().getDx()).isEqualTo(0.1);
        assertThat(stored.getPosition().getDy()).isEqualTo(0.2);
    }

    private Secrets storedSecret(final double dx, final double dy) {
        return Secrets.builder()
                .text("여기 비밀이 하나 있어요")
                .type(SecretsType.TEXT)
                .position(Position.builder().dx(dx).dy(dy).build())
                .build();
    }
}

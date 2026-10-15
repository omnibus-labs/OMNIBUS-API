package umonaz.omnibus.relation.domain.projection;

import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.dsl.Expressions;
import java.util.Objects;
import lombok.Getter;
import umonaz.omnibus.decoration.domain.model.vo.QPosition;

/**
 * 인연 목록의 문 미리보기 좌표.
 *
 * <p>키는 {@code dx}/{@code dy} 다. 예전에는 {@code x}/{@code y} 로 내보냈는데, 같은 문을 그리는
 * Door·Universe API 는 {@code dx}/{@code dy} 를 쓴다. 화면마다 키가 다르면 클라이언트가 같은 값을
 * 두 가지 방식으로 읽어야 하고, 어느 쪽이 기준인지도 흐려진다. 표지판 좌표를 저장 layout 기준으로
 * 맞추면서 키도 함께 통일했다.
 */
@Getter
public final class PositionResponse {

    private final Double dx;

    private final Double dy;

    @QueryProjection
    public PositionResponse(final Double dx, final Double dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public static Expression<PositionResponse> of(QPosition qPosition) {
        if (Objects.isNull(qPosition)) {
            return Expressions.nullExpression(PositionResponse.class);
        }
        return new QPositionResponse(qPosition.dx, qPosition.dy);
    }
}

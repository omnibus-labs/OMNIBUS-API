package umonaz.omnibus.relation.domain.model.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.stream.Stream;
import lombok.Getter;
import umonaz.omnibus.relation.exception.RelationNotSupportedTypeException;

@Getter
public enum Status {
    PENDING("pending", "요청 대기중"),
    ACCEPTED("accepted", "요청 수락됨"),
    REJECTED("rejected", "요청 거절됨"),
    // 응답 없이 보관 기간이 지난 요청. REJECTED 와 동일하게 보낸/받은 요청 목록과 친구 목록에서 제외되고,
    // 요청으로는 지정할 수 없다(RelationPatchRequest.isStatusPatchable).
    // 다만 만료된 관계를 id 로 직접 patch 하면 RelationResponse 의 status 에 설명값("요청 만료됨")이 실릴 수 있다.
    EXPIRED("expired", "요청 만료됨");

    private final String status;
    private final String description;

    Status(final String status, final String description) {
        this.status = status;
        this.description = description;
    }

    public static Status of(final String reqStatus) {
        return Stream.of(values())
                .filter(status -> status.getStatus().equalsIgnoreCase(reqStatus))
                .findAny()
                .orElseThrow(RelationNotSupportedTypeException::new);
    }

    @JsonCreator
    public static Status execute(final String status) {
        return Status.of(status);
    }
}

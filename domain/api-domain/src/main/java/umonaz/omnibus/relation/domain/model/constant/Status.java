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
    // 응답 없이 보관 기간이 지난 요청. REJECTED 와 동일하게 목록에서 제외되며 외부 응답에는 노출되지 않는다.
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

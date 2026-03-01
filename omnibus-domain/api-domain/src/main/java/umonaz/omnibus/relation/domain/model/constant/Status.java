package umonaz.omnibus.relation.domain.model.constant;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;
// import com.omnibus.infrastructure.exception.BadRequestException;

import lombok.Getter;

@Getter
public enum Status {

    PENDING("pending", "요청 대기중"),
    ACCEPTED("accepted", "요청 수락됨"),
    REJECTED("rejected","요청 거절됨");

    private final String status;
    private final String description;

    Status(final String status, final String description){
        this.status = status;
        this.description = description;
    }

    public static Status of(final String reqStatus){
        return Stream.of(values())
                     .filter(status -> status.getStatus().equalsIgnoreCase(reqStatus))
                     .findAny()
                     .orElseThrow(() -> new UnsupportedOperationException("해당 값은 지원하지 않습니다!"));    
    }

    @JsonCreator
    public static Status execute(final String reqStatus){
        return Status.of(reqStatus);
    }
}

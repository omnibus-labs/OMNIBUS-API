package umonaz.omnibus.ad.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public enum AdErrorCode implements ErrorCode {
    NOT_FOUND_DOOR_AD("AD-001", "해당 전단지를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    DOOR_AD_ALREADY_DELETED("AD-002", "이미 삭제된 전단지입니다.", HttpStatus.CONFLICT),
    NO_SELECTABLE_AD_IMAGE("AD-003", "부착할 수 있는 전단지 이미지가 없습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_DELETE_SOURCE("AD-004", "지원하지 않는 삭제 경로입니다.", HttpStatus.BAD_REQUEST),

    /**
     * 쓸 수 있는 보상형 광고 시청 기록이 없다.
     *
     * <p>정상 흐름에서도 나온다. Google 콜백이 앱의 삭제 요청보다 늦게 도착하면 그 사이가 이 상태다.
     * 위조와 구분되지 않으므로 서버는 같게 답하고, 앱이 잠시 뒤 다시 시도한다.
     *
     * <p>광고를 아예 보지 않고 지우려 한 경우도 여기로 온다. {@code omnibus.ad.ssv.required} 가 켜져 있을 때만
     * 발생하며, 끄면(local·dev) 리워드 없이도 지워진다. 「안 봤다」와 「아직 안 왔다」를 나눠 알려 주지 않는
     * 것은, 나누면 남의 리워드가 있는지를 밖에서 떠볼 수 있기 때문이다.
     *
     * <p>{@code AD-005} 는 「{@code rewardTransactionId} 누락」이었다. 앱이 그 값을 알 수 없다는 사실이
     * 확인되어 서버가 사용자·전단지로 리워드를 찾도록 바뀌었고, 그 코드는 더 이상 발생하지 않는다. 번호는
     * 다시 쓰지 않는다 — 같은 번호가 시기에 따라 다른 뜻이면 지난 로그를 읽을 수 없다.
     */
    REWARD_TRANSACTION_NOT_FOUND("AD-006", "보상형 광고 시청 기록을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),

    /** 다른 사용자에게 지급된 리워드다. 남의 transaction_id 를 넣어 본 경우가 여기로 온다. */
    REWARD_TRANSACTION_NOT_OWNED("AD-007", "본인의 보상형 광고 시청 기록이 아닙니다.", HttpStatus.FORBIDDEN),

    /**
     * 다른 전단지를 위해 지급된 리워드다.
     *
     * <p>리워드는 「광고 1회」가 아니라 「이 전단지를 지울 권리 1회」다. 앱이 광고를 띄울 때 대상 전단지를
     * custom_data 에 적고 Google 이 그대로 돌려주므로, 대상이 다르면 이 리워드로는 지울 수 없다.
     */
    REWARD_TRANSACTION_AD_MISMATCH("AD-008", "다른 전단지를 위한 보상형 광고 시청 기록입니다.", HttpStatus.FORBIDDEN),

    /** 이미 쓴 리워드다. 리워드 하나로 전단지 하나만 지울 수 있다. */
    REWARD_TRANSACTION_ALREADY_USED("AD-009", "이미 사용된 보상형 광고 시청 기록입니다.", HttpStatus.CONFLICT),

    /**
     * Google 서명을 신뢰할 수 없다.
     *
     * <p>SSV 콜백의 서명 검증이 실패했거나, 서명이 검증되지 않은 기록으로 전단지를 지우려 한 경우다.
     * 「공개키를 받아 오지 못해 판정할 수 없었다」와는 다르다 — 그쪽은 5xx 로 올려 Google 이 다시 보내게 둔다.
     */
    SSV_SIGNATURE_INVALID("AD-010", "보상형 광고 검증 서명이 올바르지 않습니다.", HttpStatus.FORBIDDEN);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }
}

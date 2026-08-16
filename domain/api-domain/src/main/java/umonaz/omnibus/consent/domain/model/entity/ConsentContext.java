package umonaz.omnibus.consent.domain.model.entity;

/**
 * 동의가 이루어진 요청 환경. 분쟁 시 "누가 언제 어떤 환경에서 동의했는가" 를 입증하기 위한 증적이다.
 *
 * <p>개인정보처리방침 제2조가 접속 IP·기기정보 수집을 이미 명시하고 있다. 값을 얻을 수 없으면 null 로 두고 이력 자체는 남긴다.
 */
public record ConsentContext(String ipAddress, String userAgent) {

    private static final int MAX_USER_AGENT_LENGTH = 512;

    public ConsentContext {
        if (userAgent != null && userAgent.length() > MAX_USER_AGENT_LENGTH) {
            userAgent = userAgent.substring(0, MAX_USER_AGENT_LENGTH);
        }
    }

    public static ConsentContext empty() {
        return new ConsentContext(null, null);
    }
}

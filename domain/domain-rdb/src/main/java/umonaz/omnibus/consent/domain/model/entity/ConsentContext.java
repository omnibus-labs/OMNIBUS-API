package umonaz.omnibus.consent.domain.model.entity;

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

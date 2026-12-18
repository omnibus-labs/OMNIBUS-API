package umonaz.omnibus.consent.domain.model.constant;

public enum ConsentType {

    /** 이용약관 (필수) */
    TERMS(true),

    /** 개인정보 수집·이용 (필수) */
    PRIVACY(true),

    /** 마케팅 정보 활용 (선택) */
    MARKETING(false),

    /** 광고 수신 (선택) */
    AD(false);

    private final boolean required;

    ConsentType(final boolean required) {
        this.required = required;
    }

    public boolean isRequired() {
        return required;
    }
}

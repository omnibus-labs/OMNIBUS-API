package umonaz.omnibus.account.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 나이스 본인인증 API-> 검증된 데이터
 */
@Getter
@RequiredArgsConstructor
public final class CertificatedNiceUser {

    /**
     * 응답고유번호
     */
    @JsonProperty("requestno")
    private final String requestno;

    /**
     * 암호화 일시(YYYYMMDDHH24MISS)	
     */
    @JsonProperty("enctime")
    private final String encTime;

    /**
     * 사이트코드
     */
    @JsonProperty("sitecode")
    private final String siteCode;
    
    /**
     * 응답고유번호
     */
    @JsonProperty("responseno")
    private final String responseNo;

    /**
     * 인증수단
     */
    @JsonProperty("authtype")
    private final String authType;

    /**
     * 이름
     */
    private final String name;
    
    /**
     * UTF8로 URLEncoding된 이름 값
     */
    @JsonProperty("utf8_name")
    private final String utf8Name;

    /**
     * 생년월일 8자리
     */
    @JsonProperty("birthdate")
    private final String birthDate;

    /**
     * 성별
     */
    private final String gender;

    /**
     * 내외국인
     */
    @JsonProperty("nationalinfo")
    private final String nationalInfo;

    /**
     * 이통사 구분(휴대폰 인증 시)	
     */
    @JsonProperty("mobile_co")
    private final String mobileCo;

    /**
     * 휴대폰 번호(휴대폰 인증 시)	
     */
    @JsonProperty("mobile_no")
    private final String mobileNo;
    
    /**
     * 개인 식별 코드(CI)	
     */
    private final String ci;

    /**
     * 개인 식별 코드(CI)	
     */
    private final String di;

    /**
     * 사업자번호(법인인증서 인증시)
     */
    @JsonProperty("businessno")
    private final String businessNo;

}

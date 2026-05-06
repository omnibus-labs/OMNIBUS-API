package umonaz.omnibus.users.domain.model.constant;

import java.util.stream.Stream;

import lombok.Getter;
import umonaz.omnibus.users.exception.UserNotInvalidException;
import umonaz.omnibus.users.exception.UserNotSupportedTypeException;

@Getter
public enum VerificationAgency {

    NICE( Agency.NICE, "NICE 본인인증" ),
    KAKAO( Agency.KAKAO, "KAKAO 본인인증" ),
    NAVER( Agency.NAVER, "NAVER 본인인증" ),
    ETC( Agency.ETC, "기타 본인인증" );

    private final Agency agency;

    private final String description;

    VerificationAgency( final Agency agency, final String description ) {
        this.agency = agency;
        this.description = description;
    }

    public static VerificationAgency of(final String agency){
        return Stream.of(values())
                     .filter(verificationAgency -> verificationAgency.getAgency().toString().equalsIgnoreCase(agency) )
                     .findAny()
                     .orElseThrow(UserNotSupportedTypeException::new);
    }

}

package umonaz.omnibus.users.mapper;

import static umonaz.omnibus.users.mapper.RandomSecureContextHolder.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;
import umonaz.omnibus.auth.domain.PepperCommand;
import umonaz.omnibus.auth.domain.nice.NiceVerifiedUser;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.Role;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.PrimarySetting;
import umonaz.omnibus.users.domain.model.vo.Setting;

public interface UserMapper {

    public Users niceMap(final NiceVerifiedUser niceVerifiedUser, final PepperCommand pepperCommand);

    @Component
    class UserMapperImpl implements UserMapper {

        @Override
        public Users niceMap(final NiceVerifiedUser niceVerifiedUser, final PepperCommand pepperCommand) {

            final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            final LocalDate birthday = LocalDate.parse(niceVerifiedUser.birthDate(), dateFormatter);
            final Gender gender = Gender.of(niceVerifiedUser.gender());
            return Users.builder()
                    .name(niceVerifiedUser.name())
                    .birthdate(birthday)
                    .phoneNumber(niceVerifiedUser.mobileNo())
                    .gender(gender)
                    .verificationAgency(VerificationAgency.NICE)
                    .role(Role.USER)
                    .ciHash(pepperCommand.ciHash())
                    .diHash(pepperCommand.diHash())
                    .userCode(gender.getGenderType().toString().concat(generateRandomSecureContext()))
                    // 설정 embeddable 을 비워두면 Hibernate 가 전 컬럼에 명시적 NULL 을 INSERT 한다.
                    // (컬럼 DEFAULT 는 INSERT 목록에서 빠질 때만 적용된다)
                    // 조회 시 getSetting() 이 null 이 되어 설정 API 가 깨지므로 기본값으로 초기화한다.
                    .setting(Setting.createDefault())
                    .primarySetting(PrimarySetting.builder().build())
                    .build();
        }
    }
}

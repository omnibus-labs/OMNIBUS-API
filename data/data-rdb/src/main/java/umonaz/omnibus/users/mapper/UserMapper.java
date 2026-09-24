package umonaz.omnibus.users.mapper;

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
                    // userCode 는 여기서 채우지 않는다.
                    // 회원가입 고유번호는 사용자가 직접 이름을 정하고 확정하는 값이라
                    // POST /account/sign-up/user-code/confirm 이전에는 미확정(null)이어야 한다.
                    // 가입 시점에 임의 값을 넣으면 확정 API 가 항상 USER_CODE_ALREADY_ASSIGNED 로 막힌다.

                    // 설정 embeddable 을 비워두면 Hibernate 가 전 컬럼에 명시적 NULL 을 INSERT 한다.
                    // (컬럼 DEFAULT 는 INSERT 목록에서 빠질 때만 적용된다)
                    // 조회 시 getSetting() 이 null 이 되어 설정 API 가 깨지므로 기본값으로 초기화한다.
                    //
                    // 신규 가입자만 알림 10종을 켠 상태로 시작한다(createForEnrollment).
                    // 이 경로는 ciHash 매칭에 실패한 진짜 신규 사용자만 지나가므로,
                    // 기존 사용자의 설정은 이 변경의 영향을 받지 않는다.
                    .setting(Setting.createForEnrollment())
                    .primarySetting(PrimarySetting.builder().build())
                    .build();
        }
    }
}

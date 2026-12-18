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
                    .setting(Setting.createForEnrollment())
                    .primarySetting(PrimarySetting.builder().build())
                    .build();
        }
    }
}

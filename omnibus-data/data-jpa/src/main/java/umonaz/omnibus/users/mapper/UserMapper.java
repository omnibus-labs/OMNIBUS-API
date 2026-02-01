package umonaz.omnibus.users.mapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;
import umonaz.omnibus.auth.domain.NiceVerifiedUser;
import umonaz.omnibus.auth.domain.PepperCommand;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

import static umonaz.omnibus.users.mapper.RandomSecureContextHolder.*;

public interface UserMapper {

    public Users niceMap( final NiceVerifiedUser niceVerifiedUser, final PepperCommand pepperCommand );
    
    @Component
    class UserMapperImpl implements UserMapper {

        @Override
        public Users niceMap( final NiceVerifiedUser niceVerifiedUser, final PepperCommand pepperCommand  ) {

            final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            final LocalDate birthday = LocalDate.parse( niceVerifiedUser.birthDate() , dateFormatter);
            final Gender gender = Gender.of( niceVerifiedUser.gender() );
            return Users.builder()
                        .name( niceVerifiedUser.name() )
                        .birthdate( birthday )
                        .phoneNumber( niceVerifiedUser.mobileNo() )
                        .gender( gender )
                        .verificationAgency( VerificationAgency.NICE )
                        .ciHash( pepperCommand.ciHash() )
                        .diHash( pepperCommand.diHash() )
                        .userCode( gender.getGenderType().toString().concat(generateRandomSecureContext()) )
                        .build();
        }
        
    }
}

package user.utils;

import lombok.Getter;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.entity.Users;

import static user.utils.RandomProvider.*;

import java.time.LocalDate;
import java.util.UUID;
public class UsersProvider {

    @Getter
    static enum Number{
        UsedStorage(100000,"Users(usedStorage) 난수 설정"),
        TotalStroage(10000000,"Users(totalStroage) 난수 설정");

        private final Integer number;
        private final String description;
        
        Number(final Integer number, final String description){
            this.description = description;
            this.number = number;
        }
    }

    public static Users createDummyUser(){
        return Users.builder()
                    .name(createSecureKoreanName())
                    .birthdate(LocalDate.now())
                    .phoneNumber("010-0000-0000")
                    .gender(Gender.MALE)
                    .userCode(Gender.MALE.getGenderType().toString().concat(createRandomSecureString(5)))
                    .ciHash(null)
                    .usedStorage(createRandomSecureLong(Number.UsedStorage.getNumber()))
                    .totalStroage(createRandomSecureLong(Number.TotalStroage.getNumber()))
                    .build();

    }

}

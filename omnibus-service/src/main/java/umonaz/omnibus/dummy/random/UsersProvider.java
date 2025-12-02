package umonaz.omnibus.dummy.random;


import lombok.Getter;
import umonaz.omnibus.users.rdb.core.constant.Gender;
import umonaz.omnibus.users.rdb.entity.Users;

import static umonaz.omnibus.dummy.random.RandomProvider.*;

import java.time.LocalDate;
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

    @Deprecated(since = "11.30")
    public static Users createDummyUser(){
        return Users.builder()
                    .name(createSecureKoreanName())
                    .birthdate(LocalDate.now())
                    .phoneNumber("010-0000-0000")
                    .gender(Gender.MALE)
                    .userCode(Gender.MALE.getGenderType().toString().concat(createRandomSecureString(5)))
                    .usedStorage(createRandomSecureLong(Number.UsedStorage.getNumber()))
                    .totalStroage(createRandomSecureLong(Number.TotalStroage.getNumber()))
                    .build();

    }

}

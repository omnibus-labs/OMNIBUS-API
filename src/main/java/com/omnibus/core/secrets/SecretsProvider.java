package com.omnibus.core.secrets;


import static com.omnibus.core.RandomProvider.*;

import com.omnibus.domain.secrets.Secrets;
import com.omnibus.domain.secrets.constant.SecretsType;
import com.omnibus.domain.secrets.vo.Position;

import lombok.Getter;

public class SecretsProvider {

    @Getter
    static enum Number{

        TEXT(10,"secrets(text) 난수 설정"),
        DX(50,"secrets(dx) 난수 설정"),
        DY(50,"secrets(dy) 난수 설정");

        private final Integer number;
        private final String description;
        
        Number(final Integer number, final String description){
            this.description = description;
            this.number = number;
        }
    }

    public static Secrets createDummySecrets(){
        return Secrets.builder()
                            .text(createRandomSecureString(Number.TEXT.getNumber()))
                            .position(
                                Position.builder()
                                        .dx(createRandomSecureDouble(Number.DX.getNumber()))
                                        .dy(createRandomSecureDouble(Number.DX.getNumber()))
                                        .build()
                            )
                            .type(SecretsType.TEXT)
                            .build();       
    }
}


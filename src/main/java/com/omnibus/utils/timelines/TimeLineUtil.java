package com.omnibus.utils.timelines;

import com.omnibus.domain.timelines.TimeLine;
import static com.omnibus.utils.RandomUtil.*;

import lombok.Getter;

public class TimeLineUtil {

    @Getter
    static enum Number{

        DATE(10,"TimeLine(date) 난수 설정"),
        KEYWORD(10,"TimeLine(keyword) 난수 설정"),
        CONTENT(10,"TimeLine(content) 난수 설정"),
        ORDER(50,"TimeLine(ORDER) 난수 설정");

        private final Integer number;
        private final String description;
        
        Number(final Integer number, final String description){
            this.description = description;
            this.number = number;
        }
    }

    public static TimeLine createDummyInteriorItem(final Long order){
        return TimeLine.builder()
                            .date(createRandomSecureString(Number.DATE.getNumber()))
                            .keyword(createRandomSecureString(Number.KEYWORD.getNumber()))
                            .content(createRandomSecureString(Number.CONTENT.getNumber()))
                            .order(order)
                            .build();       
    }
}

package com.omnibus.core.timelines;

import static com.omnibus.core.RandomProvider.*;

import com.omnibus.domain.timeline.TimeLine;

import lombok.Getter;

public class TimeLineProvider {

    @Getter
    static enum Number{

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

    public static TimeLine createDummyTimeLine(final Long order){
        return TimeLine.builder()
                            .date("2024-12-30")
                            .keyword(createRandomSecureString(Number.KEYWORD.getNumber()))
                            .content(createRandomSecureString(Number.CONTENT.getNumber()))
                            .order(order)
                            .isFavorite(false)
                            .build();       
    }
}

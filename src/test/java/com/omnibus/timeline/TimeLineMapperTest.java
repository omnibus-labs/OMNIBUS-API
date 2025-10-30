package com.omnibus.timeline;


import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.omnibus.domain.timeline.TimeLine;
import com.omnibus.domain.timeline.mapper.TimeLineMapper;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineRequest;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@ActiveProfiles("test")
public class TimeLineMapperTest {

    @Autowired
    TimeLineMapper timeLineMapper;
    
    @PostConstruct
    public void TimeLineMapperInit(){
        log.info("TimeLineMapper TEST");
    }

    @Test
    @DisplayName("PATCH 요청을 위한 MAP")
    public void PATCH_요청을_위한_MAP(){
        //given
        Set<String> assets = new HashSet<String>(){
            {
                add("test1");
                add("test2");
            }
        };

        TimeLineRequest timeLineRequest = TimeLineRequest.builder()
                                                         .date(LocalDate.now())
                                                         .keyword("test keyword")
                                                         .content("test content")
                                                         .assets(assets)
                                                         .build();

        TimeLine timeLine = timeLineRequest.toEntity(10L);
        
        //when
        timeLine.setContent("test content 2");
        timeLineMapper.patchMap(timeLine, timeLineRequest);

        //then
        assertEquals(timeLineRequest.content(), timeLine.getContent());
    }

    @Test
    @DisplayName("PUT 요청을 위한 Map")
    public void PUT_요청을_위한_MAP(){
        //given

        Set<String> assets = new HashSet<String>(){
            {
                add("test1");
                add("test2");
            }
        };

        TimeLineRequest timeLineRequest = TimeLineRequest.builder()
                                                         .date(LocalDate.now())
                                                         .keyword("test keyword")
                                                         .content("test content")
                                                         .assets(assets)
                                                         .build();


        TimeLine timeLine = timeLineRequest.toEntity(10L);
        //when
        timeLineMapper.putMap(timeLine,timeLineRequest);

        //then
        assertEquals(timeLineRequest.getDate(), timeLine.getDate());
    }
}

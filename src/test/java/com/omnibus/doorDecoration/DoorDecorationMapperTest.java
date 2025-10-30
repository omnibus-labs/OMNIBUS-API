package com.omnibus.doorDecoration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.omnibus.config.ResultWatcher;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.domain.door_decoration.mapper.DoorDecorationMapper;
import com.omnibus.domain.door_decoration.vo.Position;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.nested.GradientRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.nested.PositionRequest;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@DisplayName("DoorDecorationMapperTest 테스트")
@ExtendWith(ResultWatcher.class)
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DoorDecorationMapperTest {

    @Autowired
    DoorDecorationMapper doorDecorationMapper;

    @BeforeAll
    public void TimeLineMapperInit(){
        log.info("DoorDecorationMapperTest Start!");
    }

    @Test
    @DisplayName("paintPatchMap가 제대로 동작하는지 검증한다")
    void paintPatchMap가_제대로_동작하는지_검증한다(){
        //given 
        final Integer PRICE = 12343214;
        Paint testPaint = Paint.builder()
                               .name("test name")
                               .gradient(GradientRequest.initialize().toEntity())
                               .isPaid(true)
                               .price(PRICE)
                               .build();
        
        DoorDecorationPatchRequest decorationPatchRequest = DoorDecorationPatchRequest.builder()
                                                                                      .name("change name")
                                                                                      .isPaid(false)
                                                                                      .build();
        //when
        doorDecorationMapper.paintPatchMap(testPaint, decorationPatchRequest);

        //then
        assertEquals(testPaint.getName(), "change name");
        assertEquals(testPaint.getIsPaid(), false);
    }

    @Test
    @DisplayName("handlePatchMap가 제대로 동작하는지 검증한다")
    void handlePatchMap가_제대로_동작하는지_검증한다(){
        //given 
        final Integer PRICE = 12343214;
        Handle testPaint = Handle.builder()
                                .name("test name")
                                .position(PositionRequest.initialize().toEntity())
                                .isPaid(true)
                                .price(PRICE)
                                .build();
        
        DoorDecorationPatchRequest decorationPatchRequest = DoorDecorationPatchRequest.builder()
                                                                                      .name("change name")
                                                                                      .isPaid(false)
                                                                                      .build();
        //when
        doorDecorationMapper.handlePatchMap(testPaint, decorationPatchRequest);

        //then
        assertEquals(testPaint.getName(), "change name");
        assertEquals(testPaint.getIsPaid(), false);
    }

    @Test
    @DisplayName("signPatchMap가 제대로 동작하는지 검증한다")
    void signPatchMap가_제대로_동작하는지_검증한다(){
        //given 
        final Integer PRICE = 12343214;
        Sign testPaint = Sign.builder()
                                .name("test name")
                                .aspectRatio(0.123)
                                .isPaid(true)
                                .price(PRICE)
                                .build();
        
        DoorDecorationPatchRequest decorationPatchRequest = DoorDecorationPatchRequest.builder()
                                                                                      .name("change name")
                                                                                      .isPaid(false)
                                                                                      .signAspectRatio(0.223)
                                                                                      .build();
        //when
        doorDecorationMapper.signPatchMap(testPaint, decorationPatchRequest);

        //then
        assertEquals(testPaint.getName(), "change name");
        assertEquals(testPaint.getIsPaid(), false);
        assertEquals(testPaint.getAspectRatio(), 0.223);
    }


}

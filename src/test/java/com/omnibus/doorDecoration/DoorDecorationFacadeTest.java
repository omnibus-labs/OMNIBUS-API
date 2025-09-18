package com.omnibus.doorDecoration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.omnibus.application.assets.AssetsService;
import com.omnibus.application.doorDecoration.DoorDecorationService;
import com.omnibus.application.doorDecoration.facade.DoorDecorationFacade;
import com.omnibus.config.ResultWatcher;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.doorDecoration.DoorDecoration;
import com.omnibus.domain.doorDecoration.Paint;
import com.omnibus.web.rest.door.constant.DoorDecorationType;
import com.omnibus.web.rest.door.dto.request.DoorDecorationRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@DisplayName("DoorDecorationFacadeTest 테스트")
@ExtendWith({ResultWatcher.class,MockitoExtension.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DoorDecorationFacadeTest {

    @InjectMocks
    DoorDecorationFacade decorationFacade;

    @Mock
    AssetsService assetsService;

    @Mock
    DoorDecorationService doorDecorationService;

    @BeforeAll
    public void TimeLineMapperInit(){
        log.info("DoorDecorationFacadeTest Start!");
    }

    @Test
    @DisplayName("createDoorDecoration 제대로 동작하는지 검증한다")
    void createDoorDecoration가_제대로_동작하는지_검증한다(){
        //given
        final Integer PRICE = 12343214;
        DoorDecorationRequest mockRequest = DoorDecorationRequest.builder()
                                .name("test name")
                                .previewAssetsId("test ID")
                                .handleColorName("test color name")
                                .type(DoorDecorationType.PAINT)
                                .position(new HashMap<>())
                                .isPaid(true)
                                .price(PRICE)
                                .build();

        //when
        when(doorDecorationService.createDoorDecoration(any(DoorDecoration.class))).thenReturn(mockRequest.toEntity());
        
        when(assetsService.findAssets(any(String.class))).thenReturn(
            Assets.builder()
                  .contentType("test type")
                  .encryptFileName("test name")
                  .build());
        
        //then
        Paint result = (Paint) decorationFacade.createDoorDecoration(mockRequest);

        assertNotNull(result.getImage());
    }
}

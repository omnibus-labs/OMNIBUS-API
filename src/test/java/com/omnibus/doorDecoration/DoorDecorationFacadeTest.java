package com.omnibus.doorDecoration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.omnibus.application.assets.AssetsService;
import com.omnibus.config.ResultWatcher;
import com.omnibus.presentation.rest.door_decoration.service.DoorDecorationService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@DisplayName("DoorDecorationFacadeTest 테스트")
@ExtendWith({ResultWatcher.class,MockitoExtension.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DoorDecorationFacadeTest {

    @InjectMocks
    DoorDecorationService decorationService;

    @Mock
    AssetsService assetsService;
    
    @BeforeAll
    public void doorDecorationFacadeTestInit(){
        log.info("DoorDecorationFacadeTest Start!");
    }
}

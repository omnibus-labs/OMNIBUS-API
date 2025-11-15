package com.omnibus.assets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mock.web.MockMultipartHttpServletRequest;

import com.omnibus.application.assets.AssetsService;
import com.omnibus.domain.assets.Assets;
import com.omnibus.infrastructure.persistence.assets.AssetsRepository;
import com.omnibus.presentation.rest.assets.dto.AssetsRequest;

import lombok.extern.slf4j.Slf4j;

@ExtendWith(MockitoExtension.class)
@Slf4j
public class AssetServiceTest {
    @InjectMocks
    private AssetsService assetsService;

    @Mock
    private AssetsRepository assetsRepository;

    @BeforeAll
    public static void postConstruct(){
        log.info("AssetService TEST ");
    }
    
    @Test
    @DisplayName("createAssets")
    public void createAssets_이미지_암호화_업로드(){
        //given
        MockMultipartHttpServletRequest mockRequest = new MockMultipartHttpServletRequest();

        MockMultipartFile mockMultipartFile = new MockMultipartFile(
            "file",
            "test.png",
            "img/png",
            "test".getBytes(StandardCharsets.UTF_8)
        );

        mockRequest.addFile(mockMultipartFile);
        mockRequest.setRequestURI("/upload");

        AssetsRequest assetsRequest = AssetsRequest.of(mockMultipartFile, mockRequest);

        //when
        when(assetsRepository.save(assetsRequest.toEntity())).thenReturn(assetsRequest.toEntity());
        Assets result = assetsService.createAssets(assetsRequest);

        //then
        assertEquals(result.getContentType(),assetsRequest.getContentType());
    }


}

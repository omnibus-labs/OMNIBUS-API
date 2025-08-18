package com.omnibus.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.domain.Advertisement;
import com.omnibus.domain.Door;
import com.omnibus.domain.me.User;
import com.omnibus.dto.door.DoorDetailResponse;
import com.omnibus.repository.AdvertisementRepository;
import com.omnibus.repository.DoorHandleRepository;
import com.omnibus.repository.DoorPatternRepository;
import com.omnibus.repository.DoorRepository;

@ExtendWith(MockitoExtension.class)
class DoorServiceAdvertisementTest {

    @Mock
    private DoorRepository doorRepository;

    @Mock
    private DoorPatternRepository doorPatternRepository;

    @Mock
    private DoorHandleRepository doorHandleRepository;

    @Mock
    private AdvertisementRepository advertisementRepository;

    @InjectMocks
    private DoorService doorService;

    private ObjectMapper objectMapper = new ObjectMapper();
    private User testUser;
    private Door testDoor;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .name("테스트 사용자")
                .publicIdentifier("TEST123")
                .profileImageUrl("https://example.com/profile.jpg")
                .build();

        // 광고 정보가 포함된 JSON 문자열
        String adsJson = "[{\"id\":\"ad1\",\"adImageId\":\"img1\",\"imageUrl\":\"https://example.com/ad1.jpg\",\"linkUrl\":\"https://example.com/link1\",\"positionX\":100,\"positionY\":200}]";

        testDoor = Door.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .color("#FF0000")
                .adsJson(adsJson)
                .build();

        // ObjectMapper를 실제 인스턴스로 주입 (리플렉션 사용)
        try {
            java.lang.reflect.Field field = DoorService.class.getDeclaredField("objectMapper");
            field.setAccessible(true);
            field.set(doorService, objectMapper);
        } catch (Exception e) {
            // 테스트 환경에서 예외 무시
        }
    }

    @Test
    @DisplayName("문 상세 정보 조회 시 광고 정보 포함")
    void getDoorDetailByUserId_WithAdvertisements() {
        // Given
        String userId = testUser.getId().toString();
        when(doorRepository.findByUserId(any(UUID.class))).thenReturn(testDoor);

        // When
        DoorDetailResponse result = doorService.getDoorDetailByUserId(userId);

        // Then
        assertNotNull(result);
        assertEquals(userId, result.getUserId());
        assertEquals("테스트 사용자", result.getUserName());
        assertEquals("TEST123", result.getUserCode());
        assertEquals("#FF0000", result.getColor());

        // 광고 정보 검증
        List<DoorDetailResponse.AdInfo> ads = result.getAds();
        assertNotNull(ads);
        assertEquals(1, ads.size());

        DoorDetailResponse.AdInfo ad = ads.get(0);
        assertEquals("ad1", ad.getId());
        assertEquals("img1", ad.getAdImageId());
        assertEquals("https://example.com/ad1.jpg", ad.getImageUrl());
        assertEquals("https://example.com/link1", ad.getLinkUrl());
        
        assertNotNull(ad.getPosition());
        assertEquals(100, ad.getPosition().getPositionX());
        assertEquals(200, ad.getPosition().getPositionY());

        verify(doorRepository).findByUserId(UUID.fromString(userId));
    }

    @Test
    @DisplayName("광고 JSON이 비어있는 경우 빈 배열 반환")
    void getDoorDetailByUserId_WithEmptyAdsJson() {
        // Given
        String userId = testUser.getId().toString();
        Door doorWithoutAds = Door.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .color("#FF0000")
                .adsJson("")
                .build();

        when(doorRepository.findByUserId(any(UUID.class))).thenReturn(doorWithoutAds);

        // When
        DoorDetailResponse result = doorService.getDoorDetailByUserId(userId);

        // Then
        assertNotNull(result);
        List<DoorDetailResponse.AdInfo> ads = result.getAds();
        assertNotNull(ads);
        assertTrue(ads.isEmpty());
    }

    @Test
    @DisplayName("광고 JSON이 null인 경우 빈 배열 반환")
    void getDoorDetailByUserId_WithNullAdsJson() {
        // Given
        String userId = testUser.getId().toString();
        Door doorWithNullAds = Door.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .color("#FF0000")
                .adsJson(null)
                .build();

        when(doorRepository.findByUserId(any(UUID.class))).thenReturn(doorWithNullAds);

        // When
        DoorDetailResponse result = doorService.getDoorDetailByUserId(userId);

        // Then
        assertNotNull(result);
        List<DoorDetailResponse.AdInfo> ads = result.getAds();
        assertNotNull(ads);
        assertTrue(ads.isEmpty());
    }

    @Test
    @DisplayName("잘못된 광고 JSON 형식인 경우 빈 배열 반환")
    void getDoorDetailByUserId_WithInvalidAdsJson() {
        // Given
        String userId = testUser.getId().toString();
        Door doorWithInvalidAds = Door.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .color("#FF0000")
                .adsJson("invalid json")
                .build();

        when(doorRepository.findByUserId(any(UUID.class))).thenReturn(doorWithInvalidAds);

        // When
        DoorDetailResponse result = doorService.getDoorDetailByUserId(userId);

        // Then
        assertNotNull(result);
        List<DoorDetailResponse.AdInfo> ads = result.getAds();
        assertNotNull(ads);
        assertTrue(ads.isEmpty());
    }

    @Test
    @DisplayName("여러 광고가 있는 경우 모두 조회")
    void getDoorDetailByUserId_WithMultipleAdvertisements() {
        // Given
        String userId = testUser.getId().toString();
        String multipleAdsJson = "[" +
                "{\"id\":\"ad1\",\"adImageId\":\"img1\",\"imageUrl\":\"https://example.com/ad1.jpg\",\"linkUrl\":\"https://example.com/link1\",\"positionX\":100,\"positionY\":200}," +
                "{\"id\":\"ad2\",\"adImageId\":\"img2\",\"imageUrl\":\"https://example.com/ad2.jpg\",\"linkUrl\":null,\"positionX\":300,\"positionY\":400}" +
                "]";

        Door doorWithMultipleAds = Door.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .color("#FF0000")
                .adsJson(multipleAdsJson)
                .build();

        when(doorRepository.findByUserId(any(UUID.class))).thenReturn(doorWithMultipleAds);

        // When
        DoorDetailResponse result = doorService.getDoorDetailByUserId(userId);

        // Then
        assertNotNull(result);
        List<DoorDetailResponse.AdInfo> ads = result.getAds();
        assertNotNull(ads);
        assertEquals(2, ads.size());

        // 첫 번째 광고
        DoorDetailResponse.AdInfo ad1 = ads.get(0);
        assertEquals("ad1", ad1.getId());
        assertEquals("img1", ad1.getAdImageId());
        assertEquals("https://example.com/ad1.jpg", ad1.getImageUrl());
        assertEquals("https://example.com/link1", ad1.getLinkUrl());
        assertEquals(100, ad1.getPosition().getPositionX());
        assertEquals(200, ad1.getPosition().getPositionY());

        // 두 번째 광고
        DoorDetailResponse.AdInfo ad2 = ads.get(1);
        assertEquals("ad2", ad2.getId());
        assertEquals("img2", ad2.getAdImageId());
        assertEquals("https://example.com/ad2.jpg", ad2.getImageUrl());
        assertNull(ad2.getLinkUrl());
        assertEquals(300, ad2.getPosition().getPositionX());
        assertEquals(400, ad2.getPosition().getPositionY());
    }
}
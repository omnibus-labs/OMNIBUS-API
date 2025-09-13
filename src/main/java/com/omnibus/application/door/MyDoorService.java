package com.omnibus.application.door;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.assets.AssetsService;
import com.omnibus.domain.assets.Assets;
import com.omnibus.web.rest.door.dto.MyDoorResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 내 문(My Door) 관련 비즈니스 로직을 처리하는 서비스
 * 내 문 정보 조회를 담당
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class MyDoorService {
    
    private final AssetsService assetsService;
    
    private final Map<String, String> urls = new HashMap<String,String>(){
        {
            put("door_purple.png", "http://3.37.125.9:8088/assets/d90bec8bcc7bb03d227ad28fc3e8163f875f2d170e583dd349ea631d7e7109c5");
            put("sign_0.png","http://3.37.125.9:8088/assets/37d55b70f7380a10265f388c9e75c86d0d927cb56e3fedf8e4ae4944abc1b458");
            put("ad_image.png","http://3.37.125.9:8088/assets/37d55b70f7380a10265f388c9e75c86d0d927cb56e3fedf8e4ae4944abc1b458");
        }
    };

    /**
     * 내 문 정보 조회
     * 현재 로그인한 사용자의 문에 대한 모든 정보를 반환
     * 
     * @param currentUserId 현재 로그인한 사용자 ID
     * @return 내 문 정보
     */
    public MyDoorResponse getMyDoor(String currentUserId) {
        // TODO: 실제 데이터베이스에서 조회하는 로직으로 교체 필요
        // 현재는 명세서 예시에 맞는 하드코딩된 데이터를 반환
        
        return MyDoorResponse.builder()
                .userId("door-owner-uuid")
                .userName("강모나")
                .userCode("F8X9K3")
                .profileImageUrl(urls.get("door_purple.png"))
                .isInyeon(false)
                .currentPaint(createCurrentPaint())
                .currentHandle(createCurrentHandle())
                .freeEraserCount(3)
                .signs(createSigns())
                .doodles(createDoodles())
                .postits(createPostits())
                .ads(createAds())
                .ownedItemIds(createOwnedItemIds())
                .build();
    }
    
    /**
     * 현재 페인트 정보 생성 (하드코딩)
     */
    private MyDoorResponse.CurrentPaint createCurrentPaint() {
        return MyDoorResponse.CurrentPaint.builder()
                .id("paint_purple")
                .doorImageUrl(urls.get("door_purple.png"))
                .handleColorName("purple")
                .build();
    }
    
    /**
     * 현재 손잡이 정보 생성 (하드코딩)
     */
    private MyDoorResponse.CurrentHandle createCurrentHandle() {
        return MyDoorResponse.CurrentHandle.builder()
                .id("handle_0")
                .imageUrl(urls.get("door_purple.png"))
                .position(MyDoorResponse.Position.builder().top(0.508).left(0.10).build())
                .size(MyDoorResponse.Size.builder().width(0.2187).build())
                .build();
    }
    
    /**
     * 사인 정보 목록 생성 (하드코딩)
     */
    private List<MyDoorResponse.SignInfo> createSigns() {
        List<MyDoorResponse.SignInfo> signs = new ArrayList<>();
        
        signs.add(MyDoorResponse.SignInfo.builder()
                .id("item-uuid-123")
                .assetPath("sign_0")
                .top(0.15)
                .left(0.36)
                .width(0.2685)
                .aspectRatio(2.31)
                .build());
        
        return signs;
    }
    
    /**
     * 낙서 정보 목록 생성 (하드코딩)
     */
    private List<MyDoorResponse.DoodleInfo> createDoodles() {
        List<MyDoorResponse.DoodleInfo> doodles = new ArrayList<>();
        
        List<MyDoorResponse.DoodleCoordinate> path = new ArrayList<>();
        path.add(MyDoorResponse.DoodleCoordinate.builder().dx(0.3).dy(0.3).build());
        path.add(MyDoorResponse.DoodleCoordinate.builder().dx(0.4).dy(0.35).build());
        
        doodles.add(MyDoorResponse.DoodleInfo.builder()
                .authorUserId("doodle-artist-uuid")
                .path(path)
                .color("#FF000000")
                .width(4.0)
                .build());
        
        return doodles;
    }
    
    /**
     * 포스트잇 정보 목록 생성 (하드코딩)
     */
    private List<MyDoorResponse.PostitInfo> createPostits() {
        List<MyDoorResponse.PostitInfo> postits = new ArrayList<>();
        
        postits.add(MyDoorResponse.PostitInfo.builder()
                .postItId("postit-uuid-456")
                .senderUserId("sender-uuid-789")
                .senderUsername("김이웃")
                .senderUserProfileImageUrl(urls.get("ad_image.png"))
                .content("문이 정말 예쁘네요!")
                .postItColorName("pink")
                .positionX(0.7)
                .positionY(0.2)
                .createdAt("2025-08-20T10:00:00.000Z")
                .build());
        
        return postits;
    }
    
    /**
     * 광고 정보 목록 생성 (하드코딩)
     */
    private List<MyDoorResponse.AdInfo> createAds() {
        List<MyDoorResponse.AdInfo> ads = new ArrayList<>();
        
        ads.add(MyDoorResponse.AdInfo.builder()
                .adId("ad-uuid-abc")
                .imageUrl(urls.get("ad_image.png"))
                .linkUrl("https://omnibus.com/event")
                .positionX(0.8)
                .positionY(0.8)
                .build());
        
        return ads;
    }
    
    /**
     * 소유 아이템 ID 목록 생성 (하드코딩)
     */
    private List<String> createOwnedItemIds() {
        List<String> ownedItemIds = new ArrayList<>();
        ownedItemIds.add("handle_premium_gold");
        ownedItemIds.add("sign_neon_hello");
        return ownedItemIds;
    }
    
    /**
     * Assets URL 생성
     * 파일명을 기반으로 assets 시스템을 통한 URL을 생성
     * 
     * @param fileName 파일명 (예: "door_purple.png")
     * @return assets URL (예: "/assets/encrypted_file_name")
     */
    private String generateAssetsUrl(String fileName) {
        try {
            Assets asset = assetsService.findAssetsByFileName(fileName);
            return asset.getFullUrl();
        } catch (Exception e) {
            // Assets에 없는 경우 기본 URL 반환 (개발 단계용)
            log.warn("Assets에서 파일을 찾을 수 없습니다: {}. 기본 URL을 사용합니다.", fileName);
            return "/assets/" + fileName.replace(".", "_");
        }
    }
}
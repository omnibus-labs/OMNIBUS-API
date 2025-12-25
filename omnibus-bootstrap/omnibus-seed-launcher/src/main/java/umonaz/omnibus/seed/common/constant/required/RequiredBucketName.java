package umonaz.omnibus.seed.common.constant.required;

import lombok.Getter;

/**
 * 운영에 반드시 필요한 버킷 이름 상수 모음
 */
@Getter
public enum RequiredBucketName {

    DOOR("door", "문 장식 리소스를 저장하는 버킷"),
    HANDLE("handle", "문 손잡이 장식 리소스를 저장하는 버킷"),
    SIGN("sign", "간판 장식 리소스를 저장하는 버킷"),

    ROOM_BACKGROUND("room-background", "방 배경화면 리소스를 저장하는 버킷"),
    ROOM_ITEMS("room-items", "방 아이템 리소스를 저장하는 버킷"),

    SERVICE("service", "서비스 운영에 필요한 리소스를 저장하는 버킷");

    private final String bucketName;

    private final String description;

    RequiredBucketName(String bucketName, String description) {
        this.bucketName = bucketName;
        this.description = description;
    }
}

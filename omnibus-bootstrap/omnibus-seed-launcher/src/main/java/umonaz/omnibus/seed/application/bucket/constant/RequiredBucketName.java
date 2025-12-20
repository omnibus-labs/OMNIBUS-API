package umonaz.omnibus.seed.application.bucket.constant;

import lombok.Getter;

/**
 * 운영에 반드시 필요한 버킷 이름 상수 모음
 */
@Getter
public enum RequiredBucketName {

    ROOM("room", "방 장식 리소스를 저장하는 버킷"),
    DOOR("door", "문 장식 리소스를 저장하는 버킷"),
    DOOR_DECORATION("door-decoration", "문 손잡이 장식 리소스를 저장하는 버킷");

    private final String bucketName;

    private final String description;

    RequiredBucketName(String bucketName, String description) {
        this.bucketName = bucketName;
        this.description = description;
    }
}

package umonaz.omnibus.constant.required;

import lombok.Getter;

/**
 * 운영에 반드시 필요한 버킷 이름 상수 모음
 */
@Getter
public enum RequiredBucketName {
    PAINT("omnibus-api-022038145160-ap-northeast-2-an", RequiredFolderName.PAINT, "문 장식 리소스를 저장하는 버킷"),
    HANDLE("omnibus-api-022038145160-ap-northeast-2-an", RequiredFolderName.HANDLE, "문 손잡이 장식 리소스를 저장하는 버킷"),
    SIGN("omnibus-api-022038145160-ap-northeast-2-an", RequiredFolderName.SIGN, "간판 장식 리소스를 저장하는 버킷"),
    FLYER("omnibus-api-022038145160-ap-northeast-2-an", RequiredFolderName.FLYER, "전단지(광고지) 리소스를 저장하는 버킷"),

    ROOM_WALL("omnibus-api-022038145160-ap-northeast-2-an", RequiredFolderName.ROOM_WALL, "방벽 리소스를 저장하는 버킷"),
    ROOM_FLOOR("omnibus-api-022038145160-ap-northeast-2-an", RequiredFolderName.ROOM_FLOOR, "방바닥 리소스를 저장하는 버킷"),
    ROOM_BACKGROUND(
            "omnibus-api-022038145160-ap-northeast-2-an", RequiredFolderName.ROOM_BACKGROUND, "방 배경화면 리소스를 저장하는 버킷"),
    ROOM_ITEMS("omnibus-api-022038145160-ap-northeast-2-an", RequiredFolderName.ROOM_ITEMS, "방 아이템 리소스를 저장하는 버킷"),

    SERVICE("omnibus-api-022038145160-ap-northeast-2-an", RequiredFolderName.SERVICE, "서비스 운영에 필요한 리소스를 저장하는 버킷");

    private final String bucketName;
    private final RequiredFolderName folderName;
    private final String description;

    RequiredBucketName(String bucketName, RequiredFolderName folderName, String description) {
        this.bucketName = bucketName;
        this.description = description;
        this.folderName = folderName;
    }
}

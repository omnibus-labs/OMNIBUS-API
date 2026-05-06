package umonaz.omnibus.constant.required;

import lombok.Getter;

/**
 * 운영에 반드시 필요한 버킷 이름 상수 모음
 */
@Getter
public enum RequiredBucketName {

    PAINT("paint", RequiredFolderName.PAINT, "문 장식 리소스를 저장하는 버킷"),
    HANDLE("handle", RequiredFolderName.HANDLE, "문 손잡이 장식 리소스를 저장하는 버킷"),
    SIGN("sign", RequiredFolderName.SIGN, "간판 장식 리소스를 저장하는 버킷"),

    ROOM_WALL("room-wall", RequiredFolderName.ROOM_WALL, "방벽 리소스를 저장하는 버킷"),
    ROOM_FLOOR("room-floor", RequiredFolderName.ROOM_FLOOR, "방바닥 리소스를 저장하는 버킷"),
    ROOM_BACKGROUND("room-background", RequiredFolderName.ROOM_BACKGROUND , "방 배경화면 리소스를 저장하는 버킷"),
    ROOM_ITEMS("room-items", RequiredFolderName.ROOM_ITEMS, "방 아이템 리소스를 저장하는 버킷"),

    SERVICE("service", RequiredFolderName.SERVICE,"서비스 운영에 필요한 리소스를 저장하는 버킷");

    private final String bucketName;
    private final RequiredFolderName folderName;
    private final String description;

    RequiredBucketName(String bucketName, RequiredFolderName folderName, String description) {
        this.bucketName = bucketName;
        this.description = description;
        this.folderName = folderName;
    }
}

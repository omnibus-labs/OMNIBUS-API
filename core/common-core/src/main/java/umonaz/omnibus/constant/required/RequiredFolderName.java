package umonaz.omnibus.constant.required;

import lombok.Getter;

@Getter
public enum RequiredFolderName {
    PAINT("paint", "문 장식 리소스를 저장하는 폴더"),
    HANDLE("handle", "문 손잡이 장식 리소스를 저장하는 폴더"),
    SIGN("sign", "방 장식 리소스를 저장하는 폴더"),
    FLYER("flyer", "문에 붙는 전단지(광고지) 리소스를 저장하는 폴더"),

    ROOM_WALL("wall", "방벽 리소스를 저장하는 폴더"),
    ROOM_FLOOR("floor", "방바닥 리소스를 저장하는 폴더"),
    ROOM_BACKGROUND("room-background", "방 배경화면 리소스를 저장하는 폴더"),
    ROOM_ITEMS("room-items", "방 아이템 리소스를 저장하는 폴더"),

    SERVICE("service", "서비스 운영에 필요한 리소스를 저장하는 폴더");

    private final String folderName;
    private final String description;

    RequiredFolderName(String folderName, String description) {
        this.folderName = folderName;
        this.description = description;
    }
}

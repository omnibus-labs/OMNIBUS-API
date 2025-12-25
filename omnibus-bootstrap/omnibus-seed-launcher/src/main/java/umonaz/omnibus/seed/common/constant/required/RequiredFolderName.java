package umonaz.omnibus.seed.common.constant.required;

import lombok.Getter;

@Getter
public enum RequiredFolderName {

    DOOR("door", "문 장식 리소스를 저장하는 폴더"),
    HANDLE("handle", "문 손잡이 장식 리소스를 저장하는 폴더"),
    SIGN("sign", "방 장식 리소스를 저장하는 폴더"),

    ROOM_BACKGROUND("room-background", "방 배경화면 리소스를 저장하는 폴더"),
    ROOM_ITEMS("room-items", "방 아이템 리소스를 저장하는 폴더");

    private final String folderName;
    private final String description;

    RequiredFolderName(String folderName, String description) {
        this.folderName = folderName;
        this.description = description;
    }


}

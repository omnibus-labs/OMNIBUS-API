package umonaz.omnibus.device.rdb.constant;

/** 토큰을 올린 기기의 운영체제. FCM 은 같은 토큰 형식을 쓰지만 알림 모양(채널·사운드)이 플랫폼마다 달라 함께 받아 둔다. */
public enum DevicePlatform {
    ANDROID,
    IOS
}

package umonaz.omnibus.ad.port.in;

public interface AttachDoorAdService {

    /**
     * 미접속 문에 밀린 전단지를 붙인다.
     *
     * @return 이번 실행에서 붙인 전단지 수
     */
    public int attachToIdleDoors();
}

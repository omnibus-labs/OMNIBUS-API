package umonaz.omnibus.usercode.port.out;

public interface UserCodeSaver {

    /**
     * 확정 대기 중인 고유번호 변경을 즉시 DB 에 반영한다.
     *
     * <p>더티체킹에 맡기면 트랜잭션 커밋 시점에 유니크 충돌이 터져 UseCase 가 잡을 수 없다. 동시 확정 경합을 {@code USER_CODE_TAKEN} 으로
     * 돌려주려면 이 시점에 flush 해야 한다.
     *
     * @throws umonaz.omnibus.usercode.exception.UserCodeTakenException 유니크 제약 충돌
     */
    public void flushAssignment();
}

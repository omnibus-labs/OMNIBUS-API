package umonaz.omnibus.account.domain.port;

/**
 * 본인인증 대칭키 컨텍스트를 회수한다.
 *
 * <p>컨텍스트는 본인인증 결과를 한 번 복호화하는 데 쓰는 일회용 재료다. 쓰고 나면 지워야 같은
 * {@code request_no} 로 결과를 다시 받아 갈 수 없다.
 */
public interface NiceSymmetricContextDeleter {

    public void deleteById(final String transactionId);
}

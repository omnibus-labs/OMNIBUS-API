package umonaz.omnibus.data.symmetricKey.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.account.domain.port.NiceSymmetricContextDeleter;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.data.symmetricKey.repository.NiceSymmetricKeyRepository;

@Deleter
@RequiredArgsConstructor
public class NiceSymmetricContextRedisDeleter implements NiceSymmetricContextDeleter {

    private final NiceSymmetricKeyRepository niceSymmetricKeyRepository;

    /**
     * 컨텍스트를 지운다. 이미 없으면 아무 일도 하지 않는다.
     *
     * <p>없는 키를 지우는 것을 실패로 보지 않는다. 여기까지 왔다는 것은 인증이 이미 끝났다는 뜻이고,
     * TTL 로 먼저 사라졌든 다른 요청이 먼저 지웠든 「더 이상 쓸 수 없다」는 결과는 같다.
     */
    @Override
    public void deleteById(final String transactionId) {
        niceSymmetricKeyRepository.deleteById(transactionId);
    }
}

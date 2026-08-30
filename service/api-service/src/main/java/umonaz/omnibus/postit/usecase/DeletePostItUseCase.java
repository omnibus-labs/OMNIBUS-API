package umonaz.omnibus.postit.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.postit.port.in.DeletePostItService;
import umonaz.omnibus.postit.port.out.PostItDeleter;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class DeletePostItUseCase implements DeletePostItService {

    private final PostItLoader postitLoader;
    private final PostItDeleter postitDeleter;

    /**
     * 문 주인 또는 작성자가 포스트잇을 완전히 삭제한다.
     *
     * <p>권한 검사를 따로 두지 않는다. 로더가 문 주인·작성자 조건을 조회에 함께 걸어
     * 제3자가 ID 를 찍어 보내도 조회 자체가 비어 미존재(postIt-001)로 끝난다.
     */
    @Override
    @Transactional
    public void delete(final UUID postItId, final UUID requesterUserId) {
        postitDeleter.execute(postitLoader.loadDeletableById(postItId, requesterUserId));
    }
}

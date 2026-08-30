package umonaz.omnibus.postit.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.port.out.PostItDeleter;
import umonaz.omnibus.postit.repository.PostItRepository;

@Deleter
@RequiredArgsConstructor
public class PostItJpaDeleter implements PostItDeleter {

    private final PostItRepository postitRepository;

    @Override
    public void execute(final PostIt postIt) {
        // 벌크 JPQL 삭제가 아니라 엔티티 삭제로 지운다. postit_hidden_range 는 @ElementCollection 이라
        // em.remove() 경로에서만 자식 행이 함께 지워지고, 벌크 삭제는 FK 제약에 걸린다.
        postitRepository.delete(postIt);
    }
}

package umonaz.omnibus.relation.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequesterReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationTargetUserResponse;
import umonaz.omnibus.relation.port.in.GetRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class GetRelationUseCase implements GetRelationService {

    private final RelationLoader relationLoader;

    @Override
    @Transactional(readOnly = true)
    public Page<RelationTargetUserResponse> executeBySent(Pageable pageable, UUID userId) {
        return relationLoader.loadByUserIdAndPeddingWithSent(pageable, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RelationRequesterReponse> executeByReceived(Pageable pageable, UUID userId) {
        return relationLoader.loadByUserIdAndPeddingWithReceived(pageable, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnreadReceived(UUID userId) {
        return relationLoader.countUnreadReceived(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RelationDetailReponse> executeByDetails(Pageable pageable, UUID userId) {
        return relationLoader.loadByUserIdWithDetails(pageable, userId);
    }
}

package umonaz.omnibus.relation.usecase;

import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.relation.port.in.DeleteRelationService;
import umonaz.omnibus.relation.repository.RelationRepository;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class DeleteRelationUseCase implements DeleteRelationService{
    
    private final RelationRepository relationRepository;

    @Override
    @Transactional
    public boolean delete(UUID relationId) {
        try{
            relationRepository.deleteById(relationId);
            return true;
        }
        catch(Exception e){
            throw new RuntimeException("친구 삭제에 실패하였습니다");
        }
    }

}

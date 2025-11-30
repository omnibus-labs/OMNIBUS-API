package com.omnibus.application.relation;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.omnibus.domain.relation.Relation;
import com.omnibus.domain.relation.mapper.RelationMapper;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.persistence.RelationRepository;
import com.omnibus.presentation.rest.relation.dto.nested.RelationRequestReponse;
import com.omnibus.presentation.rest.relation.dto.request.RelationRequest;
import com.omnibus.presentation.rest.relation.dto.response.RelationDetailReponse;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class RelationService {

    private final RelationRepository relationRepository;
    private final RelationMapper relationMapper;

    public Page<RelationRequestReponse> findRelations(final Pageable pageable,final String userId){
        return relationRepository.findAllByUserId(pageable, UUID.fromString(userId));
    }

    public Page<RelationDetailReponse> findRelationsByConCluded(final Pageable pageable, final String userId){
        return relationRepository.findAllConCluded(pageable, UUID.fromString(userId));
    }

    public Relation findRelation(final UUID relationId){
        return relationRepository.findById(relationId)
                                 .orElseThrow(() -> new BadRequestException("등록된 요청이 아닙니다."));
    }

    public void existsRelation(final UUID userId, final UUID relationUserId, Consumer<Optional<Relation>> relation){
        relation.accept(relationRepository.findByUserIdAndRelationUserId(userId,relationUserId));
    }

    public Relation createRelation(final RelationCommand relationRequest){
        return relationRepository.save(relationRequest.toEntity());
    }

    public Relation createRelation(final Relation relation){
        return relationRepository.save(relation);
    }


    public Relation patchRelation(final String relationId,final RelationCommand relationRequest){
        Relation relation = findRelation(UUID.fromString(relationId));
        relationMapper.patchMap(relation, relationRequest);
        return relation;
    }

    public void deleteRelation(final UUID relationId){
        relationRepository.deleteById(relationId);
    }

}

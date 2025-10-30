package com.omnibus.application.relation.facade;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.relation.RelationService;
import com.omnibus.application.users.UserService;
import com.omnibus.domain.relation.Relation;
import com.omnibus.domain.users.Users;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.presentation.rest.relation.dto.nested.RelationRequestReponse;
import com.omnibus.presentation.rest.relation.dto.request.RelationRequest;
import com.omnibus.presentation.rest.relation.dto.response.RelationDetailReponse;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Transactional
public class RelationFacade {

    private final RelationService relationService;
    private final UserService userService;

    public Relation createRelation(final String ownerId,final RelationRequest relationRequest){

        UUID uuidOwnerId = UUID.fromString(ownerId);
        UUID uuidauthorId = UUID.fromString(relationRequest.targetId());

        relationService.existsRelation(uuidOwnerId, uuidauthorId, (relation) -> {
            if(relation.isPresent()){
                throw new BadRequestException("이미 등록된 인원입니다");
            }
        });

        Relation relation = userService.findUsers(List.of(uuidOwnerId,uuidauthorId), (users) -> {

            Map<UUID, Users> map = users.stream().collect(
                Collectors.toMap(user -> user.getId(), user -> user)
            );

            Relation rel = relationRequest.toEntity();

            Users ownerUser = map.get(uuidOwnerId);
            Users targetUser = map.get(uuidauthorId);
            
            ownerUser.setRelationShip(targetUser, rel);
            return rel;
        });

        return relationService.createRelation(relation);
    }

    public Page<RelationRequestReponse> findRelations(final Pageable pageable,final String userId){
        return relationService.findRelations(pageable,userId);
    }

    public Page<RelationDetailReponse> findRelationsByConCluded(final Pageable pageable, final String userId){
        return relationService.findRelationsByConCluded(pageable, userId);
    }

    public Relation patchRelation(final String relationId,final RelationRequest relationRequest){
        return relationService.patchRelation(relationId, relationRequest);
    }

    public boolean deleteRelation(final String relationId){
        try{
            relationService.deleteRelation(UUID.fromString(relationId));
            return true;
        }
        catch(Exception exception){
            exception.printStackTrace();
            return false;
        }
    }
}

package com.omnibus.infra.repository.custom;

import org.springdoc.core.converters.models.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

import com.omnibus.web.rest.relation.dto.nested.RelationRequestReponse;
import com.omnibus.web.rest.relation.dto.response.RelationResponse;

@Repository
public interface UserRepositoryQueryDsl {

    Page<RelationRequestReponse> findAllByRelationRequests(Pageable pageable);

    Page<RelationResponse> findAllByRelation(Pageable pageable);
} 
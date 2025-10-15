package com.omnibus.infra.repository.custom;

import java.util.UUID;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import com.omnibus.web.rest.relation.dto.nested.RelationRequestReponse;
import com.omnibus.web.rest.relation.dto.response.RelationDetailReponse;

@Repository
public interface RelationRepositoryQueryDsl {

    Page<RelationRequestReponse> findAllByUserId(Pageable pageable,final UUID userId);

    Page<RelationDetailReponse> findAllConCluded(Pageable pageable,final UUID userId);
} 
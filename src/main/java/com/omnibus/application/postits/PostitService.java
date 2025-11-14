package com.omnibus.application.postits;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.postits.Postits;
import com.omnibus.domain.postits.mapper.PostitsMapper;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.persistence.PostitsRepository;
import com.omnibus.presentation.rest.postits.dto.request.PostitsRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PostitService {
    
    private final PostitsRepository postitsRepository;
    private final PostitsMapper postitsMapper;

    public Postits createPostit(PostitsRequest postitsRequest){
        return postitsRepository.save(postitsRequest.toEntity());    
    }

    public Postits findPostit(final UUID postitId){
        return postitsRepository.findById(postitId)
                                .orElseThrow(() -> new BadRequestException("해당 포스트잇은 없습니다."));
    }

    public Postits createPostit(Postits postits){
        return postitsRepository.save(postits);
    }

    public Postits patchPostit(final UUID postitId,PostitsRequest postitsRequest){
        Postits postit = findPostit(postitId);

        postitsMapper.patchMap(postit, postitsRequest);

        return postit;
    }
    
}

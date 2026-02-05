package umonaz.omnibus.postits;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postits.domain.command.PostitsCommand;
import umonaz.omnibus.postits.domain.model.entity.Postit;
import umonaz.omnibus.postits.mapper.PostitsMapper;
import umonaz.omnibus.postits.repository.PostitsRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class PostitService {
    
    private final PostitsRepository postitsRepository;
    private final PostitsMapper postitsMapper;

    public Postit createPostit(PostitsCommand postitsRequest){
        return postitsRepository.save(postitsRequest.toEntity());    
    }

    public Postit findPostit(final UUID postitId){
        return postitsRepository.findById(postitId)
                                .orElseThrow(() -> new UnsupportedOperationException("해당 포스트잇은 없습니다."));
    }

    public Postit createPostit(Postit postits){
        return postitsRepository.save(postits);
    }

    public Postit patchPostit(final UUID postitId,PostitsCommand postitsRequest){
        Postit postit = findPostit(postitId);

        postitsMapper.patchMap(postit, postitsRequest);

        return postit;
    }
    
}

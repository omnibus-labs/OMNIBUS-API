package umonaz.omnibus.interior.usecase;

import java.util.Collection;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.repository.InteriorRepository;

@Service
@RequiredArgsConstructor
public class CheckInteriorUseCase {

    private final InteriorRepository interiorRepository;

    @Transactional(readOnly = true)
    public boolean execute(final UUID interiorId){
        return interiorRepository.existsById(interiorId);
    }

    @Transactional(readOnly = true)
    public boolean execute(final Collection<UUID> interiorIds){
        if(interiorIds.isEmpty()){
            return false;
        }

        return interiorRepository.existsByIdIn(interiorIds);
    }
    
}

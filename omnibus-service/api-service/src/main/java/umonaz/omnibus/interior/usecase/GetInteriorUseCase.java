package umonaz.omnibus.interior.usecase;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.exception.InteriorInvalidTypeException;
import umonaz.omnibus.interior.exception.InteriorNotFoundException;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.repository.InteriorRepository;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class GetInteriorUseCase {

    private final InteriorRepository interiorRepository;

    @Transactional(readOnly = true)
    public Interior execute(final UUID id){
        return interiorRepository.findById(id)
                                 .orElseThrow(InteriorNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public <T extends Interior> T execute(final UUID id, Class<T> classInstance){
        Interior interior = execute(id);
        
        if(classInstance.isInstance(interior)){
            return classInstance.cast(interior);
        }

        throw new InteriorNotFoundException();
    }

    @Transactional(readOnly = true)
    public <T extends Interior> List<T> execute(final List<UUID> ids, Class<T> classInstance){
        
        List<Interior> interiors = interiorRepository.findByIdIn(ids);

        return interiors.stream()
                        .map(interior -> {
                            if(!classInstance.isInstance(interior)){
                                throw new InteriorInvalidTypeException();
                            }
                            return classInstance.cast(interior);})
                        .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Interior> execute(){
        return interiorRepository.findAll();
    }

}

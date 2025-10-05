package com.omnibus.application.items;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.core.PatchProvider;
import com.omnibus.core.items.InteriorItemProvider;
import com.omnibus.domain.items.InteriorItem;
import com.omnibus.infra.repository.InteriorItemRepository;
import com.omnibus.web.rest.items.dto.InteriorItemRequest;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class InteriorItemService {

    private final InteriorItemRepository interiorItemRepository;

    //READ operations
    public List<InteriorItem> findInteriorItems(){
        return interiorItemRepository.findAll();
    }

    public InteriorItem findInteriorItem(final String id){
        return interiorItemRepository.findById(UUID.fromString(id))
            .orElseThrow(() -> new UnsupportedOperationException("아직 구현중입니다!"));
    }

    @Transactional
    public InteriorItem createDummyInteriorItem(){
        return interiorItemRepository.save(InteriorItemProvider.createDummyInteriorItem());
    }

    @Transactional
    public InteriorItem updateInteriorItem(final InteriorItemRequest interiorItemRequest){
        return findInteriorItem(interiorItemRequest.id()).update(interiorItemRequest);
    }

    @Transactional
    public InteriorItem patchInteriorItem(final String id,final InteriorItemRequest interiorItemRequest){
        return PatchProvider.execute(findInteriorItem(id), interiorItemRequest);
    }

    @Transactional
    public void deleteInteriorItem(String id){
        try{
            interiorItemRepository.deleteById(UUID.fromString(id));  
        }
        catch(Exception exception){
            exception.getStackTrace();
        }
    }

    @Transactional
    public void deleteInteriorItems(){
        interiorItemRepository.deleteAll();
    }

}

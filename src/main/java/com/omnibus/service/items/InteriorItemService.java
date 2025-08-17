package com.omnibus.service.items;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.items.InteriorItem;
import com.omnibus.dto.items.InteriorItemRequest;
import com.omnibus.repository.InteriorItemRepository;
import com.omnibus.utils.PatchUtil;
import com.omnibus.utils.items.InteriorItemUtil;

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
        return interiorItemRepository.save(InteriorItemUtil.createDummyInteriorItem());
    }

    @Transactional
    public InteriorItem updateInteriorItem(final InteriorItemRequest interiorItemRequest){
        return findInteriorItem(interiorItemRequest.id()).update(interiorItemRequest);
    }

    @Transactional
    public InteriorItem patchInteriorItem(final String id,final InteriorItemRequest interiorItemRequest){
        return PatchUtil.execute(findInteriorItem(id), interiorItemRequest);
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

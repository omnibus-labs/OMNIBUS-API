package com.omnibus.infrastructure.impl.service.door_decoration.facade;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import com.omnibus.application.door_decoration.EditDoorDecorationSerivce;
import com.omnibus.application.door_decoration.GetDoorDecorationService;
import com.omnibus.application.door_decoration.RegisterDoorDecorationService;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationRequest;
import com.omnibus.presentation.rest.door_decoration.service.DoorDecorationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DoorDecorationFacade implements DoorDecorationService{

    //service - useCase
    private final GetDoorDecorationService getDoorDecorationService;

    private final EditDoorDecorationSerivce editDoorDecorationSerivce;

    private final RegisterDoorDecorationService registerDoorDecorationService;

    /**
     *  DoorDecoration 조회 관련 로직 처리
     */

    /**
     * 모든 DoorDecoration 조회
     * @return List
     */
    @Override
    public List<DoorDecoration> findDoorDecorations(){
        return getDoorDecorationService.execute();
    }

    /**
     * 여러 pk로 DoorDecoration 조회
     * @param ids
     * @return List
     */
    @Override
    public List<DoorDecoration> findDoorDecorations(final Collection<String> doorDecorationIds){
        return getDoorDecorationService.execute(doorDecorationIds.stream().map(UUID::fromString).toList());
    }

    /**
     * 여러 pk로 특정 타입의 DoorDecoration 포함 자식 조회
     * @param <T>
     * @param ids
     * @param classInstance
     * @return List
     */
    @Override
    public <T extends DoorDecoration> List<T> findDoorDecorations(final Collection<String> doorDecorationIds, Class<T> classInstance){
        return getDoorDecorationService.execute(doorDecorationIds.stream().map(UUID::fromString).toList(), classInstance);
    }

    /**
     * 단일 pk로 특정 DoorDecoration 조회
     * @param doorDecorationId
     * @return DoorDecoration
     */
    @Override
    public DoorDecoration findDoorDecoration(final String doorDecorationId){
        return getDoorDecorationService.execute(UUID.fromString(doorDecorationId));
    }

    /**
     * 단일 pk로 특정 타입의 DoorDecoration 포함 자식 조회
     * @param <T>
     * @param doorDecorationId
     * @param classInstance
     * @return T
     */
    @Override
    public <T extends DoorDecoration> T findDoorDecoration(final String doorDecorationId, Class<T> classInstance){
        return getDoorDecorationService.execute(UUID.fromString(doorDecorationId), classInstance);
    }

    /**
     *  DoorDecoration 생성 관련 로직 처리
     */

    /**
     * DoorDecoration 생성
     * @param doorDecorationRequest
     * @return DoorDecoration
     */
    @Override
    public DoorDecoration createDoorDecoration(DoorDecorationRequest doorDecorationRequest){
        return registerDoorDecorationService.execute(doorDecorationRequest);
    }

    /**
     *  DoorDecoration 수정 관련 로직 처리
     */
 
    /**
     * DoorDecoration 수정
     * @param findDoorDecoration
     * @param doorDecorationRequest
     * @return DoorDecoration
     */
    @Override
    public DoorDecoration patchDoorDecoration(final String doorDecorationId, DoorDecorationPatchRequest doorDecorationRequest){
       return editDoorDecorationSerivce.patch(UUID.fromString(doorDecorationId), doorDecorationRequest);
    }

    @Override
    public void deleteDoorDecoration(final String doorDecorationId){
        editDoorDecorationSerivce.delete(UUID.fromString(doorDecorationId));
    }
}

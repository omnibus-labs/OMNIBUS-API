package umonaz.omnibus.api.timeline.controller;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import umonaz.omnibus.api.timeline.request.TimeLineFavoriteRequest;
import umonaz.omnibus.api.timeline.request.TimeLineOrderRequest;
import umonaz.omnibus.api.timeline.request.TimeLineRequest;
import umonaz.omnibus.api.timeline.response.TimeLineResponse;
import umonaz.omnibus.api.timeline.swagger.TimeLineControllerSwagger;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.timeline.facade.TimeLineFacade;
import umonaz.omnibus.validator.ValidUUID;
import lombok.RequiredArgsConstructor;


@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/timeline")
public class TimeLineController implements TimeLineControllerSwagger{

    private final TimeLineFacade timeLineFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<TimeLineResponse>> requestFindAllTimeLines(){
        return ApiEntity.ok(
            timeLineFacade.findTimeLines()
                           .stream()
                           .map(TimeLineResponse::of)
                           .toList()
            );
    }

    @Override
    @RequestMapping(value = "/favorites",method = RequestMethod.GET)
    public ApiEntity<List<TimeLineResponse>> requestFindAllFavoriteTimeLines(){
        return ApiEntity.ok(
          timeLineFacade.findFavoriteTimeLine()
                        .stream()
                        .map(TimeLineResponse::of)
                        .toList() 
        );
    }


    @Override
    @RequestMapping(value = "/order-sort", method = RequestMethod.GET)
    public ApiEntity<List<TimeLineResponse>> requestFindAllOrderSorted(){
        return ApiEntity.ok(
            timeLineFacade.findTImeLinesOrderSorted()
                          .stream()
                          .map(TimeLineResponse::of)
                          .toList()
        );
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<TimeLineResponse> requestCreateTimeLine(@Validated(Create.class) @RequestBody TimeLineRequest timeLineRequest){
        return ApiEntity.ok(
            TimeLineResponse.of(timeLineFacade.createTimeLine(timeLineRequest.toCommand()))
        );
    }


    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.PUT)
    public ApiEntity<TimeLineResponse> requestUpdateTimeLine(@PathVariable(value = "id") @ValidUUID final String id, @Validated(Update.class) @RequestBody TimeLineRequest timeLineRequest){
        return ApiEntity.ok(
            TimeLineResponse.of(timeLineFacade.updateTimeLine(id,timeLineRequest.toCommand()))
        );
    }

    @Override
    @RequestMapping(value = "/order", method=RequestMethod.PUT)
    public ApiEntity<List<TimeLineResponse>> requestUpdateTimeLines(@Validated(Update.class) @RequestBody TimeLineOrderRequest timeLineOrderRequest) {
        return ApiEntity.ok(
            timeLineFacade.updateTimeLines(timeLineOrderRequest.toCommand())
                          .stream()
                          .map(TimeLineResponse::of)
                          .toList()
        );
    }

    @Override
    @RequestMapping(value = "/favorites/order", method=RequestMethod.PUT)
    public ApiEntity<List<TimeLineResponse>> requestUpdateFavoriteTimeLines(@Validated(Update.class) @RequestBody TimeLineFavoriteRequest timeLineFavoriteRequest) {
        return ApiEntity.ok(
            timeLineFacade.updateTimeLines(timeLineFavoriteRequest.toCommand())
                          .stream()
                          .map(TimeLineResponse::of)
                          .toList()
        );
    }
    
    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.PATCH)
    public ApiEntity<TimeLineResponse> requestPatchTimeLine(@PathVariable(value = "id") @ValidUUID final String id,@Validated(Patch.class) @RequestBody TimeLineRequest timeLineRequest){
        return ApiEntity.ok(
            TimeLineResponse.of(timeLineFacade.patchTimeLine(id,timeLineRequest.toCommand()))
        );
    }

    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteTimeLine(@PathVariable(value = "id") @ValidUUID final String id){
        timeLineFacade.deleteTimeLine(id);
        return ApiEntity.ok("삭제를 완료하였습니다.");
    }

    @Override
    @RequestMapping(value = "/reset", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteTimeLines(){
        timeLineFacade.deleteTimeLines();
        return ApiEntity.ok("전체 삭제를 완료하였습니다.");
    }

    
}

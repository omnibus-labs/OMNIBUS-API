package com.omnibus.application.timeline.facade;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.assets.AssetsService;
import com.omnibus.application.timeline.TimeLineService;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.timeline.TimeLine;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineFavoriteRequest;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineOrderRequest;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TimeLineFacade {

    private final TimeLineService timeLineService;
    private final AssetsService assetService;
    
    @Transactional
    public TimeLine createTimeLine(final TimeLineRequest timeLineRequest){
        TimeLine timeLine = timeLineService.createTimeLine(timeLineRequest);
        return setRelationShip(timeLine, timeLineRequest.assets());
    }

    private TimeLine setRelationShip(final TimeLine timeLine,final Set<String> assets){
        if(Objects.nonNull(assets) && !assets.isEmpty()){
            List<Assets> result = assetService.findAssets(assets);
            result.stream().forEach(asset -> asset.setRelationShip(timeLine));
        }

        return timeLineService.updateTimeLine(timeLine);
    }

    public List<TimeLine> findTimeLines(){
        return timeLineService.findTimeLines();
    }

    public List<TimeLine> findTImeLinesOrderSorted(){
        return timeLineService.findTimeLinesOrderSorted();
    }

    public TimeLine findTimeLine(final String id){
        return timeLineService.findTimeLine(id);
    }

    public List<TimeLine> findFavoriteTimeLine(){
        return timeLineService.findFavoriteTimeLine();
    }

    public boolean existTimeLines(final Collection<UUID> timeLineIds){
        return timeLineService.existTimeLines(timeLineIds);
    }

    public boolean existFavoriteTimeLines(final Collection<UUID> timeLineIds){
        return timeLineService.existFavoriteTimeLines(timeLineIds);
    }

    @Transactional
    public TimeLine createTimeLine(final TimeLine timeLine){
        return timeLineService.createTimeLine(timeLine);
    }

    @Transactional
    public TimeLine createDummyTimeLine(){
        return timeLineService.createDummyTimeLine();
    }

    @Transactional
    public List<TimeLine> updateTimeLines(final TimeLineOrderRequest timeLineOrderRequest){
        return timeLineService.updateTimeLines(timeLineOrderRequest);
    }

    @Transactional
    public List<TimeLine> updateTimeLines(final TimeLineFavoriteRequest timeLineFavoriteRequest){
        return timeLineService.updateTimeLines(timeLineFavoriteRequest.toTimeLineOrderRequest());
    }

    @Transactional
    public TimeLine updateTimeLine(final String id,final TimeLineRequest timeLineRequest){
        return timeLineService.updateTimeLine(id, timeLineRequest);
    }

    @Transactional
    public TimeLine patchTimeLine(final String id, final TimeLineRequest timeLineRequest){
        TimeLine timeLine = timeLineService.findTimeLine(id);

        if(Objects.nonNull(timeLineRequest.assets()) && !timeLineRequest.assets().isEmpty()){
            timeLineService.patchTimeLine(id, timeLineRequest);
            return setRelationShip(timeLine, timeLineRequest.assets());
        }
        else{
            return timeLineService.patchTimeLine(id, timeLineRequest);
        }
    }

    public void deleteTimeLines(){
        timeLineService.deleteTimeLines();
    }

    public void deleteTimeLine(final String id){  
        timeLineService.deleteTimeLine(id);
    }

}

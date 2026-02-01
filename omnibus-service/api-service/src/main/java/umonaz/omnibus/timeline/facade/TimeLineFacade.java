package umonaz.omnibus.timeline.facade;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.usecase.GetAssetUseCase;
import umonaz.omnibus.timeline.TimeLineService;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.timeline.rdb.command.TimeLineFavoriteCommand;
import umonaz.omnibus.timeline.rdb.command.TimeLineOrderCommand;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TimeLineFacade {

    private final TimeLineService timeLineService;
    
    @Transactional
    public TimeLine createTimeLine(final TimeLineCommand timeLineCommand){
        return timeLineService.createTimeLine(timeLineCommand);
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
    public List<TimeLine> updateTimeLines(final TimeLineOrderCommand timeLineOrderCommand){
        return timeLineService.updateTimeLines(timeLineOrderCommand);
    }

    @Transactional
    public List<TimeLine> updateTimeLines(final TimeLineFavoriteCommand timeLineFavoriteCommand){
        return timeLineService.updateTimeLines(timeLineFavoriteCommand.toTimeLineOrderCommand());
    }

    @Transactional
    public TimeLine updateTimeLine(final String id,final TimeLineCommand timeLineCommand){
        return timeLineService.updateTimeLine(id, timeLineCommand);
    }

    @Transactional
    public TimeLine patchTimeLine(final String id, final TimeLineCommand timeLineCommand){
        return timeLineService.patchTimeLine(id, timeLineCommand);
    }

    public void deleteTimeLines(){
        timeLineService.deleteTimeLines();
    }

    public void deleteTimeLine(final String id){  
        timeLineService.deleteTimeLine(id);
    }

}

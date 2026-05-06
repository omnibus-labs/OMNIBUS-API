package umonaz.omnibus.timeline;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.timeline.exception.TimeLineNotFoundException;
import umonaz.omnibus.timeline.mapper.TimeLineMapper;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.timeline.rdb.command.TimeLineOrderCommand;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import umonaz.omnibus.timeline.repository.TimeLineRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TimeLineService {

    private final TimeLineRepository timeLineRepository;
    private final TimeLineMapper timeLineMapper;

    public List<TimeLine> findTimeLines(){
        return timeLineRepository.findAll();      
    }
    
    public List<TimeLine> findTimeLinesOrderSorted(){
        return timeLineRepository.findAll(Sort.by(Order.asc("order")));
    }

    public TimeLine findTimeLine(final String id){
        return timeLineRepository.findById(UUID.fromString(id))
                                 .orElseThrow(TimeLineNotFoundException::new);
    }

    public List<TimeLine> findFavoriteTimeLine(){
        return timeLineRepository.findByIsFavoriteTrue();
    }

    public boolean existTimeLines(final Collection<UUID> timeLineIds ){
        return timeLineRepository.countByIdIn(timeLineIds).equals(timeLineIds.size());
    }

    public boolean existFavoriteTimeLines(final Collection<UUID> favoriteTimeLineIds){
        return timeLineRepository.countByIsFavoriteTrueAndIdIn(favoriteTimeLineIds).equals(favoriteTimeLineIds.size());
    }

    @Transactional
    public TimeLine createTimeLine(final TimeLineCommand timeLineRequest){
        return timeLineRepository.save( timeLineMapper.map(timeLineRequest) );
    }

    @Transactional
    public TimeLine createTimeLine(final TimeLine timeLine){
        return timeLineRepository.save(timeLine);
    }


    @Transactional
    public TimeLine updateTimeLine(final TimeLine timeLine){
        return timeLineRepository.save(timeLine);
    }

    @Transactional 
    public List<TimeLine> updateTimeLines(final TimeLineOrderCommand timeLineOrderRequest){
        Map<UUID, TimeLine> timeLines = timeLineRepository.findAllById(timeLineOrderRequest.getUUIDTimeLineIds())
                                                          .stream()
                                                          .collect(
                                                            Collectors.toMap(timeLine -> timeLine.getId(), Function.identity()));

        List<TimeLine> sortedTimeLines = timeLineOrderRequest.orderedTimeLineIds()
                                                             .stream()
                                                             .map(id -> timeLines.get(UUID.fromString(id)))
                                                             .toList();

        
        List<Long> orders = sortedTimeLines.stream().map(timeLine -> timeLine.getOrder()).collect(Collectors.toList());
        Collections.sort(orders);

        IntStream.range(0, orders.size())
                 .forEach((index) -> {
                    TimeLine timeLine = sortedTimeLines.get(index);
                    timeLineMapper.orderPutMap(timeLine, orders.get(index), timeLineOrderRequest.getDate());
        });
                
        return sortedTimeLines;
    }


    @Transactional
    public TimeLine updateTimeLine(final String id,final TimeLineCommand timeLineRequest){
        TimeLine timeLine = findTimeLine(id);
        timeLineMapper.putMap(timeLine, timeLineRequest);
        return timeLine;
    }

    @Transactional
    public TimeLine patchTimeLine(final String id, final TimeLineCommand timeLineRequest){
        TimeLine timeLine = findTimeLine(id);
        timeLineMapper.patchMap(timeLine, timeLineRequest);
        return timeLine;
    }
    
    @Transactional
    public void deleteTimeLine(final String id){
        timeLineRepository.deleteById(UUID.fromString(id));
    }

    @Transactional
    public void deleteTimeLines(){
        timeLineRepository.deleteAll();
    }
}

package com.omnibus.application.timeline;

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

import com.omnibus.core.timelines.TimeLineProvider;
import com.omnibus.domain.timeline.TimeLine;
import com.omnibus.domain.timeline.mapper.TimeLineMapper;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.persistence.TimeLineRepository;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineOrderRequest;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineRequest;

import lombok.RequiredArgsConstructor;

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
                                 .orElseThrow(() -> new BadRequestException("등록된 인생 연혁이 아닙니다"));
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
    public TimeLine createTimeLine(final TimeLineRequest timeLineRequest){
        return timeLineRepository.save(timeLineRequest.toEntity(timeLineRepository.count()));
    }

    @Transactional
    public TimeLine createTimeLine(final TimeLine timeLine){
        return timeLineRepository.save(timeLine);
    }

    @Transactional
    public TimeLine createDummyTimeLine(){
        return timeLineRepository.save(TimeLineProvider.createDummyTimeLine(timeLineRepository.count()));
    }

    @Transactional
    public TimeLine updateTimeLine(final TimeLine timeLine){
        return timeLineRepository.save(timeLine);
    }

    @Transactional 
    public List<TimeLine> updateTimeLines(final TimeLineOrderRequest timeLineOrderRequest){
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
    public TimeLine updateTimeLine(final String id,final TimeLineRequest timeLineRequest){
        TimeLine timeLine = findTimeLine(id);
        timeLineMapper.putMap(timeLine, timeLineRequest);
        return timeLine;
    }

    @Transactional
    public TimeLine patchTimeLine(final String id, final TimeLineRequest timeLineRequest){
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

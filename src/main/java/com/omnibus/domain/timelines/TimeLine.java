package com.omnibus.domain.timelines;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.BatchSize;

import com.omnibus.domain.Assets;
import com.omnibus.domain.BasicTime;
import com.omnibus.dto.timeline.TimeLineRequest;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "timeline", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
@ToString(exclude = {"assets"})
public class TimeLine extends BasicTime{
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "timeline_id")
    private UUID id;

    private String date;

    private String keyword;

    private String content;

    @Column(name = "sort_order")
    private Long order;

    @OneToMany(mappedBy = "timeLine", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @BatchSize(size = 10)
    @Builder.Default
    private List<Assets> assets = new ArrayList<Assets>();

    public TimeLine update(TimeLineRequest timeLineRequest){
        this.date = timeLineRequest.getDate();
        this.keyword = timeLineRequest.keyword();
        this.content = timeLineRequest.content();
        return this;
    }

    public TimeLine patch(TimeLineRequest timeLineRequest){
        if(Objects.nonNull(timeLineRequest.date())){
            this.date = timeLineRequest.getDate();
        }
        if(Objects.nonNull(timeLineRequest.keyword())){
            this.keyword = timeLineRequest.keyword();
        }
        if(Objects.nonNull(timeLineRequest.content())){
            this.content = timeLineRequest.content();
        }
        return this;
    }

    public TimeLine update(final Long order,final String date){
        this.date = date;
        this.order = order;
        return this;
    }
}

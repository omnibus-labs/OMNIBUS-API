package com.omnibus.domain.door.vo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.omnibus.domain.door_decoration.Sign;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class CurrentSign {

    
    //연관관계 설정
    /**
     * Door -> Decoration 단방향 참조(역방향 X)
     * 더 좋은 개발 방향이 있으면 알려주세요.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "door_door_decoration",
        joinColumns = @JoinColumn(name = "door_id", referencedColumnName = "door_id", nullable = false),
        inverseJoinColumns = @JoinColumn(name = "door_element_id", referencedColumnName = "door_element_id", nullable = false)
    )
    private List<Sign> signs;
    
    @Builder.Default
    @Column(name = "currentSign_setting")
    private Map<String, Object> settings = new HashMap<String, Object>();
}

package com.omnibus.domain.door.vo;

import java.util.HashMap;
import java.util.Map;

import com.omnibus.domain.door_decoration.Handle;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class CurrentHandle {

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "handle_door_element_id", referencedColumnName = "door_element_id", nullable = true)
    private Handle handle;

    @Builder.Default
    @Column(name = "currentHandle_setting")
    private Map<String, Object> settings = new HashMap<String, Object>();
}

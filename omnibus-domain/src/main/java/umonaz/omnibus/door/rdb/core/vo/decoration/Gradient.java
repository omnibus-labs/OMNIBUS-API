package umonaz.omnibus.door.rdb.core.vo.decoration;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
public class Gradient {

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(column = @Column(name = "begin_x"),name = "dx"),
        @AttributeOverride(column = @Column(name = "begin_y"),name = "dy")
    })
    private Position begin;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(column = @Column(name = "end_x"),name = "dx"),
        @AttributeOverride(column = @Column(name = "end_y"),name = "dy")
    })
    private Position end;

    @Builder.Default
    private List<Double> stops = new ArrayList<Double>();

    @Builder.Default
    private List<String> colors = new ArrayList<String>();;
}

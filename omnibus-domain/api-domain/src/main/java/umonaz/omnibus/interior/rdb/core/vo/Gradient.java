package umonaz.omnibus.interior.rdb.core.vo;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
public class Gradient {

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(column = @Column(name = "begin_x"), name = "dx"),
        @AttributeOverride(column = @Column(name = "begin_y"), name = "dy")
    })
    private Position begin;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(column = @Column(name = "end_x"), name = "dx"),
        @AttributeOverride(column = @Column(name = "end_y"), name = "dy")
    })
    private Position end;

    @Builder.Default
    @Column(name = "stops", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> stops = new ArrayList<String>();

    @Builder.Default
    @Column(name = "colors", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> colors = new ArrayList<String>();
}

package umonaz.omnibus.door.rdb.core.vo.decoration;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Position {

    /**
     * x좌표
     */
    private Double dx;

    /**
     * y좌표
     */
    private Double dy;

}

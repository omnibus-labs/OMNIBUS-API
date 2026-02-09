package umonaz.omnibus.postit.domain.model.vo;

import java.io.Serializable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 이건 포스트잇 내용 중 일부를 가리는(블라인드 처리) 구간을 나타내는 값 객체입니다.
 */
@Embeddable
@AllArgsConstructor( access = AccessLevel.PUBLIC )
@NoArgsConstructor( access = AccessLevel.PROTECTED )
@Builder
@Getter
public class HiddenRange implements Serializable{

    @Column(name = "hidden_start")
    private Integer start;

    @Column(name = "hidden_end")
    private Integer end;

}

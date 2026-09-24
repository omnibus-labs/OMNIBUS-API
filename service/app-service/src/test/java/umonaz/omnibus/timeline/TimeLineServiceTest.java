package umonaz.omnibus.timeline;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.timeline.exception.TimeLineNotFoundException;
import umonaz.omnibus.timeline.mapper.TimeLineMapper;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import umonaz.omnibus.timeline.repository.TimeLineRepository;

/**
 * 이야기 단건 조회의 소유자 조건.
 *
 * <p>저장소 시그니처는 {@code findByIdAndUserId(이야기 id, 사용자 id)} 인데 두 값이 모두 {@code UUID} 라 뒤집어 넘겨도
 * 컴파일이 된다. 뒤집히면 조회가 언제나 빈 값이라 수정(PUT·PATCH)이 전부 TIMELINE-001 로 떨어지고, 사용자 id 하나로 찾는
 * 목록 조회는 멀쩡해 원인이 늦게 드러난다. 순서를 인자로 못 박아 둔다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TimeLineService — 이야기 단건 조회")
class TimeLineServiceTest {

    @Mock
    private TimeLineRepository timeLineRepository;

    @Mock
    private TimeLineMapper timeLineMapper;

    @Mock
    private AssetLoader assetLoader;

    @InjectMocks
    private TimeLineService timeLineService;

    private final UUID userId = UUID.randomUUID();

    private final UUID timeLineId = UUID.randomUUID();

    private final TimeLine timeLine = TimeLine.builder().id(timeLineId).build();

    @Test
    @DisplayName("소유자 조건을 (이야기 id, 사용자 id) 순서로 넘긴다")
    void findTimeLine_저장소_시그니처_순서로_조회한다() {
        given(timeLineRepository.findByIdAndUserId(timeLineId, userId)).willReturn(Optional.of(timeLine));

        assertThat(timeLineService.findTimeLine(userId, timeLineId.toString())).isSameAs(timeLine);
        then(timeLineRepository).should().findByIdAndUserId(timeLineId, userId);
    }

    @Test
    @DisplayName("남의 이야기는 등록된 연혁이 아니라고 알린다")
    void findTimeLine_소유자가_아니면_예외를_던진다() {
        given(timeLineRepository.findByIdAndUserId(timeLineId, userId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> timeLineService.findTimeLine(userId, timeLineId.toString()))
                .isInstanceOf(TimeLineNotFoundException.class);
    }

    @Test
    @DisplayName("PUT 수정이 같은 조회를 거쳐 매퍼까지 닿는다")
    void updateTimeLine_조회한_이야기에_요청을_반영한다() {
        TimeLineCommand command = TimeLineCommand.builder()
                .date(LocalDate.of(2026, 9, 1))
                .keyword("hi")
                .content("jjgjgjhhhh")
                .isFavorite(false)
                .build();
        given(timeLineRepository.findByIdAndUserId(timeLineId, userId)).willReturn(Optional.of(timeLine));

        assertThat(timeLineService.updateTimeLine(userId, timeLineId.toString(), command))
                .isSameAs(timeLine);
        then(timeLineMapper).should().putMap(timeLine, command);
    }
}

package umonaz.omnibus.timeline;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.timeline.mapper.TimeLineMapper;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import umonaz.omnibus.timeline.repository.TimeLineRepository;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 이야기에 붙일 자산의 소유권.
 *
 * <p>이야기 저장은 요청에 실린 자산 id 를 그대로 조회해 붙였다. 붙이는 일을 {@code TimeLineMapper} 의 {@code @AfterMapping} 훅이 맡고
 * 있었고, 그 자리에는 요청한 사용자가 없어 소유자를 볼 수 없었다. 자산 id 만 알면 남이 올린 사진을 자기 이야기에 매달 수 있었고, 붙은 사진은
 * {@code GET /api/timeline} 응답으로 그대로 내려갔다.
 *
 * <p>같은 검사가 비밀 저장에는 이미 있었다({@code SecretServiceAssetOwnershipTest}). 규칙을 {@code AssetAttachPolicy} 로 모으고,
 * 이야기 쪽에서도 실제로 돌아가는지 여기서 못 박는다.
 */
@DisplayName("TimeLineService — 이야기에 붙일 자산의 소유권")
class TimeLineAssetOwnershipTest {

    private TimeLineRepository timeLineRepository;
    private TimeLineMapper timeLineMapper;
    private AssetLoader assetLoader;
    private TimeLineService timeLineService;

    private UUID ownerId;
    private Users owner;

    /** {@code timeLineMapper.map} 이 돌려주는 새 이야기. 저장소는 목이라 이 인스턴스를 직접 본다. */
    private TimeLine mapped;

    @BeforeEach
    void setUp() {
        timeLineRepository = mock(TimeLineRepository.class);
        timeLineMapper = mock(TimeLineMapper.class);
        assetLoader = mock(AssetLoader.class);
        timeLineService = new TimeLineService(timeLineRepository, timeLineMapper, assetLoader);

        ownerId = UUID.randomUUID();
        owner = Users.builder().id(ownerId).build();

        mapped = TimeLine.builder().build();
        given(timeLineMapper.map(any(TimeLineCommand.class))).willReturn(mapped);
    }

    private static Asset asset(final UUID uploaderId, final String contentType) {
        return Asset.builder()
                .id(UUID.randomUUID())
                .uploaderId(uploaderId)
                .contentType(contentType)
                .build();
    }

    private static TimeLineCommand commandWith(final Set<String> assetIds) {
        return TimeLineCommand.builder()
                .date(LocalDate.of(2026, 9, 5))
                .keyword("첫 만남")
                .content("그날의 이야기")
                .assets(assetIds)
                .build();
    }

    private static Set<String> oneId() {
        return Set.of(UUID.randomUUID().toString());
    }

    @Test
    @DisplayName("본인이 올린 이미지는 붙는다")
    void 본인_이미지는_붙는다() {
        final Asset own = asset(ownerId, "image/png");
        given(assetLoader.loadByIds(anyCollection())).willReturn(List.of(own));

        timeLineService.createTimeLine(owner, commandWith(oneId()));

        assertThat(mapped.getImages()).containsExactly(own);
    }

    @Test
    @DisplayName("남이 올린 자산은 붙이지 못한다")
    void 남의_자산은_거절한다() {
        given(assetLoader.loadByIds(anyCollection())).willReturn(List.of(asset(UUID.randomUUID(), "image/png")));

        assertThatThrownBy(() -> timeLineService.createTimeLine(owner, commandWith(oneId())))
                .isInstanceOf(AssetNotOwnedException.class);
    }

    @Test
    @DisplayName("업로더가 없는 공용 자산도 붙이지 못한다")
    void 공용_자산은_거절한다() {
        given(assetLoader.loadByIds(anyCollection())).willReturn(List.of(asset(null, "image/png")));

        assertThatThrownBy(() -> timeLineService.createTimeLine(owner, commandWith(oneId())))
                .isInstanceOf(AssetNotOwnedException.class);
    }

    @Test
    @DisplayName("본인 자산이어도 이미지가 아니면 붙이지 못한다")
    void 이미지가_아니면_거절한다() {
        given(assetLoader.loadByIds(anyCollection())).willReturn(List.of(asset(ownerId, "text/html")));

        assertThatThrownBy(() -> timeLineService.createTimeLine(owner, commandWith(oneId())))
                .isInstanceOf(AssetNotImageException.class);
    }

    @Test
    @DisplayName("수정 경로에서도 같은 검사가 돈다 — 남의 자산으로 바꿔치기하지 못한다")
    void 수정에서도_소유자를_본다() {
        final TimeLine stored = TimeLine.builder().id(UUID.randomUUID()).build();
        given(timeLineRepository.findByIdAndUserId(stored.getId(), ownerId)).willReturn(Optional.of(stored));
        given(assetLoader.loadByIds(anyCollection())).willReturn(List.of(asset(UUID.randomUUID(), "image/png")));

        assertThatThrownBy(() ->
                        timeLineService.patchTimeLine(ownerId, stored.getId().toString(), commandWith(oneId())))
                .isInstanceOf(AssetNotOwnedException.class);
    }

    @Test
    @DisplayName("이미지 없이 글만 남긴 이야기는 자산을 조회하지 않는다")
    void 빈_목록은_조회하지_않는다() {
        assertThatCode(() -> timeLineService.createTimeLine(owner, commandWith(Set.of())))
                .doesNotThrowAnyException();

        then(assetLoader).should(never()).loadByIds(anyCollection());
    }

    @Test
    @DisplayName("붙어 있던 이미지를 모두 뗀 수정이 반영된다")
    void 빈_목록은_이미지를_비운다() {
        final TimeLine stored = TimeLine.builder().id(UUID.randomUUID()).build();
        stored.attachAssets(List.of(asset(ownerId, "image/png")));
        given(timeLineRepository.findByIdAndUserId(stored.getId(), ownerId)).willReturn(Optional.of(stored));

        timeLineService.patchTimeLine(ownerId, stored.getId().toString(), commandWith(Set.of()));

        assertThat(stored.getImages()).isEmpty();
    }

    @Test
    @DisplayName("자산 필드를 보내지 않은 수정은 붙어 있던 이미지를 그대로 둔다")
    void 필드가_없으면_유지한다() {
        final TimeLine stored = TimeLine.builder().id(UUID.randomUUID()).build();
        stored.attachAssets(List.of(asset(ownerId, "image/png")));
        given(timeLineRepository.findByIdAndUserId(stored.getId(), ownerId)).willReturn(Optional.of(stored));

        timeLineService.patchTimeLine(ownerId, stored.getId().toString(), commandWith(null));

        assertThat(stored.getImages()).hasSize(1);
        then(assetLoader).should(never()).loadByIds(anyCollection());
    }
}

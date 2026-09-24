package umonaz.omnibus.news.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import umonaz.omnibus.event.NewsPublishedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.news.exception.NewsNotFoundException;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.news.rdb.entity.News;
import umonaz.omnibus.news.repository.NewsRepository;

@DisplayName("NewsAdminFacade — 소식 게시와 푸시")
class NewsAdminFacadeTest {

    private NewsRepository newsRepository;
    private EventPublisher eventPublisher;
    private NewsAdminFacade newsAdminFacade;
    private UUID newsId;

    @BeforeEach
    void setUp() {
        newsRepository = mock(NewsRepository.class);
        eventPublisher = mock(EventPublisher.class);
        newsAdminFacade = new NewsAdminFacade(newsRepository, eventPublisher);
        newsId = UUID.randomUUID();
    }

    @Test
    @DisplayName("초안을 게시하면 제목과 게시 시각을 담아 소식 게시 이벤트를 발행한다 — 이벤트 알림 수신자에게 푸시가 나간다")
    void 게시_이벤트() {
        News draft = news();
        given(newsRepository.findById(newsId)).willReturn(Optional.of(draft));

        newsAdminFacade.publish(newsId);

        ArgumentCaptor<NewsPublishedEvent> captor = ArgumentCaptor.forClass(NewsPublishedEvent.class);
        verify(eventPublisher).publish(captor.capture());
        assertThat(captor.getValue())
                .isEqualTo(new NewsPublishedEvent(newsId, "추석 연휴 고객센터 운영 안내", draft.getPublishedAt()));
    }

    @Test
    @DisplayName("이미 게시된 소식을 다시 게시해도 이벤트를 또 내지 않는다 — 버튼을 두 번 눌러 같은 푸시가 두 번 가지 않게")
    void 재게시_무시() {
        News published = news();
        published.publish(LocalDateTime.of(2026, 9, 18, 10, 0));
        given(newsRepository.findById(newsId)).willReturn(Optional.of(published));

        newsAdminFacade.publish(newsId);

        verify(eventPublisher, never()).publish(any());
    }

    @Test
    @DisplayName("없는 소식이면 게시도 이벤트도 없다")
    void 없는소식() {
        given(newsRepository.findById(newsId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> newsAdminFacade.publish(newsId)).isInstanceOf(NewsNotFoundException.class);

        verify(eventPublisher, never()).publish(any());
    }

    private News news() {
        return News.draft(NewsContentType.NATIVE, "추석 연휴 고객센터 운영 안내", "연휴 기간에는 답변이 늦어질 수 있습니다.", null).toBuilder()
                .id(newsId)
                .build();
    }
}

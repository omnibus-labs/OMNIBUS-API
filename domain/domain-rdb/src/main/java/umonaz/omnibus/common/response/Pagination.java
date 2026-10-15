package umonaz.omnibus.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;

@Builder
@Getter
@RequiredArgsConstructor
public final class Pagination {

    private final Integer currentPage;
    private final Integer pageSize;
    private final Long totalElements;
    private final Integer totalPages;

    /** 목록 안에서 아직 확인하지 않은 건수. 미확인 개념이 있는 목록만 채우며, 없으면 응답에서 빠진다. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final Long unreadCount;

    public static <T> Pagination of(final Page<T> resultPage) {
        return of(resultPage, null);
    }

    public static <T> Pagination of(final Page<T> resultPage, final Long unreadCount) {
        return Pagination.builder()
                .currentPage(resultPage.getPageable().getPageNumber() + 1)
                .pageSize(resultPage.getPageable().getPageSize())
                .totalElements(resultPage.getTotalElements())
                .totalPages(resultPage.getTotalPages())
                .unreadCount(unreadCount)
                .build();
    }
}

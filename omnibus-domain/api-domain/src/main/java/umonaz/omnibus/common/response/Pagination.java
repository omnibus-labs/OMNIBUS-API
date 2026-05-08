package umonaz.omnibus.common.response;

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

    public static <T> Pagination of(final Page<T> resultPage) {
        return Pagination.builder()
                .currentPage(resultPage.getPageable().getPageNumber() + 1)
                .pageSize(resultPage.getPageable().getPageSize())
                .totalElements(resultPage.getTotalElements())
                .totalPages(resultPage.getTotalPages())
                .build();
    }
}

package ir.platform.shared.kernel.web;

import org.springframework.data.domain.Page;

import java.time.OffsetDateTime;
import java.util.List;

public record PagedResponse<T>(List<T> data, PageMetadata pagination, OffsetDateTime timestamp) {

    public static <T> PagedResponse<T> of(Page<T> springDataPage) {
        PageMetadata metadata = new PageMetadata(
                springDataPage.getNumber(),
                springDataPage.getSize(),
                springDataPage.getTotalElements(),
                springDataPage.getTotalPages(),
                springDataPage.hasNext(),
                springDataPage.hasPrevious());

        return new PagedResponse<>(springDataPage.getContent(), metadata, OffsetDateTime.now());
    }

    public static <T> PagedResponse<T> of(List<T> content, PageMetadata pagination) {
        return new PagedResponse<>(content, pagination, OffsetDateTime.now());
    }
}

package ir.platform.shared.kernel.web;

public record PageMetadata(
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious) {
}

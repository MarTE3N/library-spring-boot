package pl.hekkert.library.books;

import java.util.List;

public record TestPagedModel<T>(
        List<T> content,
        PageMetadata page
) {
    public record PageMetadata(
            int size,
            int number,
            long totalElements,
            int totalPages
    ) {}
}

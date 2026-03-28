package pl.hekkert.library.books.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import pl.hekkert.library.books.Book;

import java.util.UUID;

public record BookResponse (

        @JsonProperty("book_id")
        String bookId,
        String title,
        String author,
        String publishedDate,
        String createdAt,
        boolean isOwner
) {
        public static BookResponse fromBook(Book book, boolean isOwner) {
                return new BookResponse(
                        book.getId().toString(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getPublishedDate().toString(),
                        book.getCreatedAt().toString(),
                        isOwner
                );
        }

        public static BookResponse fromBook(Book book, UUID userId) {
                boolean isOwner = (
                        book.getCreatedBy() != null &&
                        book.getCreatedBy().getId().equals(userId)
                );
                return fromBook(book, isOwner);
        }
}

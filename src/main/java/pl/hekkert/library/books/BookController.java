package pl.hekkert.library.books;


import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.hekkert.library.books.dto.BookResponse;
import pl.hekkert.library.books.dto.CreateBookRequest;
import pl.hekkert.library.books.dto.UpdateBookRequest;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public PagedModel<BookResponse> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishedDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder
    ) {
        int safeSize = Math.min(size, 50);
        String safeSortBy = sortBy.equalsIgnoreCase("publishedDate") ? "publishedDate" : "createdAt";

        Sort.Direction direction = sortOrder.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, safeSize, Sort.by(direction, safeSortBy));

        Page<BookResponse> booksPage = bookService.getAllBooks(pageable);

        return new PagedModel<>(booksPage);
    }

    @GetMapping("/{bookId}")
    public BookResponse getBook(
            @PathVariable UUID bookId
    ) {
        return bookService.getBook(bookId);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody CreateBookRequest body
    ) {
        BookResponse book = bookService.createBook(body);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/books/"+book.bookId())
                .build().toUri();

        return ResponseEntity.created(location).body(book);
    }


    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{bookId}")
    public void deleteBook(
            @PathVariable UUID bookId
    ) {
        bookService.deleteBook(bookId);
    }

    @PatchMapping("/{bookId}")
    public BookResponse patchBook(
            @PathVariable UUID bookId,
            @Valid @RequestBody UpdateBookRequest body
    ) {
        return bookService.updateBook(bookId, body);
    }
}

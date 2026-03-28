package pl.hekkert.library.books;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pl.hekkert.library.books.dto.BookResponse;
import pl.hekkert.library.books.dto.CreateBookRequest;
import pl.hekkert.library.books.dto.UpdateBookRequest;
import pl.hekkert.library.exception.ForbiddenException;
import pl.hekkert.library.exception.NotFoundException;
import pl.hekkert.library.security.UserIdAuthentication;
import pl.hekkert.library.user.User;

import java.time.Instant;
import java.util.UUID;

@Service
public class BookService {

    private final BookRepository bookRepository;


    @Autowired
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }


    public Page<BookResponse> getAllBooks(Pageable pageable) {
        UUID userId = UserIdAuthentication.requireUserId();
        Page<Book> booksPage = bookRepository.findAll(pageable);
        return booksPage.map(book ->
                BookResponse.fromBook(book, userId)
        );
    }

    public BookResponse getBook(UUID bookId) {
        UUID userId = UserIdAuthentication.requireUserId();
        Book book = bookRepository.findById(bookId).orElseThrow(() -> new NotFoundException("Book not found"));

        return BookResponse.fromBook(book, userId);
    }

    public BookResponse createBook(CreateBookRequest request) {
        UUID userId = UserIdAuthentication.requireUserId();

        Book book = new Book();
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setPublishedDate(request.publishedDate());
        book.setCreatedBy(new User() {{
            setId(userId);
        }});
        book.setCreatedAt(Instant.ofEpochSecond(System.currentTimeMillis()));
        book.setUpdatedAt(Instant.ofEpochSecond(System.currentTimeMillis()));


        Book savedBook = bookRepository.save(book);

        return BookResponse.fromBook(savedBook, true);
    }

    public void deleteBook(UUID bookId) {
        UUID userId = UserIdAuthentication.requireUserId();

        Book book = bookRepository.findById(bookId).orElseThrow(() -> new NotFoundException("Book not found"));

        if (!book.getCreatedBy().getId().equals(userId)) {
            throw new ForbiddenException("You are not allowed to delete this book, because you are not the creator of it.");
        }

        bookRepository.deleteById(bookId);
    }

    public BookResponse updateBook(UUID bookId, UpdateBookRequest request) {
        UUID userId = UserIdAuthentication.requireUserId();

        Book book = bookRepository.findById(bookId).orElseThrow(() -> new NotFoundException("Book not found"));

        if (!book.getCreatedBy().getId().equals(userId)) {
            throw new ForbiddenException("You are not allowed to delete this book, because you are not the creator of it.");
        }

        if (request.title() != null) book.setTitle(request.title());
        if (request.author() != null) book.setAuthor(request.author());
        if (request.publishedDate() != null) book.setPublishedDate(request.publishedDate());

        if (request.title() != null || request.author() != null || request.publishedDate() != null) {
            book.setUpdatedAt(Instant.ofEpochSecond(System.currentTimeMillis()));
        }

        bookRepository.save(book);
        return BookResponse.fromBook(book, true);
    }
}

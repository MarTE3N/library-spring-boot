package pl.hekkert.library.books.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record UpdateBookRequest (

        @Size(min=3, message = "Title must be at least 3 characters long")
        @Size(max=255, message = "Title must be at most 255 characters long")
        String title,

        @Size(min=3, message = "Author must be at least 3 characters long")
        @Size(max=255, message = "Author must be at most 255 characters long")
        String author,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate publishedDate
){}

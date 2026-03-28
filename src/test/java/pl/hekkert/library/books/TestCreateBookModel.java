package pl.hekkert.library.books;

import java.time.LocalDate;

public record TestCreateBookModel(
        String title,
        String author,
        String publishedDate
) {}
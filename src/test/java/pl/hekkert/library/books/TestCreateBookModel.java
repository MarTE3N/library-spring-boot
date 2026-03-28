package pl.hekkert.library.books;


public record TestCreateBookModel(
        String title,
        String author,
        String publishedDate
) {}
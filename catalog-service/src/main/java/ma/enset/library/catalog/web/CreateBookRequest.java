package ma.enset.library.catalog.web;

public record CreateBookRequest(
        String title,
        String author,
        String isbn,
        String category,
        boolean available
) {
}

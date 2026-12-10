package ma.enset.library.loan.client;

public record BookDto(String id, String title, String author, String isbn, String category, boolean available) {
}

package ma.enset.library.catalog.web;

import ma.enset.library.catalog.domain.Book;
import ma.enset.library.catalog.repository.BookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/books")
public class BookRestController {

    private final BookRepository repository;

    public BookRestController(BookRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Book> all() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Book byId(@PathVariable String id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@RequestBody CreateBookRequest request) {
        Book book = new Book(UUID.randomUUID().toString(), request.title(), request.author(),
                request.isbn(), request.category(), request.available(), Instant.now());
        return repository.save(book);
    }

    @PatchMapping("/{id}/availability")
    public Book changeAvailability(@PathVariable String id, @RequestParam boolean available) {
        Book book = byId(id);
        book.setAvailable(available);
        return repository.save(book);
    }
}

package ma.enset.library.loan.web;

import ma.enset.library.loan.client.BookClient;
import ma.enset.library.loan.client.BookDto;
import ma.enset.library.loan.domain.Loan;
import ma.enset.library.loan.repository.LoanRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/loans")
public class LoanRestController {

    private final LoanRepository repository;
    private final BookClient bookClient;

    public LoanRestController(LoanRepository repository, BookClient bookClient) {
        this.repository = repository;
        this.bookClient = bookClient;
    }

    @GetMapping
    public List<Loan> all() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Loan byId(@PathVariable String id) {
        return repository.findById(id).orElseThrow(() -> new LoanNotFoundException(id));
    }

    @GetMapping("/{id}/book")
    public BookDto book(@PathVariable String id) {
        return bookClient.findById(byId(id).getBookId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Loan create(@RequestBody CreateLoanRequest request) {
        BookDto book = bookClient.findById(request.bookId());
        if (!book.available()) {
            throw new BookUnavailableException(request.bookId());
        }
        Loan loan = new Loan(
                UUID.randomUUID().toString(),
                request.bookId(),
                request.borrower(),
                LocalDate.now(),
                LocalDate.now().plusDays(21),
                false);
        return repository.save(loan);
    }

    @PutMapping("/{id}/return")
    public Loan returnLoan(@PathVariable String id) {
        Loan loan = byId(id);
        loan.setReturned(true);
        return repository.save(loan);
    }
}

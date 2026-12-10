package ma.enset.library.loan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "library_loans")
public class Loan {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "book_id", nullable = false)
    private String bookId;

    @Column(nullable = false)
    private String borrower;

    @Column(name = "loan_date", nullable = false)
    private LocalDate loanDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private boolean returned;

    protected Loan() {
    }

    public Loan(String id, String bookId, String borrower, LocalDate loanDate, LocalDate dueDate, boolean returned) {
        this.id = id;
        this.bookId = bookId;
        this.borrower = borrower;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returned = returned;
    }

    public String getId() {
        return id;
    }

    public String getBookId() {
        return bookId;
    }

    public String getBorrower() {
        return borrower;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isReturned() {
        return returned;
    }

    public void setReturned(boolean returned) {
        this.returned = returned;
    }
}

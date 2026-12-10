package ma.enset.library.loan.repository;

import ma.enset.library.loan.domain.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, String> {
}

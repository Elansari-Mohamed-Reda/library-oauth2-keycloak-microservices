package ma.enset.library.loan.config;

import ma.enset.library.loan.domain.Loan;
import ma.enset.library.loan.repository.LoanRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.UUID;

@Configuration
public class LoanDataInitializer {

    @Bean
    CommandLineRunner seedLoans(LoanRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.save(new Loan(UUID.randomUUID().toString(), "seed-book-1", "Sara",
                    LocalDate.now().minusDays(5), LocalDate.now().plusDays(16), false));
            repository.save(new Loan(UUID.randomUUID().toString(), "seed-book-2", "Yassine",
                    LocalDate.now().minusDays(30), LocalDate.now().minusDays(9), true));
        };
    }
}

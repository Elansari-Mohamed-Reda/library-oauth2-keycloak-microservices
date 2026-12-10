package ma.enset.library.catalog.config;

import ma.enset.library.catalog.domain.Book;
import ma.enset.library.catalog.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Configuration
public class BookDataInitializer {

    @Bean
    CommandLineRunner seedBooks(BookRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            Instant now = Instant.now();
            repository.saveAll(List.of(
                    new Book(UUID.randomUUID().toString(), "Effective Java", "Joshua Bloch",
                            "9780134685991", "TECHNOLOGY", true, now),
                    new Book(UUID.randomUUID().toString(), "Les Miserables", "Victor Hugo",
                            "9780451419439", "NOVEL", true, now),
                    new Book(UUID.randomUUID().toString(), "The Little Book of Semaphores", "Allen B. Downey",
                            "9781441418685", "TECHNOLOGY", true, now),
                    new Book(UUID.randomUUID().toString(), "L'Etranger", "Albert Camus",
                            "9782070360024", "NOVEL", false, now)
            ));
        };
    }
}

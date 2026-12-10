package ma.enset.library.loan.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalog-service", url = "${catalog.url}")
public interface BookClient {

    @GetMapping("/api/books/{id}")
    BookDto findById(@PathVariable("id") String id);
}

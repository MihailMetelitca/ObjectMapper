import entity.Customer;
import entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import repository.CustomerRepository;
import repository.ProductRepository;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            Product p1 = Product.builder()
                    .name("Ноутбук")
                    .description("Мощный игровой ноутбук")
                    .price(BigDecimal.valueOf(1200.00))
                    .quantityInStock(10)
                    .build();
            Product p2 = Product.builder()
                    .name("Мышь")
                    .description("Беспроводная мышь")
                    .price(BigDecimal.valueOf(25.50))
                    .quantityInStock(50)
                    .build();
            productRepository.save(p1);
            productRepository.save(p2);
        }

        if (customerRepository.count() == 0) {
            Customer c1 = Customer.builder()
                    .firstName("Иван")
                    .lastName("Петров")
                    .email("ivan@example.com")
                    .contactNumber("+123456789")
                    .build();
            customerRepository.save(c1);
        }
    }
}

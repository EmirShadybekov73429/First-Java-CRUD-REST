package pl.vistula.customers.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Spring Data builds the SQL from the method name:
    // WHERE lower(first_name) LIKE %name% OR lower(last_name) LIKE %name%
    List<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
}

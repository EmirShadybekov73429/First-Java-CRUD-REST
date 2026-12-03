package pl.vistula.customers.customer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    // GET /api/customers            -> all customers
    // GET /api/customers?name=John  -> filter by first or last name
    @GetMapping
    public List<Customer> getAll(@RequestParam(required = false) String name) {
        return service.findAll(name);
    }

    // GET /api/customers/{id} -> 200 or 404
    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/customers -> 201 Created (400 if invalid)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(@Valid @RequestBody Customer customer) {
        return service.create(customer);
    }

    // PUT /api/customers/{id} -> 200 (400 if invalid, 404 if missing)
    @PutMapping("/{id}")
    public Customer update(@PathVariable Long id, @Valid @RequestBody Customer customer) {
        return service.update(id, customer);
    }

    // DELETE /api/customers/{id} -> 204 No Content (404 if missing)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/statistics")
    public Map<String, Object> statistics() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("totalCustomers", service.count());
        body.put("contributorStudentId", "73380");
        return body;
    }
}

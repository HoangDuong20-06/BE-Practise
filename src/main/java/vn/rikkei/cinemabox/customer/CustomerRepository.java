package vn.rikkei.cinemabox.customer;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.rikkei.cinemabox.showtime.Showtime;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findCustomerById(Long id);
    boolean existsByEmail(String email);
}



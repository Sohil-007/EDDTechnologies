package com.eddtech.services;

import com.eddtech.domain.user.Customer;
import com.eddtech.repository.InMemoryUserRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTests {

    @Test
    void creates_walkin_and_flags_delinquent() {
        InMemoryUserRepository repo = new InMemoryUserRepository();
        CustomerService svc = new CustomerService(repo);

        Customer c = svc.createWalkIn("Walk In", "walk@example.com", "+9100000001");
        assertNotNull(c.getId());
        assertFalse(c.isRegistered());
        assertFalse(c.isDelinquent());

        svc.setDelinquent(c.getId(), true);
        Customer fetched = (Customer) repo.findById(c.getId()).orElseThrow();
        assertTrue(fetched.isDelinquent());
    }
}

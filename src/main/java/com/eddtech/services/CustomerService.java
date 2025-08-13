package com.eddtech.services;

import com.eddtech.domain.user.Customer;
import com.eddtech.domain.user.User;
import com.eddtech.exceptions.NotFoundException;
import com.eddtech.repository.InMemoryUserRepository;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class CustomerService {
    private final InMemoryUserRepository users;

    public CustomerService(InMemoryUserRepository users) {
        this.users = Objects.requireNonNull(users);
    }

    /** Creates a new walk-in (unregistered) customer and persists it. */
    public Customer createWalkIn(String name, String email, String phone) {
        Customer c = new Customer(name, false, email, phone);
        users.save(c);
        return c;
    }

    public void upgradeToRegistered(String customerId) {
        Customer c = getCustomer(customerId);
        c.upgrade();
        users.save(c);
    }

    public void setDelinquent(String customerId, boolean flag) {
        Customer c = getCustomer(customerId);
        c.setDelinquent(flag);
        users.save(c);
    }

    public List<Customer> allCustomers() {
        return users.findAll().stream()
                .filter(u -> u instanceof Customer)
                .map(u -> (Customer) u)
                .collect(Collectors.toList());
    }

    private Customer getCustomer(String id) {
        User u = users.findById(id).orElseThrow(() -> new NotFoundException("Customer not found: " + id));
        if (u instanceof Customer c) return c;
        throw new NotFoundException("User is not a customer: " + id);
    }
}

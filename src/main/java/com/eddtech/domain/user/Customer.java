package com.eddtech.domain.user;

public class Customer extends User {
    private boolean registered;
    private boolean delinquent;
    private final String email;
    private final String phone;

    public Customer(String name, boolean registered) {
        this(name, registered, null, null);
    }

    public Customer(String name, boolean registered, String email, String phone) {
        super(name, Role.CUSTOMER);
        this.registered = registered;
        this.email = email;
        this.phone = phone;
        this.delinquent = false;
    }

    public boolean isRegistered() { return registered; }
    public void upgrade() { this.registered = true; }

    public boolean isDelinquent() { return delinquent; }
    public void setDelinquent(boolean value) { this.delinquent = value; }

    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}

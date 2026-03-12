package model;

import java.io.Serializable;

/**
 * Customer.java
 * 
 * Represents a customer for billing purposes.
 * Stores basic customer information that appears on invoices.
 * 
 * Implements Serializable so it can be saved as part of an Invoice.
 */
public class Customer implements Serializable {

    private static final long serialVersionUID = 1L;

    // ---- Fields ----
    private String name;    // Customer's full name
    private String phone;   // Contact phone number

    // ---- Constructor ----

    /**
     * Creates a new Customer with name and phone.
     *
     * @param name  customer's full name
     * @param phone customer's phone number
     */
    public Customer(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    // ---- Getters ----

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    // ---- Setters ----

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}

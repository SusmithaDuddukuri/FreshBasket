package com.freshbasket.model;

import jakarta.persistence.*;

@Entity
public class CustomerOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String address;
    @Column(length = 4000)
    private String items;
    private long total;
    private String created;

    protected CustomerOrder() {
        // required by JPA
    }

    public CustomerOrder(String email, String address, String items, long total, String created) {
        this.email = email;
        this.address = address;
        this.items = items;
        this.total = total;
        this.created = created;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getItems() {
        return items;
    }

    public long getTotal() {
        return total;
    }

    public String getCreated() {
        return created;
    }

    private String status = "PLACED";

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    private String courier;

    public String getCourier() {
        return courier;
    }

    public void setCourier(String courier) {
        this.courier = courier;
    }
}

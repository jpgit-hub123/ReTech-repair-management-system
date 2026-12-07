package edu.retech.model.dto;

import java.time.LocalDateTime;

public class CustomerDTO {

    private int customerId;
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private Boolean active;
    private LocalDateTime createdAt;

    public CustomerDTO() {
    }

    public CustomerDTO(String fullName, String phoneNumber, String email, String address) {
        this.fullName = fullName;
        this.phone = phoneNumber;
        this.email = email;
        this.address = address;
    }

    public CustomerDTO(int customerId, String fullName, String phone, String email, String address) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public CustomerDTO(int id, String fullName, String phoneNumber, String email, String address, Boolean active,
                       LocalDateTime createdAt) {
        this.customerId = id;
        this.fullName = fullName;
        this.phone = phoneNumber;
        this.email = email;
        this.address = address;
        this.active = active;
        this.createdAt = createdAt;
    }

    public int getId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phone;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phone = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

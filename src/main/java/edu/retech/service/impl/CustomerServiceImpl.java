package edu.retech.service.impl;

import edu.retech.model.Customer;
import edu.retech.model.dto.CustomerDTO;
import edu.retech.repository.CustomerRepository;
import edu.retech.repository.impl.CustomerRepositoryImpl;
import edu.retech.service.CustomerService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository = new CustomerRepositoryImpl();

    @Override
    public boolean saveCustomer(CustomerDTO customerDTO) throws SQLException {

        if (customerDTO == null) {
            throw new IllegalArgumentException("Customer information is required.");
        }

        String fullName = normalize(customerDTO.getFullName());
        String phone = normalize(customerDTO.getPhoneNumber());
        String email = normalize(customerDTO.getEmail());
        String address = normalize(customerDTO.getAddress());

        validateFullName(fullName);
        validatePhone(phone);
        validateEmail(email);
        validateAddress(address);

        Customer customer = new Customer(fullName, phone, email, address);

        try {
            return customerRepository.save(customer);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("A customer with this email already exists.", e);
            }

            throw e;
        }
    }

    @Override
    public List<CustomerDTO> findAllCustomers() throws SQLException {

        List<Customer> customers = customerRepository.findAll();

        List<CustomerDTO> customerDTOs = new ArrayList<>();

        for (Customer customer : customers) {
            CustomerDTO customerDTO = new CustomerDTO(
                    customer.getCustomerId(),
                    customer.getFullName(),
                    customer.getPhone(),
                    customer.getEmail(),
                    customer.getAddress(),
                    customer.isActive(),
                    customer.getCreatedAt()
            );
            customerDTOs.add(customerDTO);
        }

        return customerDTOs;
    }

    @Override
    public boolean updateCustomer(CustomerDTO customerDTO) throws SQLException {

        if (customerDTO == null) {
            throw new IllegalArgumentException("Customer information is required.");
        }

        if (customerDTO.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        String fullName = normalize(customerDTO.getFullName());
        String phone = normalize(customerDTO.getPhoneNumber());
        String email = normalize(customerDTO.getEmail());
        String address = normalize(customerDTO.getAddress());

        validateFullName(fullName);
        validatePhone(phone);
        validateEmail(email);
        validateAddress(address);

        Customer customer = new Customer(
                customerDTO.getId(),
                fullName,
                phone,
                email,
                address
        );

        try {
            return customerRepository.update(customer);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                        "A customer with this email already exists.",
                        e
                );
            }

            throw e;
        }

    }

    @Override
    public boolean updateCustomerStatus(int customerId, boolean active) throws SQLException {
        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        return customerRepository.updateStatus(customerId, active);
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }

    private void validateFullName(String fullName) {
        if (fullName == null) {
            throw new IllegalArgumentException("Customer name is required.");
        }

        if (fullName.length() > 100) {
            throw new IllegalArgumentException("Customer name cannot exceed 100 characters.");
        }

        if (!fullName.matches("[\\p{L}\\p{M}][\\p{L}\\p{M}\\s.'’-]*")) {
            throw new IllegalArgumentException("Please enter a valid customer name.");
        }
    }

    private void validatePhone(String phone) {
        if (phone == null) {
            throw new IllegalArgumentException("Phone number is required.");
        }

        if (phone.length() > 20 || !phone.matches("[0-9+()\\s-]+") ||
                phone.replaceAll("\\D", "").length() < 7) {

            throw new IllegalArgumentException("Please enter a valid phone number.");
        }
    }

    private void validateEmail(String email) {
        // Email is optional
        if (email == null) {
            return;
        }

        if (email.length() > 100 || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
    }

    private void validateAddress(String address) {
        // Address is optional
        if (address != null && address.length() > 255) {
            throw new IllegalArgumentException("Address cannot exceed 255 characters.");
        }
    }
}

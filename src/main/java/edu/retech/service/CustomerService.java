package edu.retech.service;

import edu.retech.model.dto.CustomerDTO;

import java.sql.SQLException;
import java.util.List;

public interface CustomerService {

    boolean saveCustomer(CustomerDTO customerDTO) throws SQLException;

    List<CustomerDTO> findAllCustomers() throws SQLException;

    boolean updateCustomer(CustomerDTO customerDTO) throws SQLException;

    boolean updateCustomerStatus(int customerId, boolean active) throws SQLException;
}

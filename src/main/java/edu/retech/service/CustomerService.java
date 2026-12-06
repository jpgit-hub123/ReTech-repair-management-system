package edu.retech.service;

import edu.retech.model.dto.CustomerDTO;

import java.sql.SQLException;

public interface CustomerService {

    boolean saveCustomer(CustomerDTO customerDTO) throws SQLException;
}

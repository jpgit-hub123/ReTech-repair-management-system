package edu.retech.repository;

import edu.retech.model.Customer;

import java.sql.SQLException;

public interface CustomerRepository {

    boolean save(Customer customer) throws SQLException;
}

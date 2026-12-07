package edu.retech.repository;

import edu.retech.model.Customer;

import java.sql.SQLException;
import java.util.List;

public interface CustomerRepository {

    boolean save(Customer customer) throws SQLException;

    List<Customer> findAll() throws SQLException;

    boolean update(Customer customer) throws SQLException;

    boolean updateStatus(int customerId, boolean active) throws SQLException;
}

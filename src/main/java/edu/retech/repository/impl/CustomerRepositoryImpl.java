package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.model.Customer;
import edu.retech.repository.CustomerRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerRepositoryImpl implements CustomerRepository {

    @Override
    public boolean save(Customer customer) throws SQLException {

        String sql = "INSERT INTO customers (full_name, phone, email, address) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getPhone());

            setNullableString(statement, 3, customer.getEmail());
            setNullableString(statement, 4, customer.getAddress());

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted == 0) {
                return false;
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    customer.setCustomerId(generatedKeys.getInt(1));
                }
            }

            return true;

        }
    }

    @Override
    public List<Customer> findAll() throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = "SELECT customer_id, full_name, phone, email, address, created_at, is_active FROM customers " +
                "ORDER BY created_at DESC";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Customer customer = new Customer(
                        resultSet.getInt("customer_id"),
                        resultSet.getString("full_name"),
                        resultSet.getString("phone"),
                        resultSet.getString("email"),
                        resultSet.getString("address"),
                        resultSet.getBoolean("is_active"),
                        resultSet.getTimestamp("created_at").toLocalDateTime()
                );
                customers.add(customer);
            }
            return customers;
        }

    }

    @Override
    public boolean update(Customer customer) throws SQLException {

        String sql = "UPDATE customers SET full_Name = ?, phone = ?, email = ?, address = ? WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getPhone());
            setNullableString(statement, 3, customer.getEmail());
            setNullableString(statement, 4, customer.getAddress());
            statement.setInt(5, customer.getCustomerId());

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated > 0) {
                return true;
            }

            String checkSql = "SELECT 1 FROM customers WHERE customer_id = ?";

            try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {

                checkStatement.setInt(1, customer.getCustomerId());

                try (ResultSet resultSet = checkStatement.executeQuery()) {
                    return resultSet.next();
                }

            }
        }
    }

    @Override
    public boolean updateStatus(int customerId, boolean active) throws SQLException {

        String sql = "UPDATE customers SET is_active = ? WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBoolean(1, active);
            statement.setInt(2, customerId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated > 0) {
                return true;
            }

            String checkSql = "SELECT 1 FROM customers WHERE customer_id = ?";

            try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {

                checkStatement.setInt(1, customerId);

                try (ResultSet resultSet = checkStatement.executeQuery()) {
                    return resultSet.next();
                }
            }

        }
    }

    private void setNullableString(PreparedStatement statement, int parameterIndex, String value) throws SQLException {

        if (value == null || value.isBlank()) {
            statement.setNull(parameterIndex, Types.VARCHAR);
        } else {
            statement.setString(parameterIndex, value.trim());
        }
    }

}


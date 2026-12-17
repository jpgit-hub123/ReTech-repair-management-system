package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.model.SparePart;
import edu.retech.repository.SparePartRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SparePartRepositoryImpl implements SparePartRepository {

    @Override
    public boolean save(SparePart sparePart) throws SQLException {

        String sql = "INSERT INTO spare_parts (part_name, category, brand, unit_price, quantity, reorder_level, " +
                "description) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, sparePart.getPartName());
            statement.setString(2, sparePart.getCategory());
            setNullableString(statement, 3, sparePart.getBrand());
            statement.setBigDecimal(4, sparePart.getUnitPrice());
            statement.setInt(5, sparePart.getQuantity());
            statement.setInt(6, sparePart.getReorderLevel());
            setNullableString(statement, 7, sparePart.getDescription());

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted == 0) {
                return false;
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    sparePart.setPartId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException(
                            "Spare part inserted, but generated ID was not returned."
                    );
                }
            }

            return true;

        }
    }

    @Override
    public List<SparePart> findAll() throws SQLException {

        List<SparePart> spareParts = new ArrayList<>();

        String sql = "SELECT part_id, part_name, category, brand, unit_price, quantity, reorder_level, description, " +
                "created_at FROM spare_parts ORDER BY created_at DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                SparePart sparePart = new SparePart(
                        resultSet.getInt("part_id"),
                        resultSet.getString("part_name"),
                        resultSet.getString("category"),
                        resultSet.getString("brand"),
                        resultSet.getBigDecimal("unit_price"),
                        resultSet.getInt("quantity"),
                        resultSet.getInt("reorder_level"),
                        resultSet.getString("description"),
                        resultSet.getTimestamp("created_at").toLocalDateTime()
                );

                spareParts.add(sparePart);
            }
        }

        return spareParts;
    }

    @Override
    public List<SparePart> findAvailable() throws SQLException {

        String sql = "SELECT part_id, part_name, category, brand, unit_price, quantity, reorder_level, description, " +
                "created_at FROM spare_parts WHERE quantity > 0 ORDER BY part_name ASC";

        List<SparePart> spareParts = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                SparePart sparePart = new SparePart(
                        resultSet.getInt("part_id"),
                        resultSet.getString("part_name"),
                        resultSet.getString("category"),
                        resultSet.getString("brand"),
                        resultSet.getBigDecimal("unit_price"),
                        resultSet.getInt("quantity"),
                        resultSet.getInt("reorder_level"),
                        resultSet.getString("description"),
                        resultSet.getTimestamp("created_at").toLocalDateTime()
                );

                spareParts.add(sparePart);
            }
        }

        return spareParts;
    }

    @Override
    public boolean update(SparePart sparePart) throws SQLException {

        String sql = "UPDATE spare_parts SET part_name = ?, category = ?, brand = ?, unit_price = ?, quantity = ?, " +
                "reorder_level = ?, description = ? WHERE part_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, sparePart.getPartName());
            statement.setString(2, sparePart.getCategory());
            setNullableString(statement, 3, sparePart.getBrand());
            statement.setBigDecimal(4, sparePart.getUnitPrice());
            statement.setInt(5, sparePart.getQuantity());
            statement.setInt(6, sparePart.getReorderLevel());
            setNullableString(statement, 7, sparePart.getDescription());

            statement.setInt(8, sparePart.getPartId());

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated > 0) {
                return true;
            }

            String checkSql = "SELECT 1 FROM spare_parts WHERE part_id = ?";

            try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {

                checkStatement.setInt(1, sparePart.getPartId());

                try (ResultSet resultSet = checkStatement.executeQuery()) {
                    return resultSet.next();
                }
            }
        }
    }

    @Override
    public boolean deleteById(int partId) throws SQLException {
        String sql = "DELETE FROM spare_parts WHERE part_id = ?";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setInt(1, partId);

            int rowsDeleted = statement.executeUpdate();

            return rowsDeleted > 0;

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

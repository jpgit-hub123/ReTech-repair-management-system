package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.model.SparePart;
import edu.retech.repository.SparePartRepository;

import java.sql.*;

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

    private void setNullableString(PreparedStatement statement, int parameterIndex, String value) throws SQLException {

        if (value == null || value.isBlank()) {
            statement.setNull(parameterIndex, Types.VARCHAR);
        } else {
            statement.setString(parameterIndex, value.trim());
        }
    }
}

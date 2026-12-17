package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.model.RepairPart;
import edu.retech.repository.RepairPartRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class RepairPartRepositoryImpl implements RepairPartRepository {

    @Override
    public boolean allocateParts(int repairId, List<RepairPart> repairParts) throws SQLException {

        String repairSql = "SELECT repair_status FROM repairs WHERE repair_id = ? FOR UPDATE";

        String stockSql = " UPDATE spare_parts SET quantity = quantity - ? WHERE part_id = ? AND quantity >= ? ";

        String insertSql = "INSERT INTO repair_parts (repair_id, part_id, quantity, unit_price) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();

            connection.setAutoCommit(false);

            try {

                try (PreparedStatement repairStatement = connection.prepareStatement(repairSql)) {

                    repairStatement.setInt(1, repairId);

                    try (ResultSet resultSet = repairStatement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new SQLException("Repair record not found.");
                        }

                        String status = resultSet.getString("repair_status");

                        boolean active = "RECEIVED".equals(status) || "DIAGNOSING".equals(status)
                                || "IN_PROGRESS".equals(status);

                        if (!active) {
                            throw new SQLException(
                                    "Parts cannot be allocated to this repair."
                            );
                        }
                    }
                }

                try (PreparedStatement stockStatement = connection.prepareStatement(stockSql);
                     PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {

                    for (RepairPart repairPart : repairParts) {

                        stockStatement.setInt(1, repairPart.getQuantity());

                        stockStatement.setInt(2, repairPart.getSparePartId());

                        stockStatement.setInt(3, repairPart.getQuantity());

                        int updatedRows = stockStatement.executeUpdate();

                        if (updatedRows != 1) {
                            throw new SQLException(
                                    "Stock deduction failed for part ID: "
                                            + repairPart.getSparePartId()
                            );
                        }

                        insertStatement.setInt(1, repairId);

                        insertStatement.setInt(2, repairPart.getSparePartId());

                        insertStatement.setInt(3, repairPart.getQuantity());

                        insertStatement.setBigDecimal(4, repairPart.getUnitPrice());

                        insertStatement.executeUpdate();
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;

            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }

    }
}

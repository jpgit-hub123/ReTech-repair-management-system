package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.model.Repair;
import edu.retech.model.RepairStatusHistory;
import edu.retech.repository.RepairRepository;

import java.sql.*;

public class RepairRepositoryImpl implements RepairRepository {

    @Override
    public boolean save(Repair repair, RepairStatusHistory repairStatusHistory) throws SQLException {

        String repairSql = "INSERT INTO repairs (customer_id, technician_id, device_type, brand, model, serial_number," +
                "reported_issue, diagnosis, accessories, expected_completion_date, priority) VALUES " +
                "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String statusHistorySql = "INSERT INTO repair_status_history (repair_id, previous_status, new_status, changed_by," +
                "remarks) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()){

            connection.setAutoCommit(false);

            try {

                int repairId;

                try (PreparedStatement repairStatement = connection.prepareStatement(
                        repairSql,
                        Statement.RETURN_GENERATED_KEYS)
                ) {
                    repairStatement.setInt(1, repair.getCustomerId());
                    setNullableInteger(repairStatement, repair.getTechnicianId());
                    repairStatement.setString(3, repair.getDeviceType());
                    repairStatement.setString(4, repair.getBrand());
                    repairStatement.setString(5, repair.getModel());
                    repairStatement.setString(6, repair.getSerialNumber());
                    repairStatement.setString(7, repair.getReportedIssue());
                    repairStatement.setString(8, repair.getDiagnosis());
                    repairStatement.setString(9, repair.getAccessories());
                    if (repair.getExpectedCompletionDate() == null) {
                        repairStatement.setNull(
                                10,
                                Types.DATE
                        );
                    } else {
                        repairStatement.setDate(
                                10,
                                java.sql.Date.valueOf(repair.getExpectedCompletionDate())
                        );
                    }
                    repairStatement.setString(11, repair.getPriority().name());

                    int rowsInserted = repairStatement.executeUpdate();

                    if (rowsInserted != 1) {
                        throw new SQLException(
                                "Failed to register repair."
                        );
                    }

                    try (ResultSet generatedKeys = repairStatement.getGeneratedKeys()) {

                        if (!generatedKeys.next()) {
                            throw new SQLException(
                                    "Failed to retrieve generated Repair ID."
                            );
                        }

                        repairId = generatedKeys.getInt(1);
                    }
                }

                try (PreparedStatement repairStatusHistoryStatement = connection.prepareStatement(statusHistorySql)) {

                    repairStatusHistoryStatement.setInt(1, repairId);

                    if (repairStatusHistory.getPreviousStatus() == null) {
                        repairStatusHistoryStatement.setNull(
                                2,
                                Types.VARCHAR);
                    } else {
                        repairStatusHistoryStatement.setString(
                                2,
                                repairStatusHistory.getPreviousStatus().name());
                    }

                    repairStatusHistoryStatement.setString(3, repairStatusHistory.getNewStatus().name());

                    repairStatusHistoryStatement.setInt(4, repairStatusHistory.getChangedBy());

                    repairStatusHistoryStatement.setString(5, repairStatusHistory.getRemarks());

                    int rowsInserted = repairStatusHistoryStatement.executeUpdate();

                    if (rowsInserted != 1) {
                        throw new SQLException(
                                "Failed to save repair status history."
                        );
                    }
                }

                connection.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollBackException) {
                    e.addSuppressed(rollBackException);
                }

                throw e;
            }
        }
    }

    private void setNullableInteger(PreparedStatement repairStatement, Integer technicianId) throws SQLException {

        if (technicianId == null) {
            repairStatement.setNull(2, Types.INTEGER);
        } else {
            repairStatement.setInt(2, technicianId);
        }
    }
}

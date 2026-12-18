package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.enums.RepairPriority;
import edu.retech.enums.RepairStatus;
import edu.retech.model.Repair;
import edu.retech.model.RepairStatusHistory;
import edu.retech.repository.RepairRepository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

    @Override
    public List<Repair> findAll() throws SQLException {

        String sql = "SELECT r.repair_id, c.full_name AS customer_name, r.device_type, r.model, " +
                "u.full_name AS technician_name, r.received_date, r.expected_completion_date, " +
                "r.repair_status FROM repairs r INNER JOIN customers c ON r.customer_id = c.customer_id " +
                "LEFT JOIN users u ON r.technician_id = u.user_id";

        List<Repair> repairs = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            try (ResultSet resultSet = statement.executeQuery()){

                while (resultSet.next()) {

                    java.sql.Date expectedDate = resultSet.getDate("expected_completion_date");

                    Repair repair = new Repair(
                            resultSet.getInt("repair_id"),
                            resultSet.getString("customer_name"),
                            resultSet.getString("device_type"),
                            resultSet.getString("model"),
                            resultSet.getString("technician_name"),
                            resultSet.getTimestamp("received_date").toLocalDateTime(),
                            expectedDate == null
                                    ? null
                                    : expectedDate.toLocalDate(),
                            RepairStatus.valueOf(resultSet.getString("repair_status"))
                    );

                    repairs.add(repair);
                }

                return repairs;
            }
        }
    }

    @Override
    public List<Repair> findActiveRepairs() throws SQLException {

        String sql = "SELECT r.repair_id, c.full_name AS customer_name, r.device_type, r.model, " +
                "u.full_name AS technician_name, r.received_date, r.expected_completion_date, " +
                "r.repair_status FROM repairs r " +
                "INNER JOIN customers c ON r.customer_id = c.customer_id " +
                "LEFT JOIN users u ON r.technician_id = u.user_id " +
                "WHERE r.repair_status IN (?, ?, ?) " +
                "ORDER BY r.received_date DESC";

        List<Repair> repairs = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, RepairStatus.RECEIVED.name());
            statement.setString(2, RepairStatus.DIAGNOSING.name());
            statement.setString(3, RepairStatus.IN_PROGRESS.name());

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    java.sql.Date expectedDate = resultSet.getDate("expected_completion_date");

                    Repair repair = new Repair(
                            resultSet.getInt("repair_id"),
                            resultSet.getString("customer_name"),
                            resultSet.getString("device_type"),
                            resultSet.getString("model"),
                            resultSet.getString("technician_name"),
                            resultSet.getTimestamp("received_date").toLocalDateTime(),
                            expectedDate == null
                                    ? null
                                    : expectedDate.toLocalDate(),
                            RepairStatus.valueOf(
                                    resultSet.getString("repair_status")
                            )
                    );

                    repairs.add(repair);
                }
            }
        }

        return repairs;
    }

    @Override
    public Repair findById(int repairId) throws SQLException {

        String sql = "SELECT r.repair_id, c.full_name AS customer_name, c.phone AS customer_phone," +
                "c.email AS customer_email, c.address AS customer_address, u.full_name AS technician_name, " +
                "r.device_type, r.brand, r.model, r.serial_number, r.reported_issue, r.diagnosis, r.repair_status," +
                "r.received_date, r.accessories, r.expected_completion_date, r.priority, r.technician_id FROM repairs r " +
                "INNER JOIN customers c ON r.customer_id = c.customer_id LEFT JOIN users u ON " +
                "r.technician_id = u.user_id WHERE r.repair_id = ?";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, repairId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    Date expectedDate = resultSet.getDate("expected_completion_date");

                    LocalDate expectedCompletionDate = expectedDate == null
                            ? null
                            : expectedDate.toLocalDate();

                    return new Repair(
                            resultSet.getInt("repair_id"),
                            resultSet.getString("device_type"),
                            resultSet.getString("brand"),
                            resultSet.getString("model"),
                            resultSet.getString("serial_number"),
                            resultSet.getString("reported_issue"),
                            resultSet.getString("diagnosis"),
                            RepairStatus.valueOf(resultSet.getString("repair_status")),
                            resultSet.getTimestamp("received_date").toLocalDateTime(),
                            expectedCompletionDate,
                            resultSet.getString("accessories"),
                            RepairPriority.valueOf(resultSet.getString("priority")),
                            resultSet.getString("customer_name"),
                            resultSet.getString("customer_phone"),
                            resultSet.getString("customer_email"),
                            resultSet.getString("customer_address"),
                            resultSet.getString("technician_name"),
                            resultSet.getObject("technician_id", Integer.class)
                    );
                } else {
                    return null;
                }
            }
        }
    }

    @Override
    public int update(Repair repair) throws SQLException {

        String sql = "UPDATE repairs SET device_type = ?, brand = ?, model = ?, serial_number = ?, reported_issue =?," +
                "diagnosis = ?, accessories = ?, expected_completion_date = ?, priority = ?, technician_id = ? " +
                "WHERE repair_id = ?";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, repair.getDeviceType());
            statement.setString(2, repair.getBrand());
            statement.setString(3, repair.getModel());
            statement.setString(4, repair.getSerialNumber());
            statement.setString(5, repair.getReportedIssue());
            statement.setString(6, repair.getDiagnosis());
            statement.setString(7, repair.getAccessories());
            if (repair.getExpectedCompletionDate() != null) {
                statement.setDate(
                        8,
                        java.sql.Date.valueOf(repair.getExpectedCompletionDate())
                );
            } else {
                statement.setNull(8, Types.DATE);
            }
            statement.setString(9, repair.getPriority().name());
            if (repair.getTechnicianId() != null) {
                statement.setInt(10, repair.getTechnicianId());
            } else {
                statement.setNull(10, Types.INTEGER);
            }
            statement.setInt(11, repair.getRepairId());

            return statement.executeUpdate();
        }
    }

    @Override
    public List<Repair> findReadyForCollection() throws SQLException {

        String sql = "SELECT r.repair_id, c.full_name AS customer_name, r.device_type, r.brand, r.model " +
                "FROM repairs r " +
                "INNER JOIN customers c ON r.customer_id = c.customer_id " +
                "WHERE r.repair_status = ? " +
                "ORDER BY received_date DESC";

        List<Repair> repairs = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, RepairStatus.READY_FOR_COLLECTION.name());

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Repair repair = new Repair();

                    repair.setRepairId(resultSet.getInt("repair_id"));
                    repair.setCustomerName(resultSet.getString("customer_name"));
                    repair.setDeviceType(resultSet.getString("device_type"));
                    repair.setBrand(resultSet.getString("brand"));
                    repair.setModel(resultSet.getString("model"));

                    repairs.add(repair);
                }
            }
        }

        return repairs;
    }

    private void setNullableInteger(PreparedStatement repairStatement, Integer technicianId) throws SQLException {

        if (technicianId == null) {
            repairStatement.setNull(2, Types.INTEGER);
        } else {
            repairStatement.setInt(2, technicianId);
        }
    }
}

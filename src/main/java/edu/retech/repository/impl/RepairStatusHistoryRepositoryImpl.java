package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.enums.RepairStatus;
import edu.retech.model.RepairStatusHistory;
import edu.retech.repository.RepairStatusHistoryRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RepairStatusHistoryRepositoryImpl implements RepairStatusHistoryRepository {

    @Override
    public List<RepairStatusHistory> findAllHistoryByRepairId(int repairId) throws SQLException {

        String sql = "SELECT h.previous_status, h.new_status, u.full_name AS changed_user, h.changed_at FROM " +
                    "repair_status_history h INNER JOIN users u ON h.changed_by = u.user_id WHERE h.repair_id = ? " +
                "ORDER BY h.changed_at ASC, h.history_id ";

        List<RepairStatusHistory> repairStatusHistoryList = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, repairId);

            try (ResultSet historyList = statement.executeQuery()) {

                while (historyList.next()) {

                    String previousStatusValue = historyList.getString("previous_status");

                    RepairStatus previousStatus = previousStatusValue == null
                            ? null
                            : RepairStatus.valueOf(previousStatusValue);

                    RepairStatusHistory repairStatusHistory = new RepairStatusHistory(
                            previousStatus,
                            RepairStatus.valueOf(historyList.getString("new_status")),
                            historyList.getString("changed_user"),
                            historyList.getTimestamp("changed_at").toLocalDateTime()
                    );

                    repairStatusHistoryList.add(repairStatusHistory);
                }
            }

            return repairStatusHistoryList;

        }

    }

    @Override
    public int updateStatusById(RepairStatusHistory repairStatusHistory) throws SQLException {

        String repairSql = "UPDATE repairs SET repair_status = ? WHERE repair_id = ?";

        String historySql = "INSERT INTO repair_status_history (repair_id, previous_status, new_status," +
                "changed_by, remarks) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement repairStatement = connection.prepareStatement(repairSql)) {

                repairStatement.setString(1, repairStatusHistory.getNewStatus().name());
                repairStatement.setInt(2, repairStatusHistory.getRepairId());

                int rowsUpdated = repairStatement.executeUpdate();

                if (rowsUpdated != 1) {
                    throw new SQLException(
                            "Failed to update repair."
                    );
                }

                try (PreparedStatement historyStatement = connection.prepareStatement(historySql)) {

                    historyStatement.setInt(1, repairStatusHistory.getRepairId());
                    historyStatement.setString(2, repairStatusHistory.getPreviousStatus().name());
                    historyStatement.setString(3, repairStatusHistory.getNewStatus().name());
                    historyStatement.setInt(4, repairStatusHistory.getChangedBy());
                    historyStatement.setString(5, repairStatusHistory.getRemarks());

                    int rowsInserted = historyStatement.executeUpdate();

                    if (rowsInserted != 1) {
                        throw new SQLException(
                                "Failed to save repair status history."
                        );
                    }
                }

                connection.commit();

                return 1;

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
}

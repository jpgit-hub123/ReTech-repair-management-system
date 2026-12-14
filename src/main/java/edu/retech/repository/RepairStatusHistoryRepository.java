package edu.retech.repository;

import edu.retech.model.RepairStatusHistory;

import java.sql.SQLException;
import java.util.List;

public interface RepairStatusHistoryRepository {

    List<RepairStatusHistory> findAllHistoryByRepairId(int repairId) throws SQLException;

    int updateStatusById(RepairStatusHistory repairStatusHistory) throws SQLException;
}

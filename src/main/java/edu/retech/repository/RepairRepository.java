package edu.retech.repository;

import edu.retech.model.Repair;
import edu.retech.model.RepairStatusHistory;

import java.sql.SQLException;
import java.util.List;

public interface RepairRepository {

    boolean save(Repair repair, RepairStatusHistory repairStatusHistory) throws SQLException;

    List<Repair> findAll() throws SQLException;

    List<Repair> findActiveRepairs() throws SQLException;

    Repair findById(int repairId) throws SQLException;

    int update(Repair repair) throws SQLException;

    List<Repair> findReadyForCollection() throws SQLException;
}

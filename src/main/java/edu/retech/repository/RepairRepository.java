package edu.retech.repository;

import edu.retech.model.Repair;
import edu.retech.model.RepairStatusHistory;

import java.sql.SQLException;

public interface RepairRepository {

    boolean save(Repair repair, RepairStatusHistory repairStatusHistory) throws SQLException;
}

package edu.retech.repository;

import edu.retech.model.RepairPart;

import java.sql.SQLException;
import java.util.List;

public interface RepairPartRepository {

    boolean allocateParts(int repairId, List<RepairPart> repairParts) throws SQLException;
}

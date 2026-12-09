package edu.retech.service;

import edu.retech.model.dto.RepairDTO;

import java.sql.SQLException;

public interface RepairService {

    boolean registerRepair(RepairDTO repairDTO, int changedBy) throws SQLException;
}

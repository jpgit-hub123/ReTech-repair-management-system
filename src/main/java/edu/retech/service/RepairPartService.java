package edu.retech.service;

import edu.retech.model.dto.RepairPartAllocationItemDTO;

import java.sql.SQLException;
import java.util.List;

public interface RepairPartService {

    boolean allocateParts(int repairId, List<RepairPartAllocationItemDTO> allocationItems) throws SQLException;
}

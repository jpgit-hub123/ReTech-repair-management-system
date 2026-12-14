package edu.retech.service;

import edu.retech.model.dto.RepairStatusHistoryDTO;
import edu.retech.model.dto.UpdateRepairStatusDTO;

import java.sql.SQLException;
import java.util.List;

public interface RepairStatusHistoryService {

    List<RepairStatusHistoryDTO> findAllHistoryByRepairId(int repairId) throws SQLException;

    int updateRepairStatus(UpdateRepairStatusDTO updateDTO) throws SQLException;
}

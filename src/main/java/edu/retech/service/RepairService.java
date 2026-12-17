package edu.retech.service;

import edu.retech.model.dto.RepairDTO;
import edu.retech.model.dto.RepairDetailsDTO;
import edu.retech.model.dto.RepairListDTO;
import edu.retech.model.dto.UpdateRepairDTO;

import java.sql.SQLException;
import java.util.List;

public interface RepairService {

    boolean registerRepair(RepairDTO repairDTO, int changedBy) throws SQLException;

    List<RepairListDTO> findAllRepairs() throws SQLException;

    List<RepairListDTO> findActiveRepairs() throws SQLException;

    RepairDetailsDTO findRepairById(int repairId) throws SQLException;

    boolean updateRepair(UpdateRepairDTO updateRepairDTO);
}

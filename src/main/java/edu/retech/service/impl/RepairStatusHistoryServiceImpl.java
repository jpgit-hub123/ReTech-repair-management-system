package edu.retech.service.impl;

import edu.retech.mapper.RepairStatusHistoryMapper;
import edu.retech.model.RepairStatusHistory;
import edu.retech.model.dto.RepairStatusHistoryDTO;
import edu.retech.repository.RepairStatusHistoryRepository;
import edu.retech.repository.impl.RepairStatusHistoryRepositoryImpl;
import edu.retech.service.RepairStatusHistoryService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RepairStatusHistoryServiceImpl implements RepairStatusHistoryService {

    private final RepairStatusHistoryRepository repository = new RepairStatusHistoryRepositoryImpl();

    @Override
    public List<RepairStatusHistoryDTO> findAllHistoryByRepairId(int repairId) throws SQLException {

        List<RepairStatusHistory> allHistoryByRepairId = repository.findAllHistoryByRepairId(repairId);

        List<RepairStatusHistoryDTO> repairStatusHistoryDTOs = new ArrayList<>();

        for (RepairStatusHistory repairStatusHistory : allHistoryByRepairId) {

            repairStatusHistoryDTOs.add(RepairStatusHistoryMapper.toDTO(repairStatusHistory));
        }

        return repairStatusHistoryDTOs;
    }
}

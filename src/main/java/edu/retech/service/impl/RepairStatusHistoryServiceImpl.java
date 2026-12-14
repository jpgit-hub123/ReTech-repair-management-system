package edu.retech.service.impl;

import edu.retech.enums.RepairStatus;
import edu.retech.mapper.RepairStatusHistoryMapper;
import edu.retech.model.Repair;
import edu.retech.model.RepairStatusHistory;
import edu.retech.model.dto.RepairStatusHistoryDTO;
import edu.retech.model.dto.UpdateRepairStatusDTO;
import edu.retech.repository.RepairRepository;
import edu.retech.repository.RepairStatusHistoryRepository;
import edu.retech.repository.impl.RepairRepositoryImpl;
import edu.retech.repository.impl.RepairStatusHistoryRepositoryImpl;
import edu.retech.service.RepairStatusHistoryService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RepairStatusHistoryServiceImpl implements RepairStatusHistoryService {

    private final RepairStatusHistoryRepository repository = new RepairStatusHistoryRepositoryImpl();

    private final RepairRepository repairRepository = new RepairRepositoryImpl();

    @Override
    public List<RepairStatusHistoryDTO> findAllHistoryByRepairId(int repairId) throws SQLException {

        List<RepairStatusHistory> allHistoryByRepairId = repository.findAllHistoryByRepairId(repairId);

        List<RepairStatusHistoryDTO> repairStatusHistoryDTOs = new ArrayList<>();

        for (RepairStatusHistory repairStatusHistory : allHistoryByRepairId) {

            repairStatusHistoryDTOs.add(RepairStatusHistoryMapper.toDTO(repairStatusHistory));
        }

        return repairStatusHistoryDTOs;
    }

    @Override
    public int updateRepairStatus(UpdateRepairStatusDTO updateDTO) throws SQLException {

        if (updateDTO == null) {
            throw new IllegalArgumentException(
                    "Repair details are required.."
            );
        }

        if (updateDTO.getRepairId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid Repair ID."
            );
        }

        if (updateDTO.getNewStatus() == null) {
            throw new IllegalArgumentException(
                    "Please select a new repair status."
            );
        }

        if (updateDTO.getChangedBy() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid User ID."
            );
        }

        Repair repair = repairRepository.findById(updateDTO.getRepairId());

        if (repair == null) {
            return 0;
        }

        final UpdateRepairStatusDTO finalizedDTO = getUpdateRepairStatusDTO(updateDTO, repair);

        return repository.updateStatusById(RepairStatusHistoryMapper.toModel(finalizedDTO));
    }

    private UpdateRepairStatusDTO getUpdateRepairStatusDTO(UpdateRepairStatusDTO updateDTO, Repair repair) {
        if (repair.getRepairStatus() == null) {
            throw new IllegalArgumentException(
                    "Current repair status is invalid."
            );
        }

        RepairStatus previousStatus = repair.getRepairStatus();
        RepairStatus newStatus = updateDTO.getNewStatus();

        if (!isValidStatusTransition(previousStatus, newStatus)) {
            throw new IllegalArgumentException(
                    "Cannot change repair status from " + previousStatus + " to "  + newStatus + "."
            );
        }

        String remark = updateDTO.getRemarks();

        if (remark != null) {
            remark = remark.trim();
            if (remark.isBlank()) {
                remark = null;
            }
        }

        return new UpdateRepairStatusDTO(
                updateDTO.getRepairId(),
                previousStatus,
                updateDTO.getNewStatus(),
                updateDTO.getChangedBy(),
                remark
        );

    }

    private boolean isValidStatusTransition(RepairStatus previousStatus, RepairStatus newStatus) {

        return switch (previousStatus) {

            case RECEIVED -> newStatus == RepairStatus.DIAGNOSING || newStatus == RepairStatus.CANCELLED;

            case DIAGNOSING -> newStatus == RepairStatus.IN_PROGRESS || newStatus == RepairStatus.CANCELLED;

            case IN_PROGRESS -> newStatus == RepairStatus.READY_FOR_COLLECTION || newStatus == RepairStatus.CANCELLED;

            case READY_FOR_COLLECTION -> newStatus == RepairStatus.COLLECTED || newStatus == RepairStatus.CANCELLED;

            case COLLECTED, CANCELLED -> false;
        };
    }


}

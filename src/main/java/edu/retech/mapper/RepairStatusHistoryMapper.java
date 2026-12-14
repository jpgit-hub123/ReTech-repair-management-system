package edu.retech.mapper;

import edu.retech.model.RepairStatusHistory;
import edu.retech.model.dto.RepairStatusHistoryDTO;
import edu.retech.model.dto.UpdateRepairStatusDTO;

public class RepairStatusHistoryMapper {

    public static RepairStatusHistoryDTO toDTO(RepairStatusHistory repairStatusHistory) {

        if (repairStatusHistory == null) {
            throw new IllegalArgumentException(
                    "Repair Status History cannot be null."
            );
        }

        return new RepairStatusHistoryDTO(
                repairStatusHistory.getPreviousStatus(),
                repairStatusHistory.getNewStatus(),
                repairStatusHistory.getChangedUser(),
                repairStatusHistory.getChangedAt()
        );
    }

    public static RepairStatusHistory toModel(UpdateRepairStatusDTO repairStatusDTO) {

        if (repairStatusDTO == null) {
            throw new IllegalArgumentException(
                    "Repair Status information cannot be null."
            );
        }

        return new RepairStatusHistory(
                repairStatusDTO.getRepairId(),
                repairStatusDTO.getPreviousStatus(),
                repairStatusDTO.getNewStatus(),
                repairStatusDTO.getChangedBy(),
                repairStatusDTO.getRemarks()
        );
    }

}

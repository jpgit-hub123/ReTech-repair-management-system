package edu.retech.mapper;

import edu.retech.model.RepairStatusHistory;
import edu.retech.model.dto.RepairStatusHistoryDTO;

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

}

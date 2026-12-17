package edu.retech.mapper;

import edu.retech.model.RepairPart;
import edu.retech.model.dto.RepairPartAllocationItemDTO;

public class RepairPartMapper {

    public static RepairPart toModel(int repairId, RepairPartAllocationItemDTO allocationItem) {

        return new RepairPart(
                repairId,
                allocationItem.getPartId(),
                allocationItem.getRequestedQuantity(),
                allocationItem.getUnitPrice()
        );
    }
}

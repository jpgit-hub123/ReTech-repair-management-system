package edu.retech.service.impl;

import edu.retech.enums.RepairStatus;
import edu.retech.mapper.RepairPartMapper;
import edu.retech.model.Repair;
import edu.retech.model.RepairPart;
import edu.retech.model.dto.RepairPartAllocationItemDTO;
import edu.retech.repository.RepairPartRepository;
import edu.retech.repository.RepairRepository;
import edu.retech.repository.impl.RepairPartRepositoryImpl;
import edu.retech.repository.impl.RepairRepositoryImpl;
import edu.retech.service.RepairPartService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

public class RepairPartServiceImpl implements RepairPartService {

    private final RepairPartRepository repairPartRepository = new RepairPartRepositoryImpl();

    private final RepairRepository repairRepository = new RepairRepositoryImpl();

    private static final Set<RepairStatus> ACTIVE_STATUSES = EnumSet.of(
                    RepairStatus.RECEIVED,
                    RepairStatus.DIAGNOSING,
                    RepairStatus.IN_PROGRESS
            );

    @Override
    public boolean allocateParts(int repairId, List<RepairPartAllocationItemDTO> allocationItems) throws SQLException {

        validateAllocationRequest(repairId, allocationItems);

        Repair repair = repairRepository.findById(repairId);

        if (repair == null) {
            throw new IllegalArgumentException(
                    "Selected repair does not exist."
            );
        }

        if (!ACTIVE_STATUSES.contains(repair.getRepairStatus())) {
            throw new IllegalArgumentException(
                    "Parts cannot be allocated to this repair."
            );
        }

        List<RepairPart> repairParts = new ArrayList<>();

        for (RepairPartAllocationItemDTO itemDTO : allocationItems) {

            repairParts.add(RepairPartMapper.toModel(repairId, itemDTO));
        }

        return repairPartRepository.allocateParts(repairId, repairParts);
    }

    private void validateAllocationRequest(int repairId, List<RepairPartAllocationItemDTO> allocationItems) {

        if (repairId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid repair ID."
            );
        }

        if (allocationItems == null || allocationItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please add at least one spare part."
            );
        }

        Set<Integer> allocatedPartIds = new HashSet<>();

        for (RepairPartAllocationItemDTO item : allocationItems) {

            if (item == null) {
                throw new IllegalArgumentException(
                        "Invalid allocation item."
                );
            }

            if (item.getPartId() <= 0) {
                throw new IllegalArgumentException(
                        "Invalid spare part ID."
                );
            }

            if (!allocatedPartIds.add(item.getPartId())) {
                throw new IllegalArgumentException(
                        "Duplicate spare parts found in allocation."
                );
            }

            int requestedQuantity = item.getRequestedQuantity();

            if (requestedQuantity <= 0) {
                throw new IllegalArgumentException(
                        "Requested quantity must be greater than zero."
                );
            }

            if (requestedQuantity > item.getAvailableStock()) {
                throw new IllegalArgumentException(
                        "Requested quantity exceeds available stock for "
                                + item.getPartName() + "."
                );
            }

            BigDecimal unitPrice = item.getUnitPrice();

            if (unitPrice == null || unitPrice.signum() < 0) {
                throw new IllegalArgumentException(
                        "Invalid unit price for " + item.getPartName() + "."
                );
            }
        }

    }


}

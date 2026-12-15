package edu.retech.mapper;

import edu.retech.model.Repair;
import edu.retech.model.dto.RepairDTO;
import edu.retech.model.dto.RepairDetailsDTO;
import edu.retech.model.dto.RepairListDTO;

public class RepairMapper {

    public static RepairDTO toDTO(Repair repair) {

        if (repair == null) {
            throw new IllegalArgumentException(
                    "Repair model cannot be null."
            );
        }

        return new RepairDTO(
                repair.getRepairId(),
                repair.getCustomerId(),
                repair.getTechnicianId(),
                repair.getDeviceType(),
                repair.getBrand(),
                repair.getModel(),
                repair.getSerialNumber(),
                repair.getReportedIssue(),
                repair.getDiagnosis(),
                repair.getRepairStatus(),
                repair.getReceivedDate(),
                repair.getCompletedDate(),
                repair.getAccessories(),
                repair.getExpectedCompletionDate(),
                repair.getPriority()
        );
    }

    public static RepairDetailsDTO toDetailsDTO(Repair repair) {

        if (repair == null) {
            throw new IllegalArgumentException(
                    "Repair model cannot be null."
            );
        }

        return new RepairDetailsDTO (
                repair.getRepairId(),
                repair.getDeviceType(),
                repair.getBrand(),
                repair.getPriority(),
                repair.getModel(),
                repair.getSerialNumber(),
                repair.getReportedIssue(),
                repair.getDiagnosis(),
                repair.getRepairStatus(),
                repair.getReceivedDate(),
                repair.getExpectedCompletionDate(),
                repair.getAccessories(),
                repair.getCustomerName(),
                repair.getCustomerPhone(),
                repair.getCustomerEmail(),
                repair.getCustomerAddress(),
                repair.getTechnicianName(),
                repair.getTechnicianId()
        );

    }

    public static RepairListDTO toListDTO(Repair repair) {

        if (repair == null) {
            throw new IllegalArgumentException(
                    "Repair model cannot be null."
            );
        }

        return new RepairListDTO(
                repair.getRepairId(),
                repair.getCustomerName(),
                repair.getDeviceType(),
                repair.getModel(),
                repair.getTechnicianName(),
                repair.getReceivedDate(),
                repair.getExpectedCompletionDate(),
                repair.getRepairStatus()
        );

    }

    public static Repair toModelForSave(RepairDTO repairDTO) {

        if (repairDTO == null) {
            throw new IllegalArgumentException(
                    "Repair information cannot be null."
            );
        }

        return new Repair(
                repairDTO.getCustomerId(),
                repairDTO.getTechnicianId(),
                repairDTO.getDeviceType(),
                repairDTO.getBrand(),
                repairDTO.getModel(),
                repairDTO.getSerialNumber(),
                repairDTO.getReportedIssue(),
                repairDTO.getDiagnosis(),
                repairDTO.getAccessories(),
                repairDTO.getExpectedCompletionDate(),
                repairDTO.getPriority()
        );
    }
}

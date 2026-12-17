package edu.retech.service.impl;

import edu.retech.enums.RepairPriority;
import edu.retech.enums.RepairStatus;
import edu.retech.mapper.RepairMapper;
import edu.retech.model.Repair;
import edu.retech.model.RepairStatusHistory;
import edu.retech.model.dto.RepairDTO;
import edu.retech.model.dto.RepairDetailsDTO;
import edu.retech.model.dto.RepairListDTO;
import edu.retech.model.dto.UpdateRepairDTO;
import edu.retech.repository.RepairRepository;
import edu.retech.repository.impl.RepairRepositoryImpl;
import edu.retech.service.RepairService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RepairServiceImpl implements RepairService {

    private final RepairRepository repairRepository = new RepairRepositoryImpl();

    @Override
    public boolean registerRepair(RepairDTO repairDTO, int changedBy) throws SQLException {

        validateIDs(repairDTO, changedBy);

        validateDates(repairDTO.getExpectedCompletionDate());

        validatePriority(repairDTO.getPriority());

        RepairDTO normalizedDTO = new RepairDTO(
                repairDTO.getCustomerId(),
                repairDTO.getTechnicianId(),
                normalizeRequired(repairDTO.getDeviceType(), "Device type"),
                normalizeRequired(repairDTO.getBrand(), "Brand"),
                normalizeOptional(repairDTO.getModel(), "Model"),
                normalizeOptional(repairDTO.getSerialNumber(), "Serial number"),
                normalizeRequired(repairDTO.getReportedIssue()),
                normalizeOptional(repairDTO.getDiagnosis()),
                normalizeOptional(repairDTO.getAccessories()),
                repairDTO.getExpectedCompletionDate(),
                repairDTO.getPriority()
        );

        RepairStatusHistory repairStatusHistory = new RepairStatusHistory(
                null,
                RepairStatus.RECEIVED,
                changedBy,
                "Repair registered"
        );

        return repairRepository.save(RepairMapper.toModelForSave(normalizedDTO), repairStatusHistory);
    }

    @Override
    public List<RepairListDTO> findAllRepairs() throws SQLException {

        List<Repair> repairs = repairRepository.findAll();

        List<RepairListDTO> repairListDTOs = new ArrayList<>();

        for (Repair repair : repairs) {
            repairListDTOs.add(RepairMapper.toListDTO(repair));
        }

        return repairListDTOs;

    }

    @Override
    public List<RepairListDTO> findActiveRepairs() throws SQLException {

        List<Repair> repairs = repairRepository.findActiveRepairs();

        List<RepairListDTO> repairListDTOs = new ArrayList<>();

        for (Repair repair : repairs) {

            repairListDTOs.add(RepairMapper.toListDTO(repair));
        }

        return repairListDTOs;
    }

    @Override
    public RepairDetailsDTO findRepairById(int repairId) throws SQLException {

        Repair repair = repairRepository.findById(repairId);

        if (repair != null) {
            return RepairMapper.toDetailsDTO(repair);
        }

        return null;

    }

    @Override
    public boolean updateRepair(UpdateRepairDTO updateRepairDTO) {

        if (updateRepairDTO == null) {
            throw new IllegalArgumentException(
                    "UpdateRepairDTO cannot be null."
            );
        }

        if (updateRepairDTO.getRepairId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid repair ID."
            );
        }

        if (updateRepairDTO.getDeviceType() == null || updateRepairDTO.getDeviceType().isBlank()) {
            throw new IllegalArgumentException(
                    "Device type is required."
            );
        }

        if (updateRepairDTO.getBrand() == null || updateRepairDTO.getBrand().isBlank()) {
            throw new IllegalArgumentException(
                    "Brand is required."
            );
        }

        if (updateRepairDTO.getReportedIssue() == null || updateRepairDTO.getReportedIssue().isBlank()) {
            throw new IllegalArgumentException(
                    "Reported issue is required."
            );
        }

        if (updateRepairDTO.getPriority() == null) {
            throw new IllegalArgumentException(
                    "Repair priority is required."
            );
        }

        try {
            Repair existRepair = repairRepository.findById(updateRepairDTO.getRepairId());

            if (existRepair == null) {
                return false;
            }

            RepairMapper.applyUpdate(updateRepairDTO, existRepair);

            int rowsUpdated = repairRepository.update(existRepair);

            if (rowsUpdated > 1) {
                throw new IllegalStateException(
                        "Unexpected number of updated repair records."
                );
            }

            if (rowsUpdated == 0) {

                Repair repair = repairRepository.findById(updateRepairDTO.getRepairId());
                return repair != null;
            }

            return true;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Failed to update Repair with ID: " + updateRepairDTO.getRepairId(),
                    e
            );
        }
    }

    private void validateIDs(RepairDTO repairDTO, int changedBy) {

        if (repairDTO == null) {
            throw new IllegalArgumentException(
                    "Repair information cannot be null."
            );
        }

        if (repairDTO.getCustomerId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        if (repairDTO.getTechnicianId() != null && repairDTO.getTechnicianId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid technician ID."
            );
        }

        if (changedBy <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }
    }

    private void validateDates(LocalDate expectedCompletionDate) {

        if (expectedCompletionDate != null && expectedCompletionDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Expected completion date cannot be before today."
            );
        }

    }

    private void validatePriority(RepairPriority repairPriority) {

        if (repairPriority == null) {
            throw new IllegalArgumentException(
                    "Repair priority is required."
            );
        }

    }

    private String normalizeRequired(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        String normalizedValue = value.strip();

        if (normalizedValue.length() > 50) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed " + 50 + " characters."
            );
        }

        return normalizedValue;
    }

    private String normalizeRequired(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Reported issue is required."
            );
        }

        return value.strip();

    }

    private String normalizeOptional(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            return null;
        }

        String normalizedValue = value.strip();

        if (normalizedValue.length() > 100) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed " + 100 + " characters."
            );
        }

        return normalizedValue;
    }

    private String normalizeOptional(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.strip();

    }

}

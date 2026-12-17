package edu.retech.service.impl;

import edu.retech.mapper.SparePartMapper;
import edu.retech.model.SparePart;
import edu.retech.model.dto.SparePartDTO;
import edu.retech.repository.SparePartRepository;
import edu.retech.repository.impl.SparePartRepositoryImpl;
import edu.retech.service.SparePartService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SparePartServiceImpl implements SparePartService {

    private final SparePartRepository sparePartRepository = new SparePartRepositoryImpl();

    @Override
    public boolean saveSparePart(SparePartDTO sparePartDTO) throws SQLException {

        if (sparePartDTO == null) {
            throw new IllegalArgumentException("Spare part information is required.");
        }

        String partName = normalize(sparePartDTO.getPartName());
        String category = normalize(sparePartDTO.getCategory());
        String brand = normalize(sparePartDTO.getBrand());
        BigDecimal unitPrice = sparePartDTO.getUnitPrice();
        Integer quantity = sparePartDTO.getQuantity();
        Integer reorderLevel = sparePartDTO.getReorderLevel();
        String description = normalize(sparePartDTO.getDescription());

        validatePartName(partName);
        validateCategory(category);
        validateBrand(brand);
        validateUnitPrice(unitPrice);
        validateQuantity(quantity);
        validateReorderLevel(reorderLevel);

        SparePartDTO normalizedDTO = new SparePartDTO(
                partName,
                category,
                brand,
                unitPrice,
                quantity,
                reorderLevel,
                description
        );

        return sparePartRepository.save(SparePartMapper.toModelForSave(normalizedDTO));

    }

    @Override
    public List<SparePartDTO> findAllSpareParts() throws SQLException {

        List<SparePart> spareParts = sparePartRepository.findAll();

        List<SparePartDTO> sparePartDTOs = new ArrayList<>();

        for (SparePart sparePart : spareParts) {
            sparePartDTOs.add(SparePartMapper.toDTO(sparePart));
        }

        return sparePartDTOs;
    }

    @Override
    public List<SparePartDTO> findAvailableSpareParts() throws SQLException {

        List<SparePart> spareParts = sparePartRepository.findAvailable();

        List<SparePartDTO> sparePartDTOs = new ArrayList<>();

        for (SparePart sparePart : spareParts) {
            sparePartDTOs.add(SparePartMapper.toDTO(sparePart));
        }

        return sparePartDTOs;
    }

    @Override
    public void updateSparePart(SparePartDTO sparePartDTO) throws SQLException {
        if (sparePartDTO == null) {
            throw new IllegalArgumentException(
                    "Spare part information is required."
            );
        }
        if (sparePartDTO.getPartId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid Spare part ID."
            );
        }
        String partName = normalize(sparePartDTO.getPartName());
        String category = normalize(sparePartDTO.getCategory());
        String brand = normalize(sparePartDTO.getBrand());
        String description = normalize(sparePartDTO.getDescription());
        BigDecimal unitPrice = sparePartDTO.getUnitPrice();
        Integer quantity = sparePartDTO.getQuantity();
        Integer reorderLevel = sparePartDTO.getReorderLevel();

        validatePartName(partName);
        validateCategory(category);
        validateBrand(brand);
        validateUnitPrice(unitPrice);
        validateQuantity(quantity);
        validateReorderLevel(reorderLevel);

        SparePartDTO normalizedDTO = new SparePartDTO(
                sparePartDTO.getPartId(),
                partName,
                category,
                brand,
                unitPrice,
                quantity,
                reorderLevel,
                description,
                sparePartDTO.getCreatedAt()
        );

        sparePartRepository.update(SparePartMapper.toModelForUpdate(normalizedDTO));
    }

    @Override
    public boolean deleteSparePart(int partId) throws SQLException {
        if (partId <= 0) {
            throw new IllegalArgumentException("Invalid spare part ID.");
        }
        try {
            return sparePartRepository.deleteById(partId);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new IllegalStateException(
                        "This spare part cannot be deleted because it is already associated with a repair.",
                        e
                );
            }
            throw e;
        }
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }

    private void validateUnitPrice(BigDecimal unitPrice) {

        if (unitPrice == null) {
            throw new IllegalArgumentException(
                    "Unit price is required."
            );
        }

        if (unitPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Unit price cannot be negative."
            );
        }

        if (unitPrice.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "Unit price exceeds the maximum allowed value."
            );
        }

        if (unitPrice.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Unit price can have a maximum of 2 decimal places."
            );
        }

    }

    private void validateQuantity(Integer quantity) {

        if (quantity == null) {
            throw new IllegalArgumentException(
                    "Quantity is required."
            );
        }

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative."
            );
        }
    }

    private void validateReorderLevel(Integer reorderLevel) {

        if (reorderLevel == null) {
            throw new IllegalArgumentException(
                    "Reorder level is required."
            );
        }

        if (reorderLevel < 0) {
            throw new IllegalArgumentException(
                    "Reorder level cannot be negative."
            );
        }
    }

    private void validatePartName(String partName) {
        if (partName == null) {
            throw new IllegalArgumentException("Spart part name is required.");
        }

        if (partName.length() > 100) {
            throw new IllegalArgumentException("Spare part name cannot exceed 100 characters.");
        }

    }

    private void validateCategory(String partCategory) {
        if (partCategory == null) {
            throw new IllegalArgumentException("Spart part category is required.");
        }

        if (partCategory.length() > 50) {
            throw new IllegalArgumentException("Spare part category cannot exceed 50 characters.");
        }

    }

    private void validateBrand(String brand) {
        if (brand != null && brand.length() > 50) {
            throw new IllegalArgumentException(
                    "Brand cannot exceed 50 characters."
            );
        }
    }


}

package edu.retech.mapper;

import edu.retech.model.SparePart;
import edu.retech.model.dto.SparePartDTO;

public class SparePartMapper {

    private SparePartMapper() {
    }

    // DTO -> Model (New Spare Part)
    public static SparePart toModelForSave(SparePartDTO dto) {

        if (dto == null) {
            return null;
        }

        return new SparePart(
                dto.getPartName(),
                dto.getCategory(),
                dto.getBrand(),
                dto.getUnitPrice(),
                dto.getQuantity(),
                dto.getReorderLevel(),
                dto.getDescription()
        );
    }

    // DTO -> Model (Existing Spare Part)
    public static SparePart toModelForUpdate(SparePartDTO dto) {

        if (dto == null) {
            return null;
        }

        return new SparePart(
                dto.getPartId(),
                dto.getPartName(),
                dto.getCategory(),
                dto.getBrand(),
                dto.getUnitPrice(),
                dto.getQuantity(),
                dto.getReorderLevel(),
                dto.getDescription(),
                dto.getCreatedAt()
        );
    }

    // Model -> DTO
    public static SparePartDTO toDTO(SparePart sparePart) {

        if (sparePart == null) {
            return null;
        }

        return new SparePartDTO(
                sparePart.getPartId(),
                sparePart.getPartName(),
                sparePart.getCategory(),
                sparePart.getBrand(),
                sparePart.getUnitPrice(),
                sparePart.getQuantity(),
                sparePart.getReorderLevel(),
                sparePart.getDescription(),
                sparePart.getCreatedAt()
        );
    }
}

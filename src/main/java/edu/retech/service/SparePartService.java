package edu.retech.service;

import edu.retech.model.dto.SparePartDTO;

import java.sql.SQLException;
import java.util.List;

public interface SparePartService {

    boolean saveSparePart(SparePartDTO sparePartDTO) throws SQLException;

    List<SparePartDTO> findAllSpareParts() throws SQLException;

    boolean updateSparePart(SparePartDTO sparePartDTO) throws SQLException;
}

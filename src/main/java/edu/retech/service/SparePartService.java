package edu.retech.service;

import edu.retech.model.dto.SparePartDTO;

import java.sql.SQLException;

public interface SparePartService {

    boolean saveSparePart(SparePartDTO sparePartDTO) throws SQLException;
}

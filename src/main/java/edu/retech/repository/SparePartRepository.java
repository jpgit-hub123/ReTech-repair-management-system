package edu.retech.repository;

import edu.retech.model.SparePart;

import java.sql.SQLException;

public interface SparePartRepository {

    boolean save(SparePart sparePart) throws SQLException;
}

package edu.retech.repository;

import edu.retech.model.SparePart;

import java.sql.SQLException;
import java.util.List;

public interface SparePartRepository {

    boolean save(SparePart sparePart) throws SQLException;

    List<SparePart> findAll() throws SQLException;

    List<SparePart> findAvailable() throws SQLException;

    boolean update(SparePart sparePart) throws SQLException;

    boolean deleteById(int partId) throws SQLException;
}

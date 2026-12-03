package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.enums.RoleName;
import edu.retech.model.Role;
import edu.retech.repository.RoleRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class RoleRepositoryImpl implements RoleRepository {

    @Override
    public Optional<Role> findById(int roleId) {

        String sqlQuery = "SELECT * FROM roles WHERE role_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlQuery)) {

            statement.setInt(1,roleId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(
                            new Role(
                                    resultSet.getInt("role_id"),
                                    RoleName.valueOf(resultSet.getString("role_name")),
                                    resultSet.getString("description")
                            )
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding Role by roleId", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Role> findByRoleName(RoleName roleName) {

        String sqlQuery = "SELECT * FROM roles WHERE role_name = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlQuery)) {

            statement.setString(1,roleName.toString());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(
                            new Role(
                                    resultSet.getInt("role_id"),
                                    RoleName.valueOf(resultSet.getString("role_name")),
                                    resultSet.getString("description")
                            )
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding Role by roleName", e);
        }
        return Optional.empty();
    }
}

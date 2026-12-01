package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.model.User;
import edu.retech.repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository {

    @Override
    public Optional<User> findByUsername(String username) {

        String sqlQuery = "SELECT * FROM users WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlQuery)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return Optional.of(
                            new User(
                                    resultSet.getInt("user_id"),
                                    resultSet.getInt("role_id"),
                                    resultSet.getString("full_name"),
                                    resultSet.getString("username"),
                                    resultSet.getString("email"),
                                    resultSet.getString("password_hash"),
                                    resultSet.getBoolean("is_active"),
                                    resultSet.getTimestamp("created_at").toLocalDateTime()
                            )
                    );

                }

            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by username", e);
        }
        return Optional.empty();
    }
}

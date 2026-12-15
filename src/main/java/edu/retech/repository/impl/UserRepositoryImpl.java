package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.enums.RoleName;
import edu.retech.model.User;
import edu.retech.repository.UserRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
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

    @Override
    public Optional<User> findById(int userId) {

        String sql = "SELECT user_id, role_id, full_name, username, email, password_hash, is_active, created_at" +
                " FROM users WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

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
            throw new RuntimeException("Error finding user by User ID.", e);
        }

        return Optional.empty();
    }

    @Override
    public boolean existsByUsernameOrEmail(String username, String email) {

        String sqlQuery = "SELECT COUNT(*) FROM users WHERE username = ? OR email = ?";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sqlQuery)) {

            statement.setString(1, username);
            statement.setString(2, email);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }

            }

        } catch (SQLException e) {
            throw new RuntimeException("Error checking existing username or email", e);
        }
        return false;
    }

    @Override
    public int save(User user) {

        String sqlQuery = "INSERT INTO users (role_id, full_name, username, email, password_hash) VALUES " +
                "(?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlQuery, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, user.getRoleId());
            statement.setString(2, user.getFullName());
            statement.setString(3, user.getUsername());
            statement.setString(4, user.getEmail());
            statement.setString(5, user.getPasswordHash());

            int affectedRows = statement.executeUpdate();

            if (affectedRows != 1) {
                return -1;
            }

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            return -1;

        } catch (SQLException e) {
            throw new RuntimeException("Database error occurred while saving user.", e);
        }
    }

    @Override
    public List<User> findActiveUsersByRoleName(RoleName roleName) {

        String sql = "SELECT u.* FROM users u INNER JOIN roles r ON u.role_id = r.role_id WHERE r.role_name = ? " +
                "AND u.is_active = TRUE ORDER BY u.full_name";

        List<User> users = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, roleName.name());

            try (ResultSet resultSet = statement.executeQuery()){

                while (resultSet.next()) {

                    User user = new User(
                            resultSet.getInt("user_id"),
                            resultSet.getInt("role_id"),
                            resultSet.getString("full_name"),
                            resultSet.getString("username"),
                            resultSet.getString("email"),
                            resultSet.getString("password_hash"),
                            resultSet.getBoolean("is_active"),
                            resultSet.getTimestamp("created_at").toLocalDateTime()
                    );

                    users.add(user);
                }

            }

            return users;

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Error retrieving active users by role.",
                    e
            );
        }
    }
}
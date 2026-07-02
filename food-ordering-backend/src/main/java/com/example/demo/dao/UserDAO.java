package com.example.demo.dao;

import com.example.demo.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

@Repository
public class UserDAO {

        private static final Logger logger = Logger.getLogger(UserDAO.class.getName());

        @Autowired
        JdbcTemplate jdbcTemplate;

        public int registerUser(User user) {
                String normalizedEmail = normalizeEmail(user.getEmail());
                if (normalizedEmail != null) {
                        user.setEmail(normalizedEmail);
                }

                String sql = "INSERT INTO USERS " +
                                "(FULL_NAME, EMAIL, PASSWORD, PHONE, ROLE) " +
                                "VALUES " +
                                "(?, ?, ?, ?, ?)";

                return jdbcTemplate.update(
                                sql,
                                user.getFullName(),
                                user.getEmail(),
                                user.getPassword(),
                                user.getPhone(),
                                user.getRole());
        }

        public User findByEmail(String email) {
                String normalizedEmail = normalizeEmail(email);
                if (normalizedEmail == null) {
                        return null;
                }

                ensureBlockedColumn();
                String sql = "SELECT * FROM USERS WHERE LOWER(EMAIL) = LOWER(?)";

                try {

                        return jdbcTemplate.queryForObject(
                                        sql,
                                        new Object[] { normalizedEmail },
                                        (rs, rowNum) -> {

                                                User user = new User();

                                                user.setUserId(
                                                                rs.getInt("USER_ID"));

                                                user.setFullName(
                                                                rs.getString("FULL_NAME"));

                                                user.setEmail(
                                                                rs.getString("EMAIL"));

                                                user.setPassword(
                                                                rs.getString("PASSWORD"));

                                                user.setPhone(
                                                                rs.getString("PHONE"));

                                                user.setRole(
                                                                rs.getString("ROLE"));
                                                try {
                                                        user.setBlocked(rs.getBoolean("BLOCKED"));
                                                } catch (SQLException e) {
                                                        user.setBlocked(false);
                                                }

                                                return user;
                                        });

                } catch (Exception e) {
                        return null;
                }
        }

        private String normalizeEmail(String email) {
                if (email == null) {
                        return null;
                }
                return email.trim().toLowerCase(Locale.ROOT);
        }

        public List<User> getAllUsers() {
                String sql = "SELECT * FROM USERS ORDER BY USER_ID";

                return jdbcTemplate.query(sql, (rs, rowNum) -> {
                        User user = new User();
                        user.setUserId(rs.getInt("USER_ID"));
                        user.setFullName(rs.getString("FULL_NAME"));
                        user.setEmail(rs.getString("EMAIL"));
                        user.setPhone(rs.getString("PHONE"));
                        user.setRole(rs.getString("ROLE"));
                        try {
                                user.setBlocked(rs.getBoolean("BLOCKED"));
                        } catch (SQLException e) {
                                user.setBlocked(false);
                        }
                        return user;
                });
        }

        public User getUserById(int userId) {
                String sql = "SELECT * FROM USERS WHERE USER_ID = ?";

                try {
                        return jdbcTemplate.queryForObject(
                                        sql,
                                        new Object[] { userId },
                                        (rs, rowNum) -> {

                                                User user = new User();

                                                user.setUserId(rs.getInt("USER_ID"));
                                                user.setFullName(rs.getString("FULL_NAME"));
                                                user.setEmail(rs.getString("EMAIL"));
                                                user.setPhone(rs.getString("PHONE"));
                                                user.setRole(rs.getString("ROLE"));
                                                try {
                                                        user.setBlocked(rs.getBoolean("BLOCKED"));
                                                } catch (SQLException e) {
                                                        user.setBlocked(false);
                                                }

                                                return user;
                                        });
                } catch (EmptyResultDataAccessException e) {
                        return null;
                }
        }

        public int setUserBlocked(int userId, boolean blocked) {
                ensureBlockedColumn();
                String sql = "UPDATE USERS SET BLOCKED = ? WHERE USER_ID = ?";
                return jdbcTemplate.update(sql, blocked, userId);
        }

        private boolean hasColumn(String columnName) {
                try {
                        if (jdbcTemplate.getDataSource() == null) {
                                return false;
                        }
                        try (java.sql.Connection connection = jdbcTemplate.getDataSource().getConnection()) {
                                DatabaseMetaData metaData = connection.getMetaData();
                                try (ResultSet rs = metaData.getColumns(null, null, "USERS", columnName)) {
                                        return rs.next();
                                }
                        }
                } catch (Exception e) {
                        logger.warning("[UserDAO] Could not inspect USERS columns: " + e.getMessage());
                        return false;
                }
        }

        private void ensureBlockedColumn() {
                if (hasColumn("BLOCKED")) {
                        return;
                }
                try {
                        jdbcTemplate.execute("ALTER TABLE USERS ADD COLUMN BLOCKED BOOLEAN DEFAULT FALSE");
                        logger.info("[UserDAO] Added BLOCKED column to USERS");
                } catch (Exception e) {
                        logger.warning("[UserDAO] Could not add BLOCKED column to USERS: " + e.getMessage());
                }
        }

        /**
         * Update user information (used for password reset and profile updates)
         */
        public int updateUser(User user) {
                logger.info("[UserDAO] Updating user: " + user.getEmail());

                String sql = "UPDATE USERS SET FULL_NAME = ?, PASSWORD = ?, PHONE = ?, ROLE = ? " +
                                "WHERE USER_ID = ?";

                try {
                        int rowsAffected = jdbcTemplate.update(
                                        sql,
                                        user.getFullName(),
                                        user.getPassword(),
                                        user.getPhone(),
                                        user.getRole(),
                                        user.getUserId());

                        logger.info("[UserDAO] Update successful for " + user.getEmail() + ". Rows affected: "
                                        + rowsAffected);
                        return rowsAffected;

                } catch (Exception e) {
                        logger.severe("[UserDAO] Failed to update user: " + user.getEmail() + ". Error: "
                                        + e.getMessage());
                        e.printStackTrace();
                        return 0;
                }
        }
}
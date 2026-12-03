package com.sgi.inventory.dao.jdbc;

import com.sgi.inventory.config.DatabaseConnection;
import com.sgi.inventory.dao.CategoryDao;
import com.sgi.inventory.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link CategoryDao} for the table {@code categoria}.
 * Every statement is a {@link PreparedStatement} and every resource is closed
 * with try-with-resources.
 */
public class JdbcCategoryDao implements CategoryDao {

    private static final String ENTITY = "categoría";

    private static final String SQL_INSERT =
            "INSERT INTO categoria (nombre, descripcion) VALUES (?, ?)";
    private static final String SQL_SELECT =
            "SELECT id_categoria, nombre, descripcion FROM categoria";
    private static final String SQL_FIND_BY_ID = SQL_SELECT + " WHERE id_categoria = ?";
    private static final String SQL_FIND_BY_NAME = SQL_SELECT + " WHERE nombre = ?";
    private static final String SQL_FIND_ALL = SQL_SELECT + " ORDER BY id_categoria";
    private static final String SQL_UPDATE =
            "UPDATE categoria SET nombre = ?, descripcion = ? WHERE id_categoria = ?";
    private static final String SQL_DELETE = "DELETE FROM categoria WHERE id_categoria = ?";

    private final DatabaseConnection databaseConnection;

    /**
     * Creates the DAO.
     *
     * @param databaseConnection factory used to open connections
     */
    public JdbcCategoryDao(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public int insert(Category category) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, category.getName());
            statement.setString(2, category.getDescription());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public Optional<Category> findById(int id) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {
            statement.setInt(1, id);
            return queryOne(statement);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public Optional<Category> findByName(String name) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_NAME)) {
            statement.setString(1, name);
            return queryOne(statement);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public List<Category> findAll() {
        List<Category> categories = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                categories.add(mapRow(resultSet));
            }
            return categories;
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public boolean update(Category category) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            statement.setString(1, category.getName());
            statement.setString(2, category.getDescription());
            statement.setInt(3, category.getCategoryId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    private Optional<Category> queryOne(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return Optional.of(mapRow(resultSet));
            }
            return Optional.empty();
        }
    }

    private Category mapRow(ResultSet resultSet) throws SQLException {
        return new Category(
                resultSet.getInt("id_categoria"),
                resultSet.getString("nombre"),
                resultSet.getString("descripcion"));
    }
}

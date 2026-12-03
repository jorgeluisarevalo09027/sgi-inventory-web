package com.sgi.inventory.dao.jdbc;

import com.sgi.inventory.config.DatabaseConnection;
import com.sgi.inventory.dao.SupplierDao;
import com.sgi.inventory.model.Supplier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link SupplierDao} for the table {@code proveedor}.
 * Every statement is a {@link PreparedStatement} and every resource is closed
 * with try-with-resources.
 */
public class JdbcSupplierDao implements SupplierDao {

    private static final String ENTITY = "proveedor";

    private static final String SQL_INSERT =
            "INSERT INTO proveedor (nombre_empresa, nit, telefono, correo, direccion) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_SELECT =
            "SELECT id_proveedor, nombre_empresa, nit, telefono, correo, direccion FROM proveedor";
    private static final String SQL_FIND_BY_ID = SQL_SELECT + " WHERE id_proveedor = ?";
    private static final String SQL_FIND_BY_TAX_ID = SQL_SELECT + " WHERE nit = ?";
    private static final String SQL_FIND_ALL = SQL_SELECT + " ORDER BY id_proveedor";
    private static final String SQL_UPDATE =
            "UPDATE proveedor SET nombre_empresa = ?, nit = ?, telefono = ?, correo = ?, direccion = ? "
                    + "WHERE id_proveedor = ?";
    private static final String SQL_DELETE = "DELETE FROM proveedor WHERE id_proveedor = ?";

    private final DatabaseConnection databaseConnection;

    /**
     * Creates the DAO.
     *
     * @param databaseConnection factory used to open connections
     */
    public JdbcSupplierDao(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public int insert(Supplier supplier) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, supplier.getCompanyName());
            statement.setString(2, supplier.getTaxId());
            statement.setString(3, supplier.getPhone());
            statement.setString(4, supplier.getEmail());
            statement.setString(5, supplier.getAddress());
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
    public Optional<Supplier> findById(int id) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {
            statement.setInt(1, id);
            return queryOne(statement);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public Optional<Supplier> findByTaxId(String taxId) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_TAX_ID)) {
            statement.setString(1, taxId);
            return queryOne(statement);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public List<Supplier> findAll() {
        List<Supplier> suppliers = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                suppliers.add(mapRow(resultSet));
            }
            return suppliers;
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public boolean update(Supplier supplier) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            statement.setString(1, supplier.getCompanyName());
            statement.setString(2, supplier.getTaxId());
            statement.setString(3, supplier.getPhone());
            statement.setString(4, supplier.getEmail());
            statement.setString(5, supplier.getAddress());
            statement.setInt(6, supplier.getSupplierId());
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

    private Optional<Supplier> queryOne(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return Optional.of(mapRow(resultSet));
            }
            return Optional.empty();
        }
    }

    private Supplier mapRow(ResultSet resultSet) throws SQLException {
        return new Supplier(
                resultSet.getInt("id_proveedor"),
                resultSet.getString("nombre_empresa"),
                resultSet.getString("nit"),
                resultSet.getString("telefono"),
                resultSet.getString("correo"),
                resultSet.getString("direccion"));
    }
}

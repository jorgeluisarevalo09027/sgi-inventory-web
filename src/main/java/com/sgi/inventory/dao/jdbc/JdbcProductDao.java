package com.sgi.inventory.dao.jdbc;

import com.sgi.inventory.config.DatabaseConnection;
import com.sgi.inventory.dao.ProductDao;
import com.sgi.inventory.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link ProductDao} for the table {@code producto}.
 * Every statement is a {@link PreparedStatement} and every resource is closed
 * with try-with-resources.
 */
public class JdbcProductDao implements ProductDao {

    private static final String ENTITY = "producto";

    private static final String SQL_INSERT =
            "INSERT INTO producto (sku, nombre, descripcion, id_categoria, id_proveedor, "
                    + "precio_unitario, stock_actual, stock_minimo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_SELECT =
            "SELECT p.id_producto, p.sku, p.nombre, p.descripcion, p.id_categoria, p.id_proveedor, "
                    + "p.precio_unitario, p.stock_actual, p.stock_minimo, "
                    + "c.nombre AS categoria, v.nombre_empresa AS proveedor "
                    + "FROM producto p "
                    + "JOIN categoria c ON c.id_categoria = p.id_categoria "
                    + "JOIN proveedor v ON v.id_proveedor = p.id_proveedor";
    private static final String SQL_FIND_BY_ID = SQL_SELECT + " WHERE p.id_producto = ?";
    private static final String SQL_FIND_BY_SKU = SQL_SELECT + " WHERE p.sku = ?";
    private static final String SQL_FIND_BY_CATEGORY =
            SQL_SELECT + " WHERE p.id_categoria = ? ORDER BY p.id_producto";
    private static final String SQL_FIND_ALL = SQL_SELECT + " ORDER BY p.id_producto";
    private static final String SQL_UPDATE =
            "UPDATE producto SET sku = ?, nombre = ?, descripcion = ?, id_categoria = ?, id_proveedor = ?, "
                    + "precio_unitario = ?, stock_actual = ?, stock_minimo = ? WHERE id_producto = ?";
    private static final String SQL_DELETE = "DELETE FROM producto WHERE id_producto = ?";
    private static final String SQL_FIND_LOW_STOCK = SQL_SELECT
            + " WHERE p.stock_actual <= p.stock_minimo"
            + " ORDER BY (p.stock_minimo - p.stock_actual) DESC, p.id_producto";

    private final DatabaseConnection databaseConnection;

    /**
     * Creates the DAO.
     *
     * @param databaseConnection factory used to open connections
     */
    public JdbcProductDao(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public int insert(Product product) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, product.getSku());
            statement.setString(2, product.getName());
            statement.setString(3, product.getDescription());
            statement.setInt(4, product.getCategoryId());
            statement.setInt(5, product.getSupplierId());
            statement.setBigDecimal(6, product.getUnitPrice());
            statement.setInt(7, product.getCurrentStock());
            statement.setInt(8, product.getMinimumStock());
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
    public Optional<Product> findById(int id) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {
            statement.setInt(1, id);
            return readAll(statement).stream().findFirst();
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public List<Product> findAll() {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL)) {
            return readAll(statement);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_SKU)) {
            statement.setString(1, sku);
            return readAll(statement).stream().findFirst();
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public List<Product> findByCategoryId(int categoryId) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_CATEGORY)) {
            statement.setInt(1, categoryId);
            return readAll(statement);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    @Override
    public boolean update(Product product) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            statement.setString(1, product.getSku());
            statement.setString(2, product.getName());
            statement.setString(3, product.getDescription());
            statement.setInt(4, product.getCategoryId());
            statement.setInt(5, product.getSupplierId());
            statement.setBigDecimal(6, product.getUnitPrice());
            statement.setInt(7, product.getCurrentStock());
            statement.setInt(8, product.getMinimumStock());
            statement.setInt(9, product.getProductId());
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

    @Override
    public List<Product> findLowStock() {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_LOW_STOCK)) {
            return readAll(statement);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e, ENTITY);
        }
    }

    /**
     * Runs a prepared query and maps every row to a product.
     */
    private List<Product> readAll(PreparedStatement statement) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                products.add(mapRow(resultSet));
            }
        }
        return products;
    }

    private Product mapRow(ResultSet resultSet) throws SQLException {
        Product product = new Product(
                resultSet.getString("sku"),
                resultSet.getString("nombre"),
                resultSet.getString("descripcion"),
                resultSet.getInt("id_categoria"),
                resultSet.getInt("id_proveedor"),
                resultSet.getBigDecimal("precio_unitario"),
                resultSet.getInt("stock_actual"),
                resultSet.getInt("stock_minimo"));
        product.setProductId(resultSet.getInt("id_producto"));
        product.setCategoryName(resultSet.getString("categoria"));
        product.setSupplierName(resultSet.getString("proveedor"));
        return product;
    }
}

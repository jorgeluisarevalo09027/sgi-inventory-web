package com.sgi.inventory.dao.jdbc;

import com.sgi.inventory.exception.DataAccessException;
import com.sgi.inventory.exception.DuplicateEntryException;
import com.sgi.inventory.exception.ReferenceViolationException;
import com.sgi.inventory.exception.ValidationException;

import java.sql.SQLException;

/**
 * Converts MySQL errors into the exceptions of the application so that the
 * upper layers never depend on JDBC types.
 */
final class SqlExceptionTranslator {

    /** MySQL error: duplicate value in a unique key. */
    private static final int ERROR_DUPLICATE_ENTRY = 1062;
    /** MySQL error: the row is referenced by another table (delete or update, RESTRICT rule). */
    private static final int ERROR_ROW_IS_REFERENCED_RESTRICT = 1217;
    /** MySQL error: the row is referenced by another table (delete or update, NO ACTION rule). */
    private static final int ERROR_ROW_IS_REFERENCED = 1451;
    /** MySQL error: the referenced row does not exist (insert or update, RESTRICT rule). */
    private static final int ERROR_NO_REFERENCED_ROW_RESTRICT = 1216;
    /** MySQL error: the referenced row does not exist (insert or update, NO ACTION rule). */
    private static final int ERROR_NO_REFERENCED_ROW = 1452;
    /** MySQL error: a CHECK constraint was violated. */
    private static final int ERROR_CHECK_VIOLATED = 3819;

    private SqlExceptionTranslator() {
    }

    /**
     * Translates a database error.
     *
     * @param e      the original error
     * @param entity name of the affected entity, used in the message (for example "categoría")
     * @return the exception to throw; never {@code null}
     */
    static RuntimeException translate(SQLException e, String entity) {
        switch (e.getErrorCode()) {
            case ERROR_DUPLICATE_ENTRY:
                return new DuplicateEntryException(
                        "Ya existe un registro de " + entity + " con el mismo valor único.", e);
            case ERROR_ROW_IS_REFERENCED_RESTRICT:
            case ERROR_ROW_IS_REFERENCED:
                return new ReferenceViolationException(
                        "No se puede eliminar el registro de " + entity
                                + " porque tiene registros asociados.", e);
            case ERROR_NO_REFERENCED_ROW_RESTRICT:
            case ERROR_NO_REFERENCED_ROW:
                return new ReferenceViolationException(
                        "El registro de " + entity + " hace referencia a un dato que no existe.", e);
            case ERROR_CHECK_VIOLATED:
                return new ValidationException(
                        "Los datos de " + entity + " no cumplen una regla de la base de datos.");
            default:
                return new DataAccessException(
                        "Error de base de datos al operar con " + entity + ".", e);
        }
    }
}

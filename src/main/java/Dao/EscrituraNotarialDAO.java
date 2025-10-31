package Dao;

import Config.DatabaseConnection;
import Models.EscrituraNotarial;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad EscrituraNotarial. Gestiona las
 * operaciones de persistencia de escrituras notariales en la BD.
 *
 * Características: - Implementa GenericDAO<EscrituraNotarial> para operaciones
 * CRUD estándar - Usa PreparedStatements en TODAS las consultas (protección
 * contra SQL injection) - Implementa soft delete (eliminado=TRUE, no DELETE
 * físico) - Soporta transacciones mediante insertTx() (recibe Connection
 * externa)
 *
 * Patrón: DAO con try-with-resources para manejo automático de recursos JDBC
 */
public class EscrituraNotarialDAO implements GenericDAO<EscrituraNotarial> {

    private static final String INSERT_SQL
            = "INSERT INTO escritura_notarial (nro_escritura, fecha, notaria, tomo, folio, observaciones) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL
            = "UPDATE escritura_notarial SET nro_escritura = ?, fecha = ?, notaria = ?, tomo = ?, folio = ?, observaciones = ? "
            + "WHERE id = ?";

    private static final String DELETE_SQL
            = "UPDATE escritura_notarial SET eliminado = TRUE WHERE id = ?";

    private static final String SELECT_BY_ID_SQL
            = "SELECT * FROM escritura_notarial WHERE id = ? AND eliminado = FALSE";

    private static final String SELECT_ALL_SQL
            = "SELECT * FROM escritura_notarial WHERE eliminado = FALSE";

    /**
     * Inserta una EscrituraNotarial en la BD (versión sin transacción). Asigna
     * el ID generado al objeto escritura.
     *
     * @param escritura EscrituraNotarial a insertar (id será ignorado y
     * regenerado)
     * @throws SQLException Si falla la inserción o no se obtiene ID generado
     */
    @Override
    public void insertar(EscrituraNotarial escritura) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setEscrituraParameters(stmt, escritura);
            stmt.executeUpdate();
            setGeneratedId(stmt, escritura);
        }
    }

    /**
     * Inserta una EscrituraNotarial dentro de una transacción existente. NO
     * cierra la conexión (responsabilidad del caller).
     *
     * @param escritura EscrituraNotarial a insertar
     * @param conn Conexión transaccional (NO se cierra en este método)
     * @throws Exception Si falla la inserción
     */
    @Override
    public void insertTx(EscrituraNotarial escritura, Connection conn) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setEscrituraParameters(stmt, escritura);
            stmt.executeUpdate();
            setGeneratedId(stmt, escritura);
        }
    }

    /**
     * Actualiza una EscrituraNotarial existente en la BD.
     *
     * Validaciones / notas: - Si rowsAffected == 0 -> la escritura no existe o
     * ya está eliminada.
     *
     * @param escritura EscrituraNotarial con los datos actualizados (id debe
     * ser > 0)
     * @throws SQLException Si la escritura no existe o hay error de BD
     */
    @Override
    public void actualizar(EscrituraNotarial escritura) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            // nro_escritura
            if (escritura.getNroEscritura() != null) {
                stmt.setString(1, escritura.getNroEscritura());
            } else {
                stmt.setNull(1, Types.VARCHAR);
            }

            // fecha -> java.sql.Date o NULL
            if (escritura.getFecha() != null) {
                stmt.setDate(2, Date.valueOf(escritura.getFecha()));
            } else {
                stmt.setNull(2, Types.DATE);
            }

            // notaria
            if (escritura.getNotaria() != null) {
                stmt.setString(3, escritura.getNotaria());
            } else {
                stmt.setNull(3, Types.VARCHAR);
            }

            // tomo
            if (escritura.getTomo() != null) {
                stmt.setString(4, escritura.getTomo());
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }

            // folio
            if (escritura.getFolio() != null) {
                stmt.setString(5, escritura.getFolio());
            } else {
                stmt.setNull(5, Types.VARCHAR);
            }

            // observaciones
            if (escritura.getObservaciones() != null) {
                stmt.setString(6, escritura.getObservaciones());
            } else {
                stmt.setNull(6, Types.VARCHAR);
            }

            stmt.setInt(7, escritura.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No se pudo actualizar la escritura con ID: " + escritura.getId());
            }
        }
    }

    /**
     * Elimina lógicamente una escritura (soft delete).
     *
     * @param id ID de la escritura a eliminar
     * @throws SQLException Si la escritura no existe o hay error de BD
     */
    @Override
    public void eliminar(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("No se encontró escritura notarial con ID: " + id);
            }
        }
    }

    /**
     * Obtiene una escritura notarial por su ID. Solo devuelve escrituras
     * activas (eliminado=FALSE).
     *
     * @param id ID de la escritura a buscar
     * @return EscrituraNotarial encontrada o null si no existe
     * @throws SQLException Si hay error de BD
     */
    @Override
    public EscrituraNotarial getById(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEscritura(rs);
                }
            }
        }
        return null;
    }

    /**
     * Obtiene todas las escrituras notariales activas (eliminado=FALSE).
     *
     * @return Lista de escrituras (puede estar vacía)
     * @throws SQLException Si hay error de BD
     */
    @Override
    public List<EscrituraNotarial> getAll() throws SQLException {
        List<EscrituraNotarial> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToEscritura(rs));
            }
        }
        return list;
    }

    /**
     * Setea los parámetros de EscrituraNotarial en un PreparedStatement (usado
     * por INSERT/UPDATE).
     *
     * Parámetros (orden para INSERT): 1. nro_escritura 2. fecha 3. notaria 4.
     * tomo 5. folio 6. observaciones
     *
     * @param stmt PreparedStatement con la SQL correspondiente
     * @param escritura Objeto EscrituraNotarial con datos
     * @throws SQLException Si hay error al setear parámetros
     */
    private void setEscrituraParameters(PreparedStatement stmt, EscrituraNotarial escritura) throws SQLException {
        if (escritura.getNroEscritura() != null) {
            stmt.setString(1, escritura.getNroEscritura());
        } else {
            stmt.setNull(1, Types.VARCHAR);
        }

        if (escritura.getFecha() != null) {
            stmt.setDate(2, Date.valueOf(escritura.getFecha()));
        } else {
            stmt.setNull(2, Types.DATE);
        }

        if (escritura.getNotaria() != null) {
            stmt.setString(3, escritura.getNotaria());
        } else {
            stmt.setNull(3, Types.VARCHAR);
        }

        if (escritura.getTomo() != null) {
            stmt.setString(4, escritura.getTomo());
        } else {
            stmt.setNull(4, Types.VARCHAR);
        }

        if (escritura.getFolio() != null) {
            stmt.setString(5, escritura.getFolio());
        } else {
            stmt.setNull(5, Types.VARCHAR);
        }

        if (escritura.getObservaciones() != null) {
            stmt.setString(6, escritura.getObservaciones());
        } else {
            stmt.setNull(6, Types.VARCHAR);
        }
    }

    /**
     * Obtiene el ID autogenerado por la BD después de un INSERT y lo asigna al
     * objeto.
     *
     * @param stmt PreparedStatement que ejecutó el INSERT con
     * RETURN_GENERATED_KEYS
     * @param escritura Objeto EscrituraNotarial a actualizar con el ID generado
     * @throws SQLException Si no se pudo obtener el ID generado
     */
    private void setGeneratedId(PreparedStatement stmt, EscrituraNotarial escritura) throws SQLException {
        try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                escritura.setId(generatedKeys.getInt(1));
            } else {
                throw new SQLException("La inserción de la escritura notarial falló, no se obtuvo ID generado");
            }
        }
    }

    /**
     * Mapea un ResultSet a un objeto EscrituraNotarial.
     *
     * Columnas esperadas: - id, nro_escritura, fecha, notaria, tomo, folio,
     * observaciones
     *
     * @param rs ResultSet posicionado en una fila válida
     * @return EscrituraNotarial reconstruida
     * @throws SQLException Si hay error al leer columnas del ResultSet
     */
    private EscrituraNotarial mapResultSetToEscritura(ResultSet rs) throws SQLException {
        EscrituraNotarial e = new EscrituraNotarial();
        e.setId(rs.getInt("id"));
        e.setNroEscritura(rs.getString("nro_escritura"));

        Date sqlDate = rs.getDate("fecha");
        if (sqlDate != null) {
            e.setFecha(sqlDate.toLocalDate());
        } else {
            e.setFecha(null);
        }

        e.setNotaria(rs.getString("notaria"));
        e.setTomo(rs.getString("tomo"));
        e.setFolio(rs.getString("folio"));
        e.setObservaciones(rs.getString("observaciones"));

        return e;
    }

}

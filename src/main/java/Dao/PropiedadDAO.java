package Dao;

import Config.DatabaseConnection;
import Enums.Destino;
import Models.EscrituraNotarial;
import Models.Propiedad;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad Propiedad. Gestiona todas las operaciones
 * de persistencia de propiedades en la base de datos.
 *
 * Características: - Implementa GenericDAO<Propiedad> para operaciones CRUD
 * estándar - Usa PreparedStatements en TODAS las consultas (protección contra
 * SQL injection) - Implementa soft delete (eliminado=TRUE, no DELETE físico) -
 * Soporta la relación 1:1 con EscrituraNotarial (campo escritura_notarial_id) -
 * Soporta transacciones mediante insertTx() (recibe Connection externa)
 *
 * Patrón: DAO con try-with-resources para manejo automático de recursos JDBC
 */
public class PropiedadDAO implements GenericDAO<Propiedad> {

    private static final String INSERT_SQL
            = "INSERT INTO propiedad (padron_catastral, direccion, superficie_m2, destino, antiguedad, escritura_notarial_id) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL
            = "UPDATE propiedad SET padron_catastral = ?, direccion = ?, superficie_m2 = ?, destino = ?, antiguedad = ?, escritura_notarial_id = ? "
            + "WHERE id = ?";

    private static final String DELETE_SQL
            = "UPDATE propiedad SET eliminado = TRUE WHERE id = ?";

    private static final String SELECT_BY_ID_SQL
            = "SELECT * FROM propiedad WHERE id = ? AND eliminado = FALSE";

    private static final String SELECT_ALL_SQL
            = "SELECT * FROM propiedad WHERE eliminado = FALSE";

    /**
     * Inserta una Propiedad en la BD (versión sin transacción). Asigna el ID
     * generado al objeto propiedad.
     *
     * @param propiedad Propiedad a insertar (id será ignorado y regenerado)
     * @throws SQLException Si falla la inserción o no se obtiene ID generado
     */
    @Override
    public void insertar(Propiedad propiedad) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setPropiedadParameters(stmt, propiedad);
            stmt.executeUpdate();
            setGeneratedId(stmt, propiedad);
        }
    }

    /**
     * Inserta una Propiedad dentro de una transacción existente. NO cierra la
     * conexión (responsabilidad del caller).
     *
     * @param propiedad Propiedad a insertar
     * @param conn Conexión transaccional (NO se cierra en este método)
     * @throws Exception Si falla la inserción
     */
    @Override
    public void insertTx(Propiedad propiedad, Connection conn) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setPropiedadParameters(stmt, propiedad);
            stmt.executeUpdate();
            setGeneratedId(stmt, propiedad);
        }
    }

    /**
     * Actualiza una Propiedad existente en la BD. Actualiza todos los campos
     * salvo 'eliminado'.
     *
     * Validaciones / notas: - Si rowsAffected == 0 -> la propiedad no existe o
     * ya está eliminada.
     *
     * @param propiedad Propiedad con los datos actualizados (id debe ser > 0)
     * @throws SQLException Si la propiedad no existe o hay error de BD
     */
    @Override
    public void actualizar(Propiedad propiedad) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, propiedad.getPadronCatastral());
            stmt.setString(2, propiedad.getDireccion());
            stmt.setBigDecimal(3, propiedad.getSuperficieM2());

            // destino puede ser null -> guardamos null en BD
            if (propiedad.getDestino() != null) {
                stmt.setString(4, propiedad.getDestino().name());
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }

            stmt.setInt(5, propiedad.getAntiguedad());

            // escritura_notarial_id puede ser null
            if (propiedad.getEscrituraNotarial() != null) {
                stmt.setInt(6, propiedad.getEscrituraNotarial().getId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }

            stmt.setInt(7, propiedad.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No se pudo actualizar la propiedad con ID: " + propiedad.getId());
            }
        }
    }

    /**
     * Elimina lógicamente una propiedad (soft delete).
     *
     * @param id ID de la propiedad a eliminar
     * @throws SQLException Si la propiedad no existe o hay error de BD
     */
    @Override
    public void eliminar(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No se encontró propiedad con ID: " + id);
            }
        }
    }

    /**
     * Obtiene una propiedad por su ID. Solo devuelve propiedades activas
     * (eliminado=FALSE).
     *
     * @param id ID de la propiedad a buscar
     * @return Propiedad encontrada o null si no existe
     * @throws SQLException Si hay error de BD
     */
    @Override
    public Propiedad getById(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPropiedad(rs);
                }
            }
        }
        return null;
    }

    /**
     * Obtiene todas las propiedades activas (eliminado=FALSE).
     *
     * @return Lista de propiedades (puede estar vacía)
     * @throws SQLException Si hay error de BD
     */
    @Override
    public List<Propiedad> getAll() throws SQLException {
        List<Propiedad> propiedades = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                propiedades.add(mapResultSetToPropiedad(rs));
            }
        }
        return propiedades;
    }

    /**
     * Setea los parámetros de propiedad en un PreparedStatement (usado por
     * INSERT/UPDATE).
     *
     * Parámetros (orden): 1. padron_catastral 2. direccion 3. superficie_m2 4.
     * destino 5. antiguedad 6. escritura_notarial_id
     *
     * @param stmt PreparedStatement con la SQL correspondiente
     * @param propiedad Objeto propiedad con datos
     * @throws SQLException Si hay error al setear parámetros
     */
    private void setPropiedadParameters(PreparedStatement stmt, Propiedad propiedad) throws SQLException {
        stmt.setString(1, propiedad.getPadronCatastral());
        stmt.setString(2, propiedad.getDireccion());
        stmt.setBigDecimal(3, propiedad.getSuperficieM2());

        // ahora manejamos destino nulo
        if (propiedad.getDestino() != null) {
            stmt.setString(4, propiedad.getDestino().name());
        } else {
            stmt.setNull(4, Types.VARCHAR);
        }

        stmt.setInt(5, propiedad.getAntiguedad());

        if (propiedad.getEscrituraNotarial() != null) {
            stmt.setInt(6, propiedad.getEscrituraNotarial().getId());
        } else {
            stmt.setNull(6, Types.INTEGER);
        }
    }

    /**
     * Obtiene el ID autogenerado por la BD después de un INSERT y lo asigna al
     * objeto.
     *
     * @param stmt PreparedStatement que ejecutó el INSERT con
     * RETURN_GENERATED_KEYS
     * @param propiedad Objeto propiedad a actualizar con el ID generado
     * @throws SQLException Si no se pudo obtener el ID generado
     */
    private void setGeneratedId(PreparedStatement stmt, Propiedad propiedad) throws SQLException {
        try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                propiedad.setId(generatedKeys.getInt(1));
            } else {
                throw new SQLException("La inserción de la propiedad falló, no se obtuvo ID generado");
            }
        }
    }

    /**
     * Mapea un ResultSet a un objeto Propiedad. Maneja posible relación con
     * EscrituraNotarial (solo setea ID de la escritura).
     *
     * Columnas esperadas: - id, padron_catastral, direccion, superficie_m2,
     * destino, antiguedad, escritura_notarial_id
     *
     * @param rs ResultSet posicionado en una fila válida
     * @return Propiedad reconstruida
     * @throws SQLException Si hay error al leer columnas del ResultSet
     */
    private Propiedad mapResultSetToPropiedad(ResultSet rs) throws SQLException {
        Propiedad propiedad = new Propiedad();
        propiedad.setId(rs.getInt("id"));
        propiedad.setPadronCatastral(rs.getString("padron_catastral"));
        propiedad.setDireccion(rs.getString("direccion"));
        propiedad.setSuperficieM2(rs.getBigDecimal("superficie_m2"));

        String destinoStr = rs.getString("destino");
        if (destinoStr != null) {
            try {
                propiedad.setDestino(Destino.valueOf(destinoStr));
            } catch (IllegalArgumentException e) {
                // valor inválido en BD -> lo seteamos en null (podés loguear si querés)
                propiedad.setDestino(null);
            }
        } else {
            propiedad.setDestino(null);
        }

        propiedad.setAntiguedad(rs.getInt("antiguedad"));

        int escrituraId = rs.getInt("escritura_notarial_id");
        if (!rs.wasNull()) {
            EscrituraNotarial escritura = new EscrituraNotarial();
            escritura.setId(escrituraId);
            propiedad.setEscrituraNotarial(escritura);
        } else {
            propiedad.setEscrituraNotarial(null);
        }

        return propiedad;
    }
}

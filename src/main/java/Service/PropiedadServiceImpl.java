package Service;

import Dao.GenericDAO;
import Models.EscrituraNotarial;
import Models.Propiedad;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Implementación del servicio de negocio para la entidad Propiedad. Capa
 * intermedia entre la UI y el DAO que aplica validaciones de negocio.
 *
 * Responsabilidades: - Validar que los datos de la propiedad sean correctos
 * ANTES de persistir - Aplicar reglas de negocio (padrón único, superficie
 * positiva, longitudes máximas) - Delegar operaciones de BD al DAO -
 * Transformar excepciones técnicas en errores de negocio comprensibles
 *
 * Patrón: Service Layer con inyección de dependencias
 */
public class PropiedadServiceImpl implements GenericService<Propiedad> {

    /**
     * DAO para acceso a datos de propiedades. Inyectado en el constructor
     * (Dependency Injection).
     */
    private final GenericDAO<Propiedad> propiedadDAO;

    /**
     * Constructor con inyección de dependencias.
     *
     * @param propiedadDAO DAO de propiedades (normalmente PropiedadDAO)
     * @throws IllegalArgumentException si propiedadDAO es null
     */
    public PropiedadServiceImpl(GenericDAO<Propiedad> propiedadDAO) {
        if (propiedadDAO == null) {
            throw new IllegalArgumentException("PropiedadDAO no puede ser null");
        }
        this.propiedadDAO = propiedadDAO;
    }

    /**
     * Inserta una nueva propiedad en la base de datos.
     *
     * Flujo: 1. Valida campos obligatorios y reglas (padron, dirección,
     * superficie) 2. Si existe una EscrituraNotarial asociada sin ID se exige
     * manejarla previamente 3. Delega al DAO para insertar
     *
     * @param propiedad Propiedad a insertar (id será ignorado y regenerado)
     * @throws Exception Si la validación falla o hay error de BD
     */
    @Override
    public void insertar(Propiedad propiedad) throws Exception {
        validatePropiedad(propiedad);

        // Si hay escritura notarial asociada sin ID, requerir que se persista primero
        EscrituraNotarial esc = propiedad.getEscrituraNotarial();
        if (esc != null && esc.getId() <= 0) {
            throw new IllegalArgumentException("La EscrituraNotarial asociada debe estar persistida (tener ID). "
                    + "Persistila antes o usá un método transaccional que inserte ambas entidades.");
        }

        try {
            propiedadDAO.insertar(propiedad);
        } catch (Exception e) {
            // Si querés, podés detectar violaciones de UNIQUE y lanzar mensaje más amigable
            throw e;
        }
    }

    /**
     * Actualiza una propiedad existente en la base de datos.
     *
     * Validaciones: - La propiedad debe tener datos válidos (padron, dirección,
     * superficie) - El ID debe ser > 0 (debe ser una propiedad ya persistida)
     *
     * @param propiedad Propiedad con los datos actualizados
     * @throws Exception Si la validación falla o la propiedad no existe
     */
    @Override
    public void actualizar(Propiedad propiedad) throws Exception {
        validatePropiedad(propiedad);
        if (propiedad.getId() <= 0) {
            throw new IllegalArgumentException("El ID de la propiedad debe ser mayor a 0 para actualizar");
        }

        EscrituraNotarial esc = propiedad.getEscrituraNotarial();
        if (esc != null && esc.getId() <= 0) {
            throw new IllegalArgumentException("La EscrituraNotarial asociada debe estar persistida (tener ID).");
        }

        propiedadDAO.actualizar(propiedad);
    }

    /**
     * Elimina lógicamente una propiedad (soft delete).
     *
     * @param id ID de la propiedad a eliminar
     * @throws Exception Si id <= 0 o no existe la propiedad
     */
    @Override
    public void eliminar(int id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor a 0");
        }
        propiedadDAO.eliminar(id);
    }

    /**
     * Obtiene una propiedad por su ID.
     *
     * @param id ID de la propiedad a buscar
     * @return Propiedad encontrada, o null si no existe o está eliminada
     * @throws Exception Si id <= 0 o hay error de BD
     */
    @Override
    public Propiedad getById(int id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor a 0");
        }
        return propiedadDAO.getById(id);
    }

    /**
     * Obtiene todas las propiedades activas (eliminado=FALSE).
     *
     * @return Lista de propiedades activas (puede estar vacía)
     * @throws Exception Si hay error de BD
     */
    @Override
    public List<Propiedad> getAll() throws Exception {
        return propiedadDAO.getAll();
    }

    /**
     * Valida que una propiedad tenga datos correctos.
     *
     * Reglas aplicadas:
     * - padronCatastral: obligatorio, no vacío, máximo 30 caracteres
     * - direccion: obligatorio, no vacío, máximo 150 caracteres
     * - superficieM2: obligatorio, mayor que 0, hasta 2 decimales
     * - antiguedad: >= 0
     * - EscrituraNotarial (si existe): validación mínima (nroEscritura longitud, fecha no futura, longitudes)
     *
     * @param propiedad Propiedad a validar
     * @throws IllegalArgumentException Si alguna validación falla
     */
    private void validatePropiedad(Propiedad propiedad) {
        if (propiedad == null) {
            throw new IllegalArgumentException("La propiedad no puede ser null");
        }

        String padron = propiedad.getPadronCatastral();
        if (padron == null || padron.trim().isEmpty()) {
            throw new IllegalArgumentException("El padrón catastral no puede estar vacío");
        }
        padron = padron.trim();
        if (padron.length() > 30) {
            throw new IllegalArgumentException("El padrón catastral no puede exceder 30 caracteres");
        }
        // normalizamos el padron en el objeto
        propiedad.setPadronCatastral(padron);

        String direccion = propiedad.getDireccion();
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La dirección no puede estar vacía");
        }
        direccion = direccion.trim();
        if (direccion.length() > 150) {
            throw new IllegalArgumentException("La dirección no puede exceder 150 caracteres");
        }
        propiedad.setDireccion(direccion);

        BigDecimal sup = propiedad.getSuperficieM2();
        if (sup == null) {
            throw new IllegalArgumentException("La superficie (superficieM2) es obligatoria");
        }
        if (sup.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La superficie debe ser mayor que 0");
        }
        if (sup.scale() > 2) {
            throw new IllegalArgumentException("La superficie no puede tener más de 2 decimales");
        }

        int antig = propiedad.getAntiguedad();
        if (antig < 0) {
            throw new IllegalArgumentException("La antigüedad no puede ser negativa");
        }

        // Validación mínima de escritura notarial asociada (si existe)
        EscrituraNotarial esc = propiedad.getEscrituraNotarial();
        if (esc != null) {
            validateEscrituraMinimal(esc);
        }
    }

    /**
     * Validaciones para una EscrituraNotarial asociada.
     * - nroEscritura: si presente, <= 30 caracteres
     * - fecha: si presente, no puede ser futura
     * - notaria/tomo/folio/observaciones: longitudes razonables
     *
     * @param esc EscrituraNotarial a validar
     * @throws IllegalArgumentException Si alguna validación falla
     */
    private void validateEscrituraMinimal(EscrituraNotarial esc) {
        if (esc == null) return;

        String nro = esc.getNroEscritura();
        if (nro != null && nro.trim().length() > 30) {
            throw new IllegalArgumentException("El número de escritura no puede exceder 30 caracteres");
        }

        LocalDate fecha = esc.getFecha();
        if (fecha != null && fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de la escritura no puede ser futura");
        }

        String notaria = esc.getNotaria();
        if (notaria != null && notaria.trim().length() > 120) {
            throw new IllegalArgumentException("El nombre de la notaría no puede exceder 120 caracteres");
        }

        String tomo = esc.getTomo();
        if (tomo != null && tomo.trim().length() > 10) {
            throw new IllegalArgumentException("El campo 'tomo' no puede exceder 10 caracteres");
        }

        String folio = esc.getFolio();
        if (folio != null && folio.trim().length() > 10) {
            throw new IllegalArgumentException("El campo 'folio' no puede exceder 10 caracteres");
        }

        String obs = esc.getObservaciones();
        if (obs != null && obs.length() > 255) {
            throw new IllegalArgumentException("Observaciones no puede exceder 255 caracteres");
        }
    }

}

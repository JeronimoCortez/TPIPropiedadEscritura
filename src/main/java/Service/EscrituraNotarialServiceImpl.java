package Service;

import Dao.GenericDAO;
import Models.EscrituraNotarial;
import java.time.LocalDate;
import java.util.List;

/**
 * Implementación del servicio de negocio para la entidad EscrituraNotarial.
 * Capa intermedia entre la UI y el DAO que aplica validaciones de negocio.
 *
 * Responsabilidades: - Validar que los datos de la escritura notarial sean
 * correctos ANTES de persistir - Aplicar reglas de negocio (nroEscritura
 * obligatorio y max. 30, fecha obligatoria, etc.) - Delegar operaciones de BD
 * al DAO - Transformar excepciones técnicas en errores de negocio comprensibles
 *
 * Patrón: Service Layer con inyección de dependencias
 */
public class EscrituraNotarialServiceImpl implements GenericService<EscrituraNotarial> {

    /**
     * DAO para acceso a datos de escritura notarial. Inyectado en el
     * constructor (Dependency Injection).
     */
    private final GenericDAO<EscrituraNotarial> escrituraDAO;

    /**
     * Constructor con inyección de dependencias.
     *
     * @param escrituraDAO DAO de escrituras notariales (normalmente
     * EscrituraNotarialDAO)
     * @throws IllegalArgumentException si escrituraDAO es null
     */
    public EscrituraNotarialServiceImpl(GenericDAO<EscrituraNotarial> escrituraDAO) {
        if (escrituraDAO == null) {
            throw new IllegalArgumentException("EscrituraNotarialDAO no puede ser null");
        }
        this.escrituraDAO = escrituraDAO;
    }

    /**
     * Inserta una nueva EscrituraNotarial en la base de datos.
     *
     * Flujo: 1. Valida campos obligatorios y reglas de negocio 2. Delega al DAO
     * para insertar
     *
     * Nota sobre unicidad: - La restricción UNIQUE (nroEscritura) debe
     * garantizarla la BD y el DAO - Si querés validar antes de insertar, podés
     * implementar una consulta en el DAO: if
     * (escrituraDAO.existsByNroEscritura(escritura.getNroEscritura())) throw
     * ...
     *
     * @param escritura EscrituraNotarial a insertar (id será ignorado y
     * regenerado)
     * @throws Exception Si la validación falla o hay error de BD
     */
    @Override
    public void insertar(EscrituraNotarial escritura) throws Exception {
        validateEscritura(escritura);

        escrituraDAO.insertar(escritura);
    }

    /**
     * Actualiza una EscrituraNotarial existente en la base de datos.
     *
     * Validaciones: - La escritura debe tener datos válidos (nroEscritura,
     * fecha) - El ID debe ser > 0 (debe ser una escritura ya persistida)
     *
     * @param escritura EscrituraNotarial con los datos actualizados
     * @throws Exception Si la validación falla o la escritura no existe
     */
    @Override
    public void actualizar(EscrituraNotarial escritura) throws Exception {
        validateEscritura(escritura);
        if (escritura.getId() <= 0) {
            throw new IllegalArgumentException("El ID de la escritura debe ser mayor a 0 para actualizar");
        }

        escrituraDAO.actualizar(escritura);
    }

    /**
     * Elimina lógicamente una escritura (soft delete).
     *
     * @param id ID de la escritura a eliminar
     * @throws Exception Si id <= 0 o no existe la escritura
     */
    @Override
    public void eliminar(int id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor a 0");
        }
        escrituraDAO.eliminar(id);
    }

    /**
     * Obtiene todas las escrituras notariales activas (eliminado=FALSE).
     *
     * @return Lista de escrituras activas (puede estar vacía)
     * @throws Exception Si hay error de BD
     */
    @Override
    public List<EscrituraNotarial> getAll() throws Exception {
        return escrituraDAO.getAll();
    }

    /**
     * Obtiene una escritura por su ID.
     *
     * @param id ID de la escritura a buscar
     * @return EscrituraNotarial encontrada, o null si no existe o está
     * eliminada
     * @throws Exception Si id <= 0 o hay error de BD
     */
    @Override
    public EscrituraNotarial getById(int id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor a 0");
        }
        return escrituraDAO.getById(id);
    }

    /**
     * Valida que una EscrituraNotarial tenga datos correctos.
     *
     * Reglas de negocio aplicadas:
     * - nroEscritura: obligatorio, no vacío, máximo 30 caracteres
     * - fecha: obligatoria (no puede ser null), no puede ser futura
     * - notaria: opcional, máximo 120 caracteres
     * - tomo: opcional, máximo 10 caracteres
     * - folio: opcional, máximo 10 caracteres
     * - observaciones: opcional, máximo 255 caracteres
     *
     * @param escritura EscrituraNotarial a validar
     * @throws IllegalArgumentException Si alguna validación falla
     */
    private void validateEscritura(EscrituraNotarial escritura) {
        if (escritura == null) {
            throw new IllegalArgumentException("La escritura notarial no puede ser null");
        }

        // nroEscritura: obligatorio y trimmed
        String nro = escritura.getNroEscritura();
        if (nro == null || nro.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de escritura (nroEscritura) es obligatorio");
        }
        nro = nro.trim();
        if (nro.length() > 30) {
            throw new IllegalArgumentException("El número de escritura no puede exceder 30 caracteres");
        }
        // opcional: normalizamos en el objeto
        escritura.setNroEscritura(nro);

        // fecha: obligatoria y no futura
        LocalDate fecha = escritura.getFecha();
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la escritura es obligatoria");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de la escritura no puede ser futura");
        }

        // notaria: opcional, trimmed, longitud
        String notaria = escritura.getNotaria();
        if (notaria != null) {
            notaria = notaria.trim();
            if (notaria.length() > 120) {
                throw new IllegalArgumentException("El nombre de la notaría no puede exceder 120 caracteres");
            }
            escritura.setNotaria(notaria);
        }

        // tomo: opcional, trimmed, longitud
        String tomo = escritura.getTomo();
        if (tomo != null) {
            tomo = tomo.trim();
            if (tomo.length() > 10) {
                throw new IllegalArgumentException("El tomo no puede exceder 10 caracteres");
            }
            escritura.setTomo(tomo);
        }

        // folio: opcional, trimmed, longitud
        String folio = escritura.getFolio();
        if (folio != null) {
            folio = folio.trim();
            if (folio.length() > 10) {
                throw new IllegalArgumentException("El folio no puede exceder 10 caracteres");
            }
            escritura.setFolio(folio);
        }

        // observaciones: opcional, allow trimmed, máximo 255
        String obs = escritura.getObservaciones();
        if (obs != null) {
            obs = obs.trim();
            if (obs.length() > 255) {
                throw new IllegalArgumentException("Las observaciones no pueden exceder 255 caracteres");
            }
            escritura.setObservaciones(obs);
        }
    }


}

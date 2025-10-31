package Models;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad que representa una escritura notarial asociada a una propiedad.
 * Hereda de Base para obtener los campos id y eliminado.
 *
 * Relación con Propiedad:
 * - Una EscrituraNotarial pertenece a una única Propiedad (relación 1:1 desde Propiedad)
 * - Una Propiedad puede tener una EscrituraNotarial asociada
 *
 * Tabla BD: escrituras_notariales
 * Campos:
 * - id: BIGINT AUTO_INCREMENT PRIMARY KEY (heredado de Base)
 * - eliminado: BOOLEAN DEFAULT FALSE (baja lógica, heredado de Base)
 * - nroEscritura: VARCHAR(30) UNIQUE → Número único de la escritura
 * - fecha: DATE NOT NULL → Fecha de la escritura
 * - notaria: VARCHAR(120) → Nombre de la notaría donde se realizó
 * - tomo: VARCHAR(10) → Tomo donde se registró la escritura
 * - folio: VARCHAR(10) → Folio donde se registró la escritura
 * - observaciones: VARCHAR(255) → Notas u observaciones adicionales
 */
public class EscrituraNotarial extends Base {

    /**
     * Número único de la escritura. Debe ser único en el sistema.
     */
    private String nroEscritura;

    /**
     * Fecha en que se realizó la escritura. Requerido, no puede ser null.
     */
    private LocalDate fecha;

    /**
     * Nombre de la notaría donde se realizó la escritura.
     */
    private String notaria;

    /**
     * Tomo donde se registró la escritura.
     */
    private String tomo;

    /**
     * Folio donde se registró la escritura.
     */
    private String folio;

    /**
     * Observaciones adicionales sobre la escritura.
     */
    private String observaciones;

    /**
     * Constructor por defecto para crear una escritura nueva sin ID.
     */
    public EscrituraNotarial() {
    }

    /**
     * Constructor completo para reconstruir una EscrituraNotarial desde la BD.
     * Usado por EscrituraNotarialDAO al mapear ResultSet.
     */
    public EscrituraNotarial(String nroEscritura, LocalDate fecha, String notaria, String tomo, String folio, String observaciones, int id, boolean eliminado) {
        super(id, eliminado);
        this.nroEscritura = nroEscritura;
        this.fecha = fecha;
        this.notaria = notaria;
        this.tomo = tomo;
        this.folio = folio;
        this.observaciones = observaciones;
    }

    /**
     * Constructor simplificado para crear una nueva EscrituraNotarial sin ID asignado.
     */
    public EscrituraNotarial(String nroEscritura, LocalDate fecha, String notaria, String tomo, String folio, String observaciones) {
        this.nroEscritura = nroEscritura;
        this.fecha = fecha;
        this.notaria = notaria;
        this.tomo = tomo;
        this.folio = folio;
        this.observaciones = observaciones;
    }

    public String getNroEscritura() {
        return nroEscritura;
    }

    /**
     * Establece el número único de la escritura. Validación: no puede ser null ni repetido en el sistema.
     */
    public void setNroEscritura(String nroEscritura) {
        this.nroEscritura = nroEscritura;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Establece la fecha de la escritura. Validación: no puede ser null.
     */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getNotaria() {
        return notaria;
    }

    /**
     * Establece el nombre de la notaría donde se realizó la escritura.
     */
    public void setNotaria(String notaria) {
        this.notaria = notaria;
    }

    public String getTomo() {
        return tomo;
    }

    /**
     * Establece el tomo donde se registró la escritura.
     */
    public void setTomo(String tomo) {
        this.tomo = tomo;
    }

    public String getFolio() {
        return folio;
    }

    /**
     * Establece el folio donde se registró la escritura.
     */
    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    /**
     * Establece observaciones adicionales sobre la escritura. Puede ser null si no hay comentarios.
     */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /**
     * Genera una representación en String de la escritura notarial.
     * Incluye todos los campos, incluyendo id y eliminado heredados de Base.
     *
     * @return Cadena con la información completa de la escritura notarial.
     */
    @Override
    public String toString() {
        return "EscrituraNotarial{" +
                "id=" + getId() +
                ", eliminado=" + isEliminado() +
                ", nroEscritura='" + nroEscritura + '\'' +
                ", fecha=" + fecha +
                ", notaria='" + notaria + '\'' +
                ", tomo='" + tomo + '\'' +
                ", folio='" + folio + '\'' +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }

    /**
     * Compara dos escrituras notariales por igualdad SEMÁNTICA.
     * Se consideran iguales si todos los campos relevantes coinciden.
     * Nota: Se incluyen todos los campos, incluyendo observaciones, pero NO se compara eliminado.
     *
     * @param o Objeto a comparar
     * @return true si las escrituras son iguales
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EscrituraNotarial escritura = (EscrituraNotarial) o;
        return Objects.equals(nroEscritura, escritura.nroEscritura) &&
                Objects.equals(fecha, escritura.fecha) &&
                Objects.equals(notaria, escritura.notaria) &&
                Objects.equals(tomo, escritura.tomo) &&
                Objects.equals(folio, escritura.folio) &&
                Objects.equals(observaciones, escritura.observaciones);
    }


    /**
     * Genera un código hash consistente con equals().
     *
     * @return Código hash de la escritura notarial.
     */
    @Override
    public int hashCode() {
        return Objects.hash(nroEscritura, fecha, notaria, tomo, folio, observaciones);
    }
}

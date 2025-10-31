package Models;

import Enums.Destino;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entidad que representa una propiedad dentro del sistema. Hereda de Base para
 * obtener los campos id y eliminado.
 *
 * Relación con EscrituraNotarial: - Una Propiedad tiene una única
 * EscrituraNotarial (relación 1:1) - Una EscrituraNotarial pertenece a una sola
 * Propiedad
 *
 * Tabla BD: propiedades Campos: - id: BIGINT AUTO_INCREMENT PRIMARY KEY
 * (heredado de Base) - eliminado: BOOLEAN DEFAULT FALSE (baja lógica, heredado
 * de Base) - padronCatastral: VARCHAR(30) NOT NULL UNIQUE → Identificador único
 * de la propiedad - direccion: VARCHAR(150) NOT NULL → Dirección física de la
 * propiedad - superficieM2: DECIMAL(10,2) NOT NULL → Superficie total en metros
 * cuadrados - destino: ENUM('RES', 'COM') → Define el uso de la propiedad (RES
 * = Residencial, COM = Comercial) - antiguedad: INT → Años de antigüedad de la
 * construcción - escrituraNotarial: EscrituraNotarial → Relación 1:1 con la
 * entidad EscrituraNotarial
 */
public class Propiedad extends Base {

    /**
     * Padrón catastral único que identifica la propiedad. No puede ser null ni
     * repetido.
     */
    private String padronCatastral;

    /**
     * Dirección física de la propiedad. Requerido, no puede ser null ni vacío.
     */
    private String direccion;

    /**
     * Superficie total en metros cuadrados. Requerido, no puede ser null.
     */
    private BigDecimal superficieM2;

    /**
     * Destino de la propiedad: RES (residencial) o COM (comercial).
     */
    private Destino destino;

    /**
     * Antigüedad de la construcción en años. Puede ser 0 si es nueva.
     */
    private int antiguedad;

    /**
     * Escritura notarial asociada a la propiedad. Relación 1:1 con
     * EscrituraNotarial. Puede ser null si aún no fue registrada.
     */
    private EscrituraNotarial escrituraNotarial;

    /**
     * Constructor por defecto para crear una propiedad nueva sin ID.
     */
    public Propiedad() {
    }

    /**
     * Constructor completo para reconstruir una Propiedad desde la BD. Usado
     * por PropiedadDAO al mapear ResultSet.
     */
    public Propiedad(String padronCatrastal, String direccion, BigDecimal superficieM2, Destino destino, int antiguedad, EscrituraNotarial escituraNotarial, int id, boolean eliminado) {
        super(id, eliminado);
        this.padronCatastral = padronCatrastal;
        this.direccion = direccion;
        this.superficieM2 = superficieM2;
        this.destino = destino;
        this.antiguedad = antiguedad;
        this.escrituraNotarial = escituraNotarial;
    }

    /**
     * Constructor simplificado para crear una nueva Propiedad sin ID asignado.
     */
    public Propiedad(String padronCatrastal, String direccion, BigDecimal superficieM2, Destino destino, int antiguedad, EscrituraNotarial escituraNotarial) {
        this.padronCatastral = padronCatrastal;
        this.direccion = direccion;
        this.superficieM2 = superficieM2;
        this.destino = destino;
        this.antiguedad = antiguedad;
        this.escrituraNotarial = escituraNotarial;
    }

    public String getPadronCatastral() {
        return padronCatastral;
    }

    /**
     * Establece el padrón catastral único de la propiedad. Validación: no puede
     * ser null, vacío ni repetido.
     */
    public void setPadronCatastral(String padronCatastral) {
        this.padronCatastral = padronCatastral;
    }

    public String getDireccion() {
        return direccion;
    }

    /**
     * Establece la dirección física de la propiedad. Validación: no puede ser
     * null ni vacío.
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public BigDecimal getSuperficieM2() {
        return superficieM2;
    }

    /**
     * Establece la superficie total de la propiedad (en m²). Validación: debe
     * ser mayor a 0.
     */
    public void setSuperficieM2(BigDecimal superficieM2) {
        this.superficieM2 = superficieM2;
    }

    public Destino getDestino() {
        return destino;
    }

    /**
     * Define el destino de la propiedad. Puede ser RES (residencial) o COM
     * (comercial).
     */
    public void setDestino(Destino destino) {
        this.destino = destino;
    }

    public int getAntiguedad() {
        return antiguedad;
    }

    /**
     * Establece la antigüedad de la propiedad (en años). Puede ser 0 si es una
     * propiedad nueva.
     */
    public void setAntiguedad(int antiguedad) {
        this.antiguedad = antiguedad;
    }

    public EscrituraNotarial getEscrituraNotarial() {
        return escrituraNotarial;
    }

    /**
     * Asocia o desasocia una escritura notarial a la propiedad. Puede ser null
     * si no está registrada.
     */
    public void setEscrituraNotarial(EscrituraNotarial escrituraNotarial) {
        this.escrituraNotarial = escrituraNotarial;
    }

    /**
     * Genera una representación en String de la propiedad.
     * Incluye todos los campos, incluyendo id y eliminado heredados de Base
     * y la escritura notarial asociada.
     *
     * @return Cadena con la información completa de la propiedad.
     */
    @Override
    public String toString() {
        return "Propiedad{" + "padronCatrastal=" + padronCatastral + ", direccion=" + direccion + ", superficieM2=" + superficieM2 + ", destino=" + destino + ", antiguedad=" + antiguedad + ", escrituraNotarial=" + escrituraNotarial + '}';
    }

    /**
     * Compara dos propiedades por igualdad SEMÁNTICA.
     * Dos propiedades son iguales si todos sus atributos significativos coinciden.
     * Nota: NO se compara por ID, permitiendo detectar duplicados de datos.
     *
     * @param o Objeto a comparar
     * @return true si las propiedades son iguales en sus atributos
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Propiedad propiedad = (Propiedad) o;
        return antiguedad == propiedad.antiguedad &&
                Objects.equals(padronCatastral, propiedad.padronCatastral) &&
                Objects.equals(direccion, propiedad.direccion) &&
                Objects.equals(superficieM2, propiedad.superficieM2) &&
                destino == propiedad.destino &&
                Objects.equals(escrituraNotarial, propiedad.escrituraNotarial);
    }

    /**
     * Calcula el hash code basado en los atributos significativos.
     * Consistente con equals(): propiedades con mismos datos tendrán el mismo hash.
     *
     * @return Hash code de la propiedad
     */
    @Override
    public int hashCode() {
        return Objects.hash(padronCatastral, direccion, superficieM2, destino, antiguedad, escrituraNotarial);

}

}

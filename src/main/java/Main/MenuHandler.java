package Main;

import Enums.Destino;
import Models.EscrituraNotarial;
import Models.Propiedad;
import Service.EscrituraNotarialServiceImpl;
import Service.PropiedadServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Controlador de las operaciones del menú para Propiedad / EscrituraNotarial.
 * Gestiona toda la lógica de interacción con el usuario para operaciones CRUD y
 * de asociación entre Propiedad y EscrituraNotarial.
 *
 * Responsabilidades: - Capturar entrada del usuario desde consola (Scanner) -
 * Validar entrada básica (conversión de tipos, valores vacíos) - Invocar
 * servicios de negocio (PropiedadService, EscrituraNotarialService) - Mostrar
 * resultados y mensajes de error al usuario
 *
 * IMPORTANTE: Este handler NO contiene lógica de negocio. Todas las
 * validaciones importantes están en la capa Service.
 */
public class MenuHandler {

    private final Scanner scanner;
    private final PropiedadServiceImpl propiedadService;
    private final EscrituraNotarialServiceImpl escrituraService;

    public MenuHandler(Scanner scanner,
                       PropiedadServiceImpl propiedadService,
                       EscrituraNotarialServiceImpl escrituraService) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner no puede ser null");
        }
        if (propiedadService == null) {
            throw new IllegalArgumentException("PropiedadService no puede ser null");
        }
        if (escrituraService == null) {
            throw new IllegalArgumentException("EscrituraService no puede ser null");
        }

        this.scanner = scanner;
        this.propiedadService = propiedadService;
        this.escrituraService = escrituraService;
    }

    /**
     * Opción 1: Crear propiedad (opcionalmente asociar una escritura
     * existente).
     *
     * Flujo: - Captura padron, direccion, superficie, destino, antiguedad -
     * Pregunta si desea asociar una escritura existente (ID) o dejarla null -
     * Crea Propiedad y delega a propiedadService.insertar()
     */
    public void crearPropiedad() {
        try {
            System.out.print("Padrón catastral: ");
            String padron = scanner.nextLine().trim();

            System.out.print("Dirección: ");
            String direccion = scanner.nextLine().trim();

            System.out.print("Superficie (m2) (ej: 123.45): ");
            String supStr = scanner.nextLine().trim();
            BigDecimal superficie = new BigDecimal(supStr);

            System.out.print("Destino (RES/COM) (Enter para null): ");
            String destinoStr = scanner.nextLine().trim();
            Destino destino = null;
            if (!destinoStr.isEmpty()) {
                try {
                    destino = Destino.valueOf(destinoStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.out.println("Destino inválido. Usando null.");
                    destino = null;
                }
            }

            System.out.print("Antigüedad (años, Enter para 0): ");
            String antigStr = scanner.nextLine().trim();
            int antig = antigStr.isEmpty() ? 0 : Integer.parseInt(antigStr);

            // Asociar escritura opcional
            EscrituraNotarial escritura = null;
            System.out.print("¿Desea asociar una escritura existente? (s/n): ");
            if (scanner.nextLine().equalsIgnoreCase("s")) {
                System.out.print("ID de la escritura a asociar: ");
                int idEscritura = Integer.parseInt(scanner.nextLine());
                escritura = escrituraService.getById(idEscritura);
                if (escritura == null) {
                    System.out.println("Escritura no encontrada. La propiedad se creará sin asociación.");
                    escritura = null;
                }
            }

            Propiedad propiedad = new Propiedad();
            propiedad.setPadronCatastral(padron);
            propiedad.setDireccion(direccion);
            propiedad.setSuperficieM2(superficie);
            propiedad.setDestino(destino);
            propiedad.setAntiguedad(antig);
            propiedad.setEscrituraNotarial(escritura);

            propiedadService.insertar(propiedad);
            System.out.println("Propiedad creada con ID: " + propiedad.getId());
        } catch (NumberFormatException nfe) {
            System.err.println("Entrada numerica invalida: " + nfe.getMessage());
        } catch (Exception e) {
            System.err.println("Error al crear propiedad: " + e.getMessage());
        }
    }

    /**
     * Opción 2: Listar propiedades (todas o buscar por padrón/dirección).
     *
     * Submenu simple: (1) Listar todas, (2) Buscar por texto
     */
    public void listarPropiedades() {
        try {
            System.out.print("¿Desea (1) listar todos o (2) buscar por padrón/dirección? Ingrese opción: ");
            int subop = Integer.parseInt(scanner.nextLine());

            List<Propiedad> props;
            if (subop == 1) {
                props = propiedadService.getAll();
            } else if (subop == 2) {
                System.out.print("Ingrese texto a buscar: ");
                String filtro = scanner.nextLine().trim();
                // Supongo que propiedadService tiene un método de búsqueda; si no existe usar getAll() y filtrar aquí.
                // Aquí llamo getAll() y filtro en memoria como fallback.
                props = propiedadService.getAll();
                props.removeIf(p -> {
                    boolean matchPadron = p.getPadronCatastral() != null && p.getPadronCatastral().contains(filtro);
                    boolean matchDir = p.getDireccion() != null && p.getDireccion().contains(filtro);
                    return !(matchPadron || matchDir);
                });
            } else {
                System.out.println("Opción inválida.");
                return;
            }

            if (props.isEmpty()) {
                System.out.println("No se encontraron propiedades.");
                return;
            }

            for (Propiedad p : props) {
                System.out.println("ID: " + p.getId()
                        + ", Padrón: " + p.getPadronCatastral()
                        + ", Dirección: " + p.getDireccion()
                        + ", Sup(m2): " + p.getSuperficieM2()
                        + ", Destino: " + (p.getDestino() != null ? p.getDestino() : "N/A")
                        + ", Antigüedad: " + p.getAntiguedad()
                        + ", Escritura ID: " + (p.getEscrituraNotarial() != null ? p.getEscrituraNotarial().getId() : "N/A")
                );
            }
        } catch (Exception e) {
            System.err.println("Error al listar propiedades: " + e.getMessage());
        }
    }

    /**
     * Opción 3: Actualizar propiedad existente.
     *
     * Patrón "Enter para mantener":
     */
    public void actualizarPropiedad() {
        try {
            System.out.print("ID de la propiedad a actualizar: ");
            int id = Integer.parseInt(scanner.nextLine());
            Propiedad p = propiedadService.getById(id);
            if (p == null) {
                System.out.println("Propiedad no encontrada.");
                return;
            }

            System.out.print("Nuevo padrón (actual: " + p.getPadronCatastral() + ", Enter para mantener): ");
            String padron = scanner.nextLine().trim();
            if (!padron.isEmpty()) {
                p.setPadronCatastral(padron);
            }

            System.out.print("Nueva dirección (actual: " + p.getDireccion() + ", Enter para mantener): ");
            String direccion = scanner.nextLine().trim();
            if (!direccion.isEmpty()) {
                p.setDireccion(direccion);
            }

            System.out.print("Nueva superficie (actual: " + p.getSuperficieM2() + ", Enter para mantener): ");
            String supStr = scanner.nextLine().trim();
            if (!supStr.isEmpty()) {
                p.setSuperficieM2(new BigDecimal(supStr));
            }

            System.out.print("Nuevo destino (RES/COM) (actual: " + (p.getDestino() != null ? p.getDestino() : "N/A") + ", Enter para mantener/null): ");
            String destinoStr = scanner.nextLine().trim();
            if (!destinoStr.isEmpty()) {
                try {
                    p.setDestino(Destino.valueOf(destinoStr.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    System.out.println("Destino inválido, se mantiene el valor actual.");
                }
            }

            System.out.print("Nueva antigüedad (actual: " + p.getAntiguedad() + ", Enter para mantener): ");
            String antigStr = scanner.nextLine().trim();
            if (!antigStr.isEmpty()) {
                p.setAntiguedad(Integer.parseInt(antigStr));
            }

            // Manejo asociación/desasociación de escritura opcional
            System.out.print("¿Desea (1) cambiar/actualizar asociación de escritura, (2) mantener actual? Ingrese opción: ");
            String opt = scanner.nextLine().trim();
            if ("1".equals(opt)) {
                System.out.print("Ingrese ID de escritura para asociar (0 para desasociar): ");
                int idEsc = Integer.parseInt(scanner.nextLine());
                if (idEsc <= 0) {
                    p.setEscrituraNotarial(null);
                } else {
                    EscrituraNotarial esc = escrituraService.getById(idEsc);
                    if (esc == null) {
                        System.out.println("Escritura no encontrada. Se mantiene la asociación actual.");
                    } else {
                        p.setEscrituraNotarial(esc);
                    }
                }
            }

            propiedadService.actualizar(p);
            System.out.println("Propiedad actualizada exitosamente.");
        } catch (NumberFormatException nfe) {
            System.err.println("Entrada numérica inválida: " + nfe.getMessage());
        } catch (Exception e) {
            System.err.println("Error al actualizar propiedad: " + e.getMessage());
        }
    }

    /**
     * Opción 4: Eliminar propiedad (soft delete).
     */
    public void eliminarPropiedad() {
        try {
            System.out.print("ID de la propiedad a eliminar: ");
            int id = Integer.parseInt(scanner.nextLine());
            propiedadService.eliminar(id);
            System.out.println("Propiedad eliminada exitosamente.");
        } catch (Exception e) {
            System.err.println("Error al eliminar propiedad: " + e.getMessage());
        }
    }

    /**
     * Opción 5: Crear escritura notarial.
     */
    public void crearEscritura() {
        try {
            EscrituraNotarial e = crearEscrituraDesdeInput();
            escrituraService.insertar(e);
            System.out.println("Escritura creada con ID: " + e.getId());
        } catch (NumberFormatException nfe) {
            System.err.println("Entrada numérica inválida: " + nfe.getMessage());
        } catch (Exception ex) {
            System.err.println("Error al crear escritura: " + ex.getMessage());
        }
    }

    /**
     * Opción 6: Listar escrituras notariales.
     */
    public void listarEscrituras() {
        try {
            List<EscrituraNotarial> list = escrituraService.getAll();
            if (list.isEmpty()) {
                System.out.println("No se encontraron escrituras.");
                return;
            }
            for (EscrituraNotarial e : list) {
                System.out.println("ID: " + e.getId()
                        + ", Nro: " + e.getNroEscritura()
                        + ", Fecha: " + e.getFecha()
                        + ", Notaría: " + e.getNotaria()
                        + ", Tomo: " + e.getTomo()
                        + ", Folio: " + e.getFolio()
                );
            }
        } catch (Exception e) {
            System.err.println("Error al listar escrituras: " + e.getMessage());
        }
    }

    /**
     * Opción 7: Actualizar escritura notarial.
     */
    public void actualizarEscritura() {
        try {
            System.out.print("ID de la escritura a actualizar: ");
            int id = Integer.parseInt(scanner.nextLine());
            EscrituraNotarial e = escrituraService.getById(id);
            if (e == null) {
                System.out.println("Escritura no encontrada.");
                return;
            }

            System.out.print("Nuevo nro de escritura (actual: " + e.getNroEscritura() + ", Enter para mantener): ");
            String nro = scanner.nextLine().trim();
            if (!nro.isEmpty()) {
                e.setNroEscritura(nro);
            }

            System.out.print("Nueva fecha (YYYY-MM-DD) (actual: " + e.getFecha() + ", Enter para mantener): ");
            String fechaStr = scanner.nextLine().trim();
            if (!fechaStr.isEmpty()) {
                e.setFecha(LocalDate.parse(fechaStr));
            }

            System.out.print("Nueva notaría (actual: " + e.getNotaria() + ", Enter para mantener): ");
            String notaria = scanner.nextLine().trim();
            if (!notaria.isEmpty()) {
                e.setNotaria(notaria);
            }

            System.out.print("Nuevo tomo (actual: " + e.getTomo() + ", Enter para mantener): ");
            String tomo = scanner.nextLine().trim();
            if (!tomo.isEmpty()) {
                e.setTomo(tomo);
            }

            System.out.print("Nuevo folio (actual: " + e.getFolio() + ", Enter para mantener): ");
            String folio = scanner.nextLine().trim();
            if (!folio.isEmpty()) {
                e.setFolio(folio);
            }

            System.out.print("Nuevas observaciones (Enter para mantener): ");
            String obs = scanner.nextLine().trim();
            if (!obs.isEmpty()) {
                e.setObservaciones(obs);
            }

            escrituraService.actualizar(e);
            System.out.println("Escritura actualizada exitosamente.");
        } catch (Exception ex) {
            System.err.println("Error al actualizar escritura: " + ex.getMessage());
        }
    }

    /**
     * Opción 8: Eliminar escritura notarial (soft delete).
     *
     * Nota: No desasocia automáticamente de propiedades; la BD/servicio debe
     * garantizar integridad según reglas.
     */
    public void eliminarEscritura() {
        try {
            System.out.print("ID de la escritura a eliminar: ");
            int id = Integer.parseInt(scanner.nextLine());
            escrituraService.eliminar(id);
            System.out.println("Escritura eliminada exitosamente.");
        } catch (Exception e) {
            System.err.println("Error al eliminar escritura: " + e.getMessage());
        }
    }

    /**
     * Opción 9: Asociar una escritura existente a una propiedad.
     *
     * Flujo seguro: - Solicita ID de propiedad e ID de escritura - Verifica
     * existencia de ambos - Asocia estableciendo escritura en la propiedad y
     * actualizando la propiedad
     */
    public void asociarEscrituraAPropiedad() {
        try {
            System.out.print("ID de la propiedad: ");
            int idProp = Integer.parseInt(scanner.nextLine());
            Propiedad p = propiedadService.getById(idProp);
            if (p == null) {
                System.out.println("Propiedad no encontrada.");
                return;
            }

            System.out.print("ID de la escritura a asociar: ");
            int idEsc = Integer.parseInt(scanner.nextLine());
            EscrituraNotarial e = escrituraService.getById(idEsc);
            if (e == null) {
                System.out.println("Escritura no encontrada.");
                return;
            }

            p.setEscrituraNotarial(e);
            propiedadService.actualizar(p);
            System.out.println("Escritura asociada correctamente.");
        } catch (Exception ex) {
            System.err.println("Error al asociar escritura: " + ex.getMessage());
        }
    }

    /**
     * Opción 10: Desasociar escritura de propiedad (establece escritura_null).
     */
    public void desasociarEscrituraDePropiedad() {
        try {
            System.out.print("ID de la propiedad: ");
            int idProp = Integer.parseInt(scanner.nextLine());
            Propiedad p = propiedadService.getById(idProp);
            if (p == null) {
                System.out.println("Propiedad no encontrada.");
                return;
            }

            p.setEscrituraNotarial(null);
            propiedadService.actualizar(p);
            System.out.println("Escritura desasociada correctamente.");
        } catch (Exception ex) {
            System.err.println("Error al desasociar escritura: " + ex.getMessage());
        }
    }

    /* ----------------- Métodos auxiliares ----------------- */
    /**
     * Crea una EscrituraNotarial leyendo datos desde consola (sin persistir).
     */
    private EscrituraNotarial crearEscrituraDesdeInput() {
        System.out.print("Número de escritura: ");
        String nro = scanner.nextLine().trim();

        System.out.print("Fecha (YYYY-MM-DD): ");
        LocalDate fecha = LocalDate.parse(scanner.nextLine().trim());

        System.out.print("Notaría (Enter para dejar vacía): ");
        String notaria = scanner.nextLine().trim();

        System.out.print("Tomo (Enter para dejar vacío): ");
        String tomo = scanner.nextLine().trim();

        System.out.print("Folio (Enter para dejar vacío): ");
        String folio = scanner.nextLine().trim();

        System.out.print("Observaciones (Enter para dejar vacío): ");
        String obs = scanner.nextLine().trim();

        EscrituraNotarial e = new EscrituraNotarial();
        e.setNroEscritura(nro);
        e.setFecha(fecha);
        e.setNotaria(notaria.isEmpty() ? null : notaria);
        e.setTomo(tomo.isEmpty() ? null : tomo);
        e.setFolio(folio.isEmpty() ? null : folio);
        e.setObservaciones(obs.isEmpty() ? null : obs);
        return e;
    }
}

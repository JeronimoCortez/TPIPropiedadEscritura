package Main;

import Dao.EscrituraNotarialDAO;
import Dao.PropiedadDAO;
import Service.EscrituraNotarialServiceImpl;
import Service.PropiedadServiceImpl;
import java.util.Scanner;

/**
 * Orquestador principal del menú de la aplicación para las entidades Propiedad
 * y EscrituraNotarial.
 *
 * Responsabilidades: - Crear y gestionar el Scanner único (evita múltiples
 * instancias de System.in) - Inicializar toda la cadena de dependencias (DAOs →
 * Services → MenuHandlerPropiedad) - Ejecutar el loop principal del menú
 * específico para Propiedad / EscrituraNotarial - Manejar la selección de
 * opciones y delegarlas al MenuHandlerPropiedad - Cerrar recursos al salir
 * (Scanner)
 *
 * Patrón: Application Controller + Dependency Injection manual
 *
 * IMPORTANTE: Esta clase NO tiene lógica de negocio ni de UI. Solo coordina y
 * delega.
 */
public class AppMenu {

    /**
     * Scanner único compartido por toda la aplicación.
     */
    private final Scanner scanner;

    /**
     * Handler que ejecuta las operaciones del menú para
     * Propiedad/EscrituraNotarial. Debe implementarse como MenuHandlerPropiedad
     * (equivalente a MenuHandler).
     */
    private final MenuHandler menuHandler;

    /**
     * Flag que controla el loop principal del menú.
     */
    private boolean running;

    /**
     * Constructor que inicializa la aplicación.
     *
     * Flujo de inicialización: 1. Crea Scanner único para toda la aplicación 2.
     * Crea cadena de dependencias (DAOs → Services) mediante createServices()
     * 3. Crea MenuHandlerPropiedad con Scanner y los servicios 4. Setea
     * running=true para iniciar el loop
     */
    public AppMenu() {
        this.scanner = new Scanner(System.in);
        // Creamos servicios y handler
        EscrituraNotarialServiceImpl escrituraService = createEscrituraService();
        PropiedadServiceImpl propiedadService = createPropiedadService(escrituraService);
        this.menuHandler = new MenuHandler(scanner, propiedadService, escrituraService);
        this.running = true;
    }

    /**
     * Punto de entrada de la aplicación Java para el menú de
     * Propiedad/EscrituraNotarial.
     *
     * @param args Argumentos de línea de comandos (no usados)
     */
    public static void main(String[] args) {
        AppMenu app = new AppMenu();
        app.run();
    }

    /**
     * Loop principal del menú.
     *
     * Muestra el menú, lee la opción del usuario y delega su procesamiento.
     * Captura entradas no numéricas y permite reintentos.
     */
    public void run() {
        while (running) {
            try {
                MenuDisplay.mostrarMenuPrincipal(); // equivalente específico para propiedades
                int opcion = Integer.parseInt(scanner.nextLine());
                processOption(opcion);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, ingrese un número.");
            }
        }
        scanner.close();
    }

    /**
     * Procesa la opción seleccionada por el usuario y delega a
     * MenuHandlerPropiedad.
     *
     * Opciones sugeridas (adaptalas si tenés otro orden en
     * MenuDisplayPropiedad): 1 → Crear propiedad (con opción de asociar
     * escritura) 2 → Listar propiedades 3 → Actualizar propiedad 4 → Eliminar
     * propiedad (soft delete) 5 → Crear escritura notarial 6 → Listar
     * escrituras notariales 7 → Actualizar escritura notarial 8 → Eliminar
     * escritura notarial (soft delete) 9 → Asociar escritura a propiedad 10 →
     * Desasociar escritura de propiedad 0 → Salir
     *
     * @param opcion Número de opción ingresado por el usuario
     */
    private void processOption(int opcion) {
        switch (opcion) {
            case 1 ->
                    menuHandler.crearPropiedad();
            case 2 ->
                    menuHandler.listarPropiedades();
            case 3 ->
                    menuHandler.actualizarPropiedad();
            case 4 ->
                    menuHandler.eliminarPropiedad();
            case 5 ->
                    menuHandler.crearEscritura();
            case 6 ->
                    menuHandler.listarEscrituras();
            case 7 ->
                    menuHandler.actualizarEscritura();
            case 8 ->
                    menuHandler.eliminarEscritura();
            case 9 ->
                    menuHandler.asociarEscrituraAPropiedad();
            case 10 ->
                    menuHandler.desasociarEscrituraDePropiedad();
            case 0 -> {
                System.out.println("Saliendo...");
                running = false;
            }
            default ->
                    System.out.println("Opción no válida.");
        }
    }

    /**
     * Factory method que crea e inicializa el servicio de EscrituraNotarial.
     *
     * @return EscrituraNotarialServiceImpl listo para usar
     */
    private EscrituraNotarialServiceImpl createEscrituraService() {
        EscrituraNotarialDAO escrituraDAO = new EscrituraNotarialDAO();
        return new EscrituraNotarialServiceImpl(escrituraDAO);
    }

    /**
     * Factory method que crea e inicializa el servicio de Propiedad. Recibe el
     * servicio/escrituraService para que la PropiedadService pueda validar/usar
     * escrituras.
     *
     * @param escrituraService Servicio de EscrituraNotarial inyectado
     * @return PropiedadServiceImpl listo para usar
     */
    private PropiedadServiceImpl createPropiedadService(EscrituraNotarialServiceImpl escrituraService) {
        PropiedadDAO propiedadDAO = new PropiedadDAO();
        return new PropiedadServiceImpl(propiedadDAO);
    }
}

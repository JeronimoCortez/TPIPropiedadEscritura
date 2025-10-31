package Main;

/**
 * Clase utilitaria para mostrar el menú de la aplicación (Propiedad /
 * EscrituraNotarial). Solo contiene métodos estáticos de visualización (no
 * tiene estado).
 *
 * Responsabilidades: - Mostrar el menú principal con todas las opciones
 * disponibles para Propiedad y EscrituraNotarial - Formatear la salida de forma
 * consistente
 *
 * Patrón: Utility class (solo métodos estáticos, no instanciable)
 *
 * IMPORTANTE: Esta clase NO lee entrada del usuario. Solo muestra el menú.
 * AppMenuPropiedad es responsable de leer la opción.
 */
public class MenuDisplay {

    /**
     * Muestra el menú principal con todas las opciones CRUD para Propiedad y
     * EscrituraNotarial.
     *
     * Opciones de Propiedad (1-4): 1. Crear propiedad: Permite crear propiedad
     * y opcionalmente asociar una escritura existente 2. Listar propiedades:
     * Lista todas o busca por padrón/dirección 3. Actualizar propiedad:
     * Actualiza datos de la propiedad (incluye asociación/desasociación de
     * escritura) 4. Eliminar propiedad: Soft delete de propiedad (NO elimina la
     * escritura asociada)
     *
     * Opciones de EscrituraNotarial (5-8): 5. Crear escritura notarial: Inserta
     * una nueva escritura en la BD 6. Listar escrituras: Lista todas las
     * escrituras activas 7. Actualizar escritura: Actualiza datos de la
     * escritura notarial 8. Eliminar escritura: Soft delete de escritura
     * notarial
     *
     * Operaciones de asociación (9-10): 9. Asociar escritura a propiedad:
     * Vincula una escritura existente a una propiedad 10. Desasociar escritura
     * de propiedad: Quita la referencia (establece escritura_notarial_id =
     * NULL)
     *
     * Opción de salida: 0. Salir: Termina la aplicación
     *
     * Formato: - Separador visual "========= MENU PROPIEDADES =========" -
     * Lista numerada clara - Prompt "Ingrese una opción: " sin salto de línea
     * (espera input)
     *
     * Nota: Los números de opción deben corresponder al switch en
     * AppMenuPropiedad.processOption().
     */
    public static void mostrarMenuPrincipal() {
        System.out.println("\n========= MENU PROPIEDADES =========");
        System.out.println("1. Crear propiedad");
        System.out.println("2. Listar propiedades");
        System.out.println("3. Actualizar propiedad");
        System.out.println("4. Eliminar propiedad");
        System.out.println("5. Crear escritura notarial");
        System.out.println("6. Listar escrituras notariales");
        System.out.println("7. Actualizar escritura notarial");
        System.out.println("8. Eliminar escritura notarial");
        System.out.println("9. Asociar escritura a propiedad");
        System.out.println("10. Desasociar escritura de propiedad");
        System.out.println("0. Salir");
        System.out.print("Ingrese una opción: ");
    }
}

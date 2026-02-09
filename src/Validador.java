import java.util.Scanner;

public class Validador {
    private static Scanner scanner = new Scanner(System.in);

    /** Metodo para validar numeros enteros **/
    public static int pedirEntero(String mensaje) {
        int numero = 0;
        boolean valido = false;

        do {
            System.out.print(mensaje);
            if (scanner.hasNextInt()) {
                numero = scanner.nextInt();
                if (numero >= 0) { //Validar que no sean negativos
                    valido = true;
                } else {
                    System.out.println("Error: El número no puede ser negativo.");
                }
            } else {
                System.out.println("Error: Debes ingresar un número válido (no letras).");
            }
            scanner.nextLine(); // Limpiar el buffer siempre, sea error o acierto
        } while (!valido);

        return numero;
    }

    /** Metodo para validar texto cuando este se pone vacio**/
    public static String pedirTexto(String mensaje) {
        String texto = "";
        do {
            System.out.print(mensaje);
            texto = scanner.nextLine().trim(); // .trim() quita espacios al inicio y final
            if (texto.isEmpty()) {
                System.out.println("Error: El campo no puede estar vacío.");
            }
        } while (texto.isEmpty());
        return texto;
    }
}

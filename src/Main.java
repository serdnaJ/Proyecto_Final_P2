public class Main {
    public static void main(String[] args) {

        /* Problematica:
        En los laboratorios de la universidad, el control de equipos (routers, proyectores, Laptops)
         se llevan en hojas de calculo o papel. Esto causa perdidas,
         devoluciones tardias y falta de control sobre quien tiene el componente.
         */

        //conexion para SQL
        Conexion.conectar();
        // Inicializar la "Base de Datos" (Servicio)
        ServicioLaboratorio servicio = new ServicioLaboratorio();

        // Inicializar el Controlador de Menú y pasarle el servicio
        MenuControlador menu = new MenuControlador(servicio);

        // Arrancar el sistema
        menu.iniciarMenu();
    }
}
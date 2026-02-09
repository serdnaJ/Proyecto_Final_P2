import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    // Metodo para obtener la conexion
    public static Connection conectar() {
        Connection conexion = null;

        try {
            //cargamos todas las variables de entorno
            String HOST = System.getenv("HOST");
            String PORT = System.getenv("PORT");
            String DB = System.getenv("DB");
            String USUARIO = System.getenv("USUARIO");
            String PASSWORD = System.getenv("PASSWORD");
            // url dinamica
            String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB + "?sslMode=PREFERRED";

            // Conectamos usando los datos
            // Configuración de la conexión
            conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            System.out.println("Conexión a la Nube exitosa.");
        } catch (SQLException e) {
            System.out.println("Error de Conexión: " + e.getMessage());
        }
        return conexion;
    }
}

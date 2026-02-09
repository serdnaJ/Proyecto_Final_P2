import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServicioLaboratorio {
    /** unico atributo de la clase ServicioLaboratorio **/
    private List<Mueble> inventarioMuebles;


    /** Constructor de la clase Servicio Laboratorio **/

    public ServicioLaboratorio() {
        this.inventarioMuebles = new ArrayList<>();
        // cargamos los muebles (los contenedores)
        cargarMueblesDesdeBD();

        // Luego llenamos esos muebles con los equipos
        cargarEquiposDesdeBD();
    }
    /** Metodos de la clase Servicio Laboratorio **/
    //CREATE crear Muebles en SQL
    public void agregarMueble(Mueble m) {
        //Se utiliza ? para evitar la inyeccion de SQL
        String sql = "INSERT INTO muebles (id, nombre, capacidad_maxima) VALUES (?, ?, ?)";

        // El try-with-resources maneja el cierre de la conexión automáticamente mas eficiente
        try (Connection conn = Conexion.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) { //crea el formulario en la memoria

            // Verificamos si la conexión llegó bien (por si la base de datos está apagada)
            if (conn == null) {
                System.out.println(">>> Error: No hay conexión con la base de datos.");
                return;
            }

            //asignacion de valores en la SQL
            stmt.setInt(1, m.getId());
            stmt.setString(2, m.getNombre());
            stmt.setInt(3, m.getCapacidadMaxima());

            stmt.executeUpdate();

            // Solo si SQL no falló, lo agregamos a la lista local
            inventarioMuebles.add(m);
            System.out.println("Guardado en SQL correctamente.");

        } catch (SQLException e) {
            System.out.println("Error al guardar en BD: " + e.getMessage());
        }
    }

    //CREATE crea equipos
    public void guardarEquipoEnBD(Equipo equipo, int idMueble) {
        String sqlPadre = "INSERT INTO equipos (id, marca, estado, tipo_equipo, id_mueble) VALUES (?, ?, ?, ?, ?)";
        String tipo = "";

        // Detectamos qué tipo de objeto es para saber qué guardar
        if (equipo instanceof Laptop) tipo = "LAPTOP"; // instanceof reconoce a que objeto se guardan los datos
        else if (equipo instanceof Router) tipo = "ROUTER";
        else if (equipo instanceof Proyector) tipo = "PROYECTOR";

        try (Connection conn = Conexion.conectar()) {
            if (conn == null) return;

            // IMPORTANTE: Se desactiva el guardado automático para que no genere errores
            // (O se guardan las dos tablas, o no se guarda ninguna)
            conn.setAutoCommit(false);

            try {
                // Insertamos en la tabla PADRE (equipos)
                try (PreparedStatement stmt1 = conn.prepareStatement(sqlPadre)) {
                    stmt1.setInt(1, equipo.getId());
                    stmt1.setString(2, equipo.marca);
                    stmt1.setString(3, equipo.getEstado().toString());
                    stmt1.setString(4, tipo);
                    stmt1.setInt(5, idMueble);
                    stmt1.executeUpdate();
                }

                // Insertamos en la tabla HIJA correspondiente
                if (equipo instanceof Laptop) {
                    Laptop lap = (Laptop) equipo; // Convertimos (Casting)
                    String sqlHija = "INSERT INTO laptops (id_equipo, procesador, memoria_ram, sistema_operativo) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement stmt2 = conn.prepareStatement(sqlHija)) {
                        stmt2.setInt(1, lap.getId());
                        stmt2.setString(2, lap.getProcesador()); // Usa getters si son privados: lap.getProcesador()
                        stmt2.setInt(3, lap.getMemoriaRam());
                        stmt2.setString(4, lap.getSistemaOperativo());
                        stmt2.executeUpdate();
                    }
                } else if (equipo instanceof Router) {
                    Router rou = (Router) equipo;
                    String sqlHija = "INSERT INTO routers (id_equipo, numero_puertos, velocidad_mbps) VALUES (?, ?, ?)";
                    try (PreparedStatement stmt2 = conn.prepareStatement(sqlHija)) {
                        stmt2.setInt(1, rou.getId());
                        stmt2.setInt(2, rou.getNumeroPuertos());
                        stmt2.setInt(3, rou.getVelocidadMbps());
                        stmt2.executeUpdate();
                    }
                } else if (equipo instanceof Proyector) {
                    Proyector pro = (Proyector) equipo;
                    String sqlHija = "INSERT INTO proyectores (id_equipo, lumens, resolucion) VALUES (?, ?, ?)";
                    try (PreparedStatement stmt2 = conn.prepareStatement(sqlHija)) {
                        stmt2.setInt(1, pro.getId());
                        stmt2.setInt(2, pro.getLumens());
                        stmt2.setString(3, pro.getResolucion());
                        stmt2.executeUpdate();
                    }
                }

                // Confirmamos los cambios
                conn.commit();
                System.out.println("Equipo (y sus detalles) guardado en BD exitosamente.");

            } catch (SQLException e) {
                // Si algo falló
                conn.rollback(); // vuelve hacia atras y no afecta los cambios
                System.out.println("Error grave: Se canceló el guardado. " + e.getMessage());
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
    // Registro de prestamo de equipos
    // CREATE Y UPDATE de la BD
    // crea el historial y actualiza el estado del equipo
    public void registrarPrestamo(int idEquipo, String nombreUsuario, String codigoUsuario) {
        String sqlInsert = "INSERT INTO prestamos (id_equipo, nombre_usuario, codigo_usuario, fecha_prestamo) VALUES (?, ?, ?, NOW())";
        String sqlUpdate = "UPDATE equipos SET estado = 'PRESTADO' WHERE id = ?";

        try (Connection conn = Conexion.conectar()) {
            if (conn == null) return;

            // Iniciamos transacción
            conn.setAutoCommit(false);

            try {
                // 1. CREATE: Guardamos la persona que se lleva el equipo
                try (PreparedStatement stmt1 = conn.prepareStatement(sqlInsert)) {
                    stmt1.setInt(1, idEquipo);
                    stmt1.setString(2, nombreUsuario);
                    stmt1.setString(3, codigoUsuario);
                    stmt1.executeUpdate();
                }

                // 2. UPDATE: Actualizamos el estado del equipo
                try (PreparedStatement stmt2 = conn.prepareStatement(sqlUpdate)) {
                    stmt2.setInt(1, idEquipo);
                    int filas = stmt2.executeUpdate();
                    // valida si el equipo existe o no
                    if (filas == 0) {
                        throw new SQLException("El equipo no existe, no se puede prestar.");
                    }
                }
                conn.commit();
                System.out.println(">>> Préstamo registrado con éxito a: " + nombreUsuario);

            } catch (SQLException e) {
                conn.rollback(); // Si falla entonces se elimina
                System.out.println("Error en la transacción: " + e.getMessage());
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }



    // READ muebles del SQL
    private void cargarMueblesDesdeBD() {
        String sql = "SELECT * FROM muebles";

        try (Connection conn = Conexion.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (conn == null) return;

            //recorre fila por fila la tabla de resultados
            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                int capacidad = rs.getInt("capacidad_maxima");

                Mueble muebleRecuperado = new Mueble(id, nombre, capacidad);
                inventarioMuebles.add(muebleRecuperado);
            }
            if (!inventarioMuebles.isEmpty()) {
                System.out.println("Se cargaron " + inventarioMuebles.size() + " muebles desde la Base de Datos.");
            }

        } catch (SQLException e) {
            System.out.println("Error al cargar datos: " + e.getMessage());
        } catch (NullPointerException e) {
            System.out.println("Error: La conexión es nula.");
        }
    }

    /** metodo getter para que pueda leer la lista **/
    public List<Mueble> getInventarioMuebles() {
        return inventarioMuebles;
    }

    // Muestra la estructura del inventario total
    public void imprimirInventarioTotal() {
        System.out.println("\n=== INVENTARIO GENERAL ===");
        if (inventarioMuebles.isEmpty()) {
            System.out.println("(El inventario está vacío)");
        }
        for (Mueble m : inventarioMuebles) {
            System.out.println("------------------------------------------------");
            System.out.println("UBICACIÓN: " + m.getNombre() + " (ID: " + m.getId() + ")");
            System.out.println("Ocupación: " + m.getPorcentajeOcupacion() + "%");

            if (m.getListaEquipos().isEmpty()) {
                System.out.println("  (Sin equipos registrados aún)");
            } else {
                // se aplica polimorfismo para para imprimir detalles tecnicos segun el equipo
                for (Equipo e : m.getListaEquipos()) {
                    System.out.println("  -> [" + e.getId() + "] " + e.getDetallesTecnicos() + " | Estado: " + e.getEstado());
                }
            }
        }
        System.out.println("------------------------------------------------");
    }

    // READ cargar equipos desde el DB

    private void cargarEquiposDesdeBD() {
        // Unir Equipos y Laptops en una tabla conjunta
        String sqlLap = "SELECT * FROM equipos e JOIN laptops l ON e.id = l.id_equipo";
        try (Connection conn = Conexion.conectar();
             PreparedStatement stmt = conn.prepareStatement(sqlLap);
             ResultSet rs = stmt.executeQuery()) { // leer datos

            while (rs.next()) {
                // Recuperamos datos básicos del equipo
                int id = rs.getInt("id");
                String marca = rs.getString("marca");
                int idMueble = rs.getInt("id_mueble");
                String estadoTexto = rs.getString("estado"); // Viene como texto "DISPONIBLE"

                // Recuperamos datos específicos de Laptop
                String proc = rs.getString("procesador");
                int ram = rs.getInt("memoria_ram");
                String os = rs.getString("sistema_operativo");

                // Reconstruimos el objeto en memoria (se une los dos)
                Laptop lap = new Laptop(id, marca, proc, ram, os);

                // Restauramos su estado original (Convertimos texto SQL a Enum)
                lap.setEstado(EstadoEnum.valueOf(estadoTexto));

                // Lo guardamos en su mueble correspondiente
                colocarEquipoEnSuMueble(lap, idMueble);
            }
        } catch (SQLException e) {
            System.out.println("Error cargando Laptops: " + e.getMessage());
        }

        // READ cargar Routers desde el BD
        String sqlRou = "SELECT * FROM equipos e JOIN routers r ON e.id = r.id_equipo";
        try (Connection conn = Conexion.conectar();
             PreparedStatement stmt = conn.prepareStatement(sqlRou);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Router rou = new Router(rs.getInt("id"), rs.getString("marca"),
                        rs.getInt("numero_puertos"), rs.getInt("velocidad_mbps"));
                rou.setEstado(EstadoEnum.valueOf(rs.getString("estado")));
                colocarEquipoEnSuMueble(rou, rs.getInt("id_mueble"));
            }
        } catch (SQLException e) {
            System.out.println("Error Routers: " + e.getMessage());
        }

        // READ Cargar Proyectores en el BD
        String sqlPro = "SELECT * FROM equipos e JOIN proyectores p ON e.id = p.id_equipo";
        try (Connection conn = Conexion.conectar();
             PreparedStatement stmt = conn.prepareStatement(sqlPro);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Proyector pro = new Proyector(rs.getInt("id"), rs.getString("marca"),
                        rs.getInt("lumens"), rs.getString("resolucion"));
                pro.setEstado(EstadoEnum.valueOf(rs.getString("estado")));
                colocarEquipoEnSuMueble(pro, rs.getInt("id_mueble"));
            }
        } catch (SQLException e) {
            System.out.println("Error Proyectores: " + e.getMessage());
        }

        System.out.println(">>> Carga de equipos finalizada.");
    }
    // Metodo auxiliar para buscar mueble en la lista y meter dentro el equipo
    private void colocarEquipoEnSuMueble(Equipo equipo, int idMuebleDestino) {
        for (Mueble m : inventarioMuebles) {
            if (m.getId() == idMuebleDestino) {
                m.agregarEquipo(equipo);
                return; // Ya lo encontramos
            }
        }
        System.out.println("Alerta: El equipo " + equipo.getId() + " pertenece al Mueble " + idMuebleDestino + " pero ese mueble no existe.");
    }

    // UPDATE base de datos
    public void actualizarEstadoEnBD(int idEquipo, EstadoEnum nuevoEstado) {
        //update el estado buscando id del equipo
        String sql = "UPDATE equipos SET estado = ? WHERE id = ?";

        try (Connection conn = Conexion.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (conn == null) return;

            stmt.setString(1, nuevoEstado.toString());
            stmt.setInt(2, idEquipo);

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("BD Actualizada: El equipo " + idEquipo + " ahora está " + nuevoEstado);
            } else {
                System.out.println("Error: No se encontró el equipo en la BD para actualizar.");
            }

        } catch (SQLException e) {
            System.out.println("Error SQL al actualizar: " + e.getMessage());
        }
        }

        // DELETE: Elimina equipo de base de datos
        public void eliminarEquipo(int idEquipo) {
            // 1. Eliminar de MySQL
            String sql = "DELETE FROM equipos WHERE id = ?";
            try (Connection conn = Conexion.conectar();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, idEquipo);
                int filas = stmt.executeUpdate();

                if (filas > 0) {
                    System.out.println("Equipo eliminado de la Base de Datos.");

                    // Eliminar de la memoria RAM (Lista Java)
                    // Buscamos en qué mueble estaba para borrarlo de la lista
                    boolean borradoDeRam = false;
                    for (Mueble m : inventarioMuebles) {
                        // removeIf sirve para borrar rapido
                        if (m.getListaEquipos().removeIf(e -> e.getId() == idEquipo)) {
                            borradoDeRam = true;
                            break; // Ya lo borramos, salimos
                        }
                    }

                    if (borradoDeRam) System.out.println("Equipo eliminado de la Memoria RAM.");

                } else {
                    System.out.println("Error: No existe ese ID en la base de datos.");
                }

            } catch (SQLException e) {
                System.out.println("Error SQL al eliminar: " + e.getMessage());
            }
        }
    // DELETE: elimina Mueble de base de datos
    public void eliminarMueble(int idMueble) {
        String sql = "DELETE FROM muebles WHERE id = ?";

        try (Connection conn = Conexion.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMueble);

            try {
                int filasAfectadas = stmt.executeUpdate();

                if (filasAfectadas > 0) {
                    //Si se borró de la BD, lo borramos de la RAM
                    // (Usamos removeIf para buscar y borrar en una línea)
                    inventarioMuebles.removeIf(m -> m.getId() == idMueble);
                    System.out.println("Éxito: Mueble eliminado correctamente.");
                } else {
                    System.out.println("Error: No se encontró un mueble con ese ID.");
                }

            } catch (java.sql.SQLIntegrityConstraintViolationException e) {
                // validacion de error al eliminar Mueble con equipos
                System.out.println("Error. No puedes borrar este mueble porque tiene equipos adentro.");
                System.out.println("Solución: Borra primero los equipos o muévelos a otro mueble.");
            }

        } catch (SQLException e) {
            System.out.println("Error SQL grave: " + e.getMessage());
        }
    }

    }

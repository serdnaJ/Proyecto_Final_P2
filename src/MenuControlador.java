public class MenuControlador {
    /** atributo para la clase MenuControlador */
    private ServicioLaboratorio servicio;

    /** constructor para la clase MenuControlador **/

    public MenuControlador(ServicioLaboratorio servicio) {
        this.servicio = servicio;
    }
    /** metodos de la clase Menu Controlador  **/
    public void iniciarMenu() { //menu del programa
        int opcion = 0;
        do {
            System.out.println("\n=== GESTIÓN DE LABORATORIO ===");
            System.out.println("1. Crear Mueble");
            System.out.println("2. Registrar Equipo");
            System.out.println("3. Ver Inventario");
            System.out.println("4. Prestar Equipo ");
            System.out.println("5. Devolver Equipo ");
            System.out.println("6. Enviar a Mantenimiento ");
            System.out.println("7. Eliminar Equipo");
            System.out.println("8. Eliminar Mueble");
            System.out.println("9. Salir");

            opcion = Validador.pedirEntero("Seleccione una opción: ");
            procesarOpcion(opcion);

        } while (opcion != 9);
    }

    // procesa las opciones con un switch
    private void procesarOpcion(int opcion) { //procesa las opciones
        switch (opcion) {
            case 1: pedirDatosMueble(); break;
            case 2: pedirDatosEquipo(); break;
            case 3: servicio.imprimirInventarioTotal(); break;
            case 4: gestionarPrestamo(); break;
            case 5: gestionarDevolucion(); break;
            case 6: gestionarMantenimiento(); break;
            case 7: eliminarEquipo(); break;
            case 8: eliminarMueble(); break;
            case 9: System.out.println("Saliendo..."); break;
            default: System.out.println("Opción no válida.");
        }
    }

    //ingreso de datos del mueble
    private void pedirDatosMueble() {
        System.out.println("\n--- NUEVO MUEBLE ---");
        int id = Validador.pedirEntero("Ingrese ID del Mueble: "); // se ingresa dato mediante el metodo validador
        for (Mueble m : servicio.getInventarioMuebles()) {
            if (m.getId() == id) {
                System.out.println("ERROR: El ID " + id + " ya existe en otro mueble.");
                return; // Detenemos el programa
            }
        }
        String nombre = Validador.pedirTexto("Nombre del Mueble (ej: EstanteCorredizo A): ");
        int cap = Validador.pedirEntero("Capacidad Máxima: ");

        if (cap <= 0){
            System.out.println("Error: la capacidad debe ser mayor a 0");
            return;
        }

        servicio.agregarMueble(new Mueble(id, nombre, cap));
        System.out.println("Mueble creado exitosamente.");
    }

    //Ingreso de datos del Equipo
    private void pedirDatosEquipo() { // pide datos de los equipos
        if (servicio.getInventarioMuebles().isEmpty()) {
            System.out.println("Error: Primero debe crear un mueble (Opción 1).");
            return;
        }

        System.out.println("\n--- NUEVO EQUIPO ---");
        System.out.println("Tipos: 1.Laptop | 2.Router | 3.Proyector");
        int tipo = Validador.pedirEntero("Seleccione el tipo de equipo: ");

        int id = Validador.pedirEntero("ID único del Equipo: ");
        if (buscarEquipoGlobal(id) != null){ //valida si es id es unico
            System.out.println("Error en el sistema el ID" + id + "Ya existe en el sistema");
            System.out.println("No se pueden crear duplicados");
            return;
        }
        String marca = Validador.pedirTexto("Marca del equipo: (Ej. AsusA18, routerB, LGProyectorA10): ");

        Equipo equipo = crearInstanciaEquipo(tipo, id, marca);

        if (equipo != null) {
            asignarEquipoAMueble(equipo);
        }
    }

    private Equipo crearInstanciaEquipo(int tipo, int id, String marca) { //instancias de los equipos disponibles
        switch (tipo) {
            case 1: // Laptop
                String proc = Validador.pedirTexto("Procesador: ");
                int ram = Validador.pedirEntero("RAM (GB): ");
                String os = Validador.pedirTexto("Sistema Operativo (Windows, IOS, Linux): ");
                return new Laptop(id, marca, proc, ram, os);
            case 2: // Router
                int puertos = Validador.pedirEntero("Número de puertos: ");
                int vel = Validador.pedirEntero("Velocidad (Mbps): ");
                return new Router(id, marca, puertos, vel);
            case 3: // Proyector
                int lum = Validador.pedirEntero("Lumens: ");
                String res = Validador.pedirTexto("Resolución: (ej. 1920x1080)");
                return new Proyector(id, marca, lum, res);
            default:
                System.out.println("Tipo de equipo no válido.");
                return null;
        }
    }

    private void asignarEquipoAMueble(Equipo equipo) { // asignacion de equipo al mueble
        System.out.println("\n--- Ubicación ---");
        for(Mueble m : servicio.getInventarioMuebles()) { //for each para hacerlo mas corto
            System.out.println("ID: " + m.getId() + " | Nombre: " + m.getNombre() + " (Disponibles: " + (m.getCapacidadMaxima() - m.getListaEquipos().size()) + ")");
        }
        //solicitar el ID del mueble donde se va a guardar el equipo
        int idMueble = Validador.pedirEntero("Ingrese ID del Mueble destino: ");

        Mueble destino = null;
        // recoremos la lista de muebles hasta encontrar el que queremos
        for(Mueble m : servicio.getInventarioMuebles()){
            if(m.getId() == idMueble) destino = m;
        }
        //verifica si el mueble existe
        if(destino != null) {
            if(destino.agregarEquipo(equipo)) {
                // GUARDAR EN SQL
                servicio.guardarEquipoEnBD(equipo, destino.getId());
                // -------------------------------------
                System.out.println("Equipo guardado correctamente en RAM y BD.");
            }
        } else {
            System.out.println("Mueble no encontrado.");
        }
    }
    // busca un equipo en todo el lab
    private Equipo buscarEquipoGlobal(int idBuscado) {
        // se recorre cada mueble del inventario
        for(Mueble m : servicio.getInventarioMuebles()) {
            for(Equipo e : m.getListaEquipos()) { //encontramos la lista de equipos del mueble que queremos
                if(e.getId() == idBuscado) { //verifica si encontramos el ID que buscamos
                    return e;
                }
            }
        }
        return null;
    }

    private void gestionarPrestamo() { // prestar equipo
        System.out.println("\n--- PRESTAR ---");
        int id = Validador.pedirEntero("ID del Equipo a prestar: ");
        Equipo equipo = buscarEquipoGlobal(id); // busca por ID

        if (equipo != null) {
            //validamos para que no este prestado
            if (equipo.getEstado() == EstadoEnum.PRESTADO) {
                System.out.println("Error: El equipo ya está prestado.");
                return;
            }
            if (equipo.getEstado() == EstadoEnum.MANTENIMIENTO){
                System.out.println("Error: El equipo esta en mantenimiento");
                return;
            }
            String nombre = Validador.pedirTexto("Nombre Estudiante: ");
            String codigo = Validador.pedirTexto("Código Estudiante: ");
            //actualiza en RAM
            equipo.prestar(new Usuario(nombre, codigo));
            //actualiza BD
            servicio.registrarPrestamo(equipo.getId(), nombre, codigo); //Cambio en DB
        } else {
            System.out.println("Equipo no encontrado.");
        }

    }

    private void gestionarDevolucion() { // devolver equipo
        System.out.println("\n--- DEVOLVER ---");
        int id = Validador.pedirEntero("ID del Equipo a devolver: ");
        Equipo equipo = buscarEquipoGlobal(id);

        if (equipo != null) { // verifica que no este vacio
            equipo.devolver();
            servicio.actualizarEstadoEnBD(equipo.getId(), EstadoEnum.DISPONIBLE);
        } else {
            System.out.println("Equipo no encontrado.");
        }
    }

    private void gestionarMantenimiento() { // Se encuentra en mantenimiento un equipo
        System.out.println("\n--- MANTENIMIENTO ---");
        int id = Validador.pedirEntero("ID del Equipo: ");
        Equipo equipo = buscarEquipoGlobal(id);

        if (equipo != null) {
            equipo.enviarMantenimiento();

            if (equipo.getEstado() == EstadoEnum.MANTENIMIENTO){
                servicio.actualizarEstadoEnBD(equipo.getId(), EstadoEnum.MANTENIMIENTO);
                System.out.println("Estado actualizado en la base de datos");
            }
        } else {
            System.out.println("Equipo no encontrado.");
        }
    }

    //eliminar Equipo llamando al metodo
    private void eliminarEquipo() {
        System.out.println("\n--- ELIMINAR EQUIPO ---");
        //preguntamos el ID
        int id = Validador.pedirEntero("Ingrese el ID del equipo a borrar: ");

        String confirmacion = Validador.pedirTexto("¿Seguro que desea borrarlo? (si/no): ");

        if (confirmacion.equalsIgnoreCase("si")) { //se valida mucho mas facil
            // llamar al servicio ID
            servicio.eliminarEquipo(id);
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    // Eliminar Mueble llamando al metodo
    private void eliminarMueble() {
        System.out.println("\n--- ELIMINAR MUEBLE ---");
        int id = Validador.pedirEntero("Ingrese ID del mueble a eliminar: ");

        String confirmacion = Validador.pedirTexto("¿Está seguro? Se borrará permanentemente (si/no): ");

        if (confirmacion.equalsIgnoreCase("si")) { // se valida mucho mas facil
            servicio.eliminarMueble(id);
        }
    }

}


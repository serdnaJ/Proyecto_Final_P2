public abstract class Equipo implements Iprestable{ //clase abstracta que implementa a Iprestable
    /** atributos de la clase Equipo **/
    protected int id;
    protected String marca;
    protected EstadoEnum estado;
    protected Mueble mueblepadre;

    /** Constructor de la clase Equipo **/
    public Equipo(int id, String marca) {
        this.id = id;
        this.marca = marca;
        this.estado = EstadoEnum.DISPONIBLE;
    }

    /** getters y setters para la clase Equipo **/
    // setter para el Mueble (usado por la clase Mueble)
    public void setMueblepadre(Mueble mueble){
        this.mueblepadre = mueble;
    }

    public EstadoEnum getEstado() {
        return estado;
    }

    public int getId() {
        return id;
    }

    //setter necesario para cargar el estado tal cual viene de la base de datos

    public void setEstado(EstadoEnum estado) {
        this.estado = estado;
    }



    /** Metodo de la clase Equipo **/
    public abstract String getDetallesTecnicos(); // metodo abstracto


    /** implementacion de la Interfaz **/
    @Override
    public void prestar(Usuario solicitante) { //opcion prestar un equipo
        if (this.estado == EstadoEnum.DISPONIBLE) {
            this.estado = EstadoEnum.PRESTADO;
            System.out.println("Equipo" + marca + "prestado a: " + solicitante.getNombre());
        } else {
            System.out.println("No se puede prestar. estado actual:" + this.estado);
        }
    }
    @Override
    public void devolver(){
        this.estado = EstadoEnum.DISPONIBLE; //devolver un equipo
        System.out.println("Equipo " + marca + "devuelto.");
        System.out.println("Ahora se encuentra disponible ");
    }

    public void enviarMantenimiento() { //mantenimiento
        if (this.estado == EstadoEnum.DISPONIBLE) {
            this.estado = EstadoEnum.MANTENIMIENTO;
            System.out.println("ALERTA: El equipo " + marca + " ha sido enviado a MANTENIMIENTO.");
        } else {
            System.out.println("ERROR: Solo equipos disponibles pueden ir a mantenimiento. Estado actual: " + estado);
        }
    }

}

import java.util.ArrayList;
import java.util.List;

public class Mueble {
    /** Atributos Mueble **/
    private int id;
    private String nombre;
    private int capacidadMaxima;
    private List<Equipo> listaEquipos;

    /** constructor de clase Mueble **/
    public Mueble(int id, String nombre, int capacidadMaxima) {
        this.id = id;
        this.nombre = nombre;
        this.capacidadMaxima= capacidadMaxima;
        this.listaEquipos = new ArrayList<>();
    }

    /** getters necesarios para la clase Mueble**/
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }
    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public List<Equipo> getListaEquipos() {
        return listaEquipos;
    }

    /** metodos de clase Mueble **/
    public boolean agregarEquipo(Equipo e){
        if(listaEquipos.size() < capacidadMaxima) {
            listaEquipos.add(e);
            e.setMueblepadre(this);// le asigna un mueble a un equipo
            return true;
        }else{
            System.out.println("Error: El mueble " + nombre + " está lleno.");
            return false;
        }
    }
    // porcentaje de ocupacion del mueble
    public double getPorcentajeOcupacion(){
        return((double) listaEquipos.size() / capacidadMaxima) * 100;
    }
}

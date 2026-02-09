public class Proyector extends Equipo{
    /** Atributos de la clase proyector **/
    private int lumens;
    private String resolucion;
    /** contructor de la clase proyector con herencia **/
    public Proyector(int id, String marca, int lumens, String resolucion) {
        super(id, marca);
        this.lumens = lumens;
        this.resolucion = resolucion;
    }
    /** getters y setters de la clase proyector **/

    public int getLumens() {
        return lumens;
    }

    public void setLumens(int lumens) {
        this.lumens = lumens;
    }

    public String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        this.resolucion = resolucion;
    }


    @Override
    public String getDetallesTecnicos() { //utiliza clase abstracta de Equipo
        return "Proyector " + marca + " [Brillo: " + lumens + " lumens, Resolucion: " + resolucion + "]";
    }
}

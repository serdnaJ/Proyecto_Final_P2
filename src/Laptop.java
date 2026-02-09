
public class Laptop extends Equipo{
    /** Atributos de la clase Laptop **/
    private String procesador;
    private int memoriaRam;
    private String sistemaOperativo;

    /** Constructores de la clase Laptop **/

    public Laptop(int id, String marca,String procesador, int memoriaRam, String sistemaOperativo) {
        super(id, marca);
        this.procesador = procesador;
        this.memoriaRam = memoriaRam;
        this.sistemaOperativo = sistemaOperativo;
    }
    /** Getters y setters **/

    public String getProcesador() {
        return procesador;
    }

    public void setProcesador(String procesador) {
        this.procesador = procesador;
    }

    public int getMemoriaRam() {
        return memoriaRam;
    }

    public void setMemoriaRam(int memoriaRam) {
        this.memoriaRam = memoriaRam;
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) {
        this.sistemaOperativo = sistemaOperativo;
    }


    @Override //sobreescribe el metodo existente abstracto
    public String getDetallesTecnicos(){
        return "Laptop " + marca + "[CPU: " + procesador + ", RAM: " + memoriaRam + "SistemaOperativo:"+ sistemaOperativo + "]";
    }
}

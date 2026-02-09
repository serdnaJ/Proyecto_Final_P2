public class Router extends Equipo{
    /** atributos de la clase Router **/
    private int numeroPuertos;
    private int velocidadMbps;

    /** constructor de la clase Router con herencia **/
    public Router(int id, String marca, int numeroPuertos, int velocidadMbps) {
        super(id, marca);
        this.numeroPuertos = numeroPuertos;
        this.velocidadMbps = velocidadMbps;
    }

    /** getters y setters **/

    public int getNumeroPuertos() {
        return numeroPuertos;
    }

    public void setNumeroPuertos(int numeroPuertos) {
        this.numeroPuertos = numeroPuertos;
    }

    public int getVelocidadMbps() {
        return velocidadMbps;
    }

    public void setVelocidadMbps(int velocidadMbps) {
        this.velocidadMbps = velocidadMbps;
    }


    @Override
    public String getDetallesTecnicos(){ //se utiliza metodo abstracto de Equipo
        return "Router " + marca + "[" + numeroPuertos + "Puertos, Velocidad:" +velocidadMbps +"Mbps]";
    }
}

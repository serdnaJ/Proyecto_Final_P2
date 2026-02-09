public class Usuario {
    /** Atributos de la clase Usuario **/
    private String nombre;
    private String codigo;

    /** constructor de la clase Usuario **/

    public Usuario(String nombre, String codigo) {
        this.nombre = nombre;
        this.codigo = codigo;
    }

    /** getter necesario para el nombre **/

    public String getNombre() {
        return nombre;
    }
}

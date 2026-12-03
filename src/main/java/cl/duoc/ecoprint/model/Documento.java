package cl.duoc.ecoprint.model;

public class Documento extends OrdenImpresion implements Resumible {

    public static final String TIPO = "Documento";
    public static final String MODALIDAD_BN = "Blanco y negro";
    public static final String MODALIDAD_COLOR = "Color";

    private static final int TARIFA_BN = 50;
    private static final int TARIFA_COLOR = 150;

    private int paginas; // 1 a 500
    private String modalidad;

    public Documento(String codigo, String descripcion, int copias, Cliente cliente, int paginas, String modalidad) {
        super(codigo, descripcion, copias, cliente);
        this.paginas = paginas;
        this.modalidad = modalidad;
    }

    public void setPaginas() {
        return paginas;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

}

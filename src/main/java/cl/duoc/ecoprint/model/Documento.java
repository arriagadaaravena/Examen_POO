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
        super(codigo, descripcion, copias, "Pendiente", cliente);
        setPaginas(paginas);
        setModalidad(modalidad);
    }

    public int getPaginas(){
        return paginas;
    }
    public void setPaginas(int paginas) {
        if (paginas < 1 || paginas > 500){
            throw new IllegalArgumentException("Las páginas deben ser entre 1 y 500");
        }
        this.paginas = paginas;
    }

    public String getModalidad(){
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        if (!MODALIDAD_BN.equals(modalidad) && !MODALIDAD_COLOR.equals(modalidad)){
            throw new IllegalArgumentException("La modalidad debe ser Blanco y negro o Color");
        }
        this.modalidad = modalidad;
    }

    @Override
    public String obtenerResumen() {
        return "Documento de " + paginas + " paginas, modalidad "
                + modalidad + ", cantidad de copias: " + getCopias();
    }

    @Override
    public double calcularValor() {
        if(modalidad.equals(MODALIDAD_BN)){
            return getCopias() * paginas * TARIFA_BN;
        }else{
            return getCopias() * paginas * TARIFA_COLOR;
        }
    }
}

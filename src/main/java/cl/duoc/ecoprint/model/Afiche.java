package cl.duoc.ecoprint.model;

public class Afiche extends OrdenImpresion implements Resumible {

    public static final String TIPO = "Afiche";
    public static final String TAMANO_A2 = "A2";
    public static final String TAMANO_A3 = "A3";

    private static final int TARIFA_A2 = 3500;
    private static final int TARIFA_A3 = 2000;

    public static final String ACABADO_MAT = "Mate";
    public static final String ACABADO_BRI = "Brillante";

    private static final int TARIFA_MAT = 0;
    private static final int TARIFA_BRI = 500;

    private String tamano;
    private String acabado;

    public Afiche(String codigo, String descripcion, int copias, Cliente cliente, String tamano, String acabado) {
        super(codigo, descripcion, copias, "Pendiente", cliente);
        setTamano(tamano);
        setAcabado(acabado);
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (!TAMANO_A2.equals(tamano) && !TAMANO_A3.equals(tamano)) {
            throw new IllegalArgumentException("El tamaño debe ser A2 o A3");
        }
        this.tamano = tamano;
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        if (!ACABADO_MAT.equals(acabado) && !ACABADO_BRI.equals(acabado)) {
            throw new IllegalArgumentException("El acabado debe ser Mate o Brillante");
        }
        this.acabado = acabado;
    }

    @Override
    public String obtenerResumen() {
        return "Afiche de tamaño " + tamano + " y acabado "
                + acabado + ", cantidad de copias: " + getCopias();
    }


    @Override
    public double calcularValor() {
        if (tamano.equals(TAMANO_A2)) {
            if (acabado.equals(ACABADO_MAT)) {
                return getCopias() * (TARIFA_A2 + TARIFA_MAT);
            } else {
                return getCopias() * (TARIFA_A2 + TARIFA_BRI);
            }
        } else {
            if (acabado.equals(ACABADO_MAT)) {
                return getCopias() * (TARIFA_A3 + TARIFA_MAT);
            } else {
                return getCopias() * (TARIFA_A3 + TARIFA_BRI);
            }
        }
    }
}
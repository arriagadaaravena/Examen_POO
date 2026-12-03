package cl.duoc.ecoprint.model;

public abstract class OrdenImpresion implements Resumible{

    private int id;
    private String codigoOrden;
    private String descripcion;
    private int copias;
    private String estado;
    private Cliente cliente;

    protected OrdenImpresion(String codigoOrden, String descripcion, int copias, String estado, String Cliente) {
        setCodigoOrden(codigoOrden);
        setDescripcion(descripcion);
        setCopias(copias);
        setEstado(estado);
        setCliente(Cliente);
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public void setCodigoOrden(String codigoOrden) {
        if (codigoOrden == null || codigoOrden.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío");
        }
        this.codigoOrden = codigoOrden.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCopias() {
        return copias;
    }

    public void setCopias(int copias) {
        if (copias < 1 || copias > 100) {
            throw new IllegalArgumentException("La copias deben ser entre 1 y 100");
        }
        this.copias = copias;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }
}



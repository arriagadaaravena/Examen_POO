package cl.duoc.ecoprint.model;

public abstract class OrdenImpresion implements Resumible{

    private String codigoOrden;
    private String descripcion;
    private int copias;
    private String estado;
    private Cliente cliente;

    protected OrdenImpresion(String codigoOrden, String descripcion, int copias, String estado, Cliente cliente) {
        setCodigoOrden(codigoOrden);
        setDescripcion(descripcion);
        setCopias(copias);
        setEstado(estado);
        setCliente(cliente);
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    private void setCodigoOrden(String codigoOrden) {
        if (codigoOrden == null || codigoOrden.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío");
        }
        if (!codigoOrden.trim().matches("IMP-[0-9]{4}")){
            throw new IllegalArgumentException("El código debe tener el formato IMP-0001");
        }
        this.codigoOrden = codigoOrden.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()){
            throw new IllegalArgumentException("La descripción no puede estar vacía");
        }
        this.descripcion = descripcion.trim();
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

    private void setEstado(String estado) {
        if (!"Pendiente".equals(estado)
        && !"En proceso".equals(estado)
        && !"Finalizada".equals(estado)){
            throw new IllegalArgumentException("Estado no válido");
        }
        this.estado = estado;
    }

    public void avanzarEstado(){
        if("Pendiente".equals(estado)){
            setEstado("En proceso");
        }else if ("En proceso".equals(estado)){
            setEstado("Finalizada");
        }else{
            throw new IllegalArgumentException("La orden ya está finalizada");
        }
    }
    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null){
            throw new IllegalArgumentException("Debe seleccionar un cliente");
        }
        this.cliente = cliente;
    }

    public abstract double calcularValor();
}



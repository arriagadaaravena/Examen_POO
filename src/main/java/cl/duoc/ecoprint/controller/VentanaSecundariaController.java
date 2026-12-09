package cl.duoc.ecoprint.controller;

import cl.duoc.ecoprint.dao.PersistenciaException;
import cl.duoc.ecoprint.model.Afiche;
import cl.duoc.ecoprint.model.Cliente;
import cl.duoc.ecoprint.model.Documento;
import cl.duoc.ecoprint.model.OrdenImpresion;
import cl.duoc.ecoprint.repository.OrdenImpresionRepository;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import javafx.stage.Stage;

public class VentanaSecundariaController {

    @FXML
    private TextField txtCodigo, txtDescripcion, txtCopias, txtPaginas, txtClienteCodigo, txtClienteNombre, txtClienteCorreo;

    @FXML
    private ComboBox<String> cmbTipo, cmbModalidad, cmbTamano, cmbAcabado;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private CheckBox chkClienteNuevo;

    @FXML
    private Label lblTitulo, lblMensaje;

    @FXML
    private void onGuardar() {
        try {
            String codigo = validarCodigoOrden();
            String descripcion = leerTexto(txtDescripcion, "La descripcion");
            int copias = leerEntero(txtCopias, "La cantidad de copias", 1, 100);

            boolean clienteNuevo = chkClienteNuevo.isSelected();
            Cliente cliente = clienteNuevo ? construirClienteNuevo() : clienteSeleccionado();

            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Debe seleccionar el tipo de orden");
            }
            OrdenImpresion orden = construirOrden(codigo, descripcion, copias, cliente, tipo);

            if (clienteNuevo) {
                repository.insertarCliente(cliente);
            }
            if (ordenEditar == null) {
                repository.insertar(orden);
            } else {
                aplicarCambios(ordenEditar, orden);
                repository.actualizar(ordenEditar);
            }

            cerrar();

        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText("No se pudo guardar: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    @FXML
    private VBox boxDocumento, boxAfiche;

    private OrdenImpresionRepository repository;
    private OrdenImpresion ordenEditar;

    @FXML
    private void initialize() {
        cmbTipo.getItems().setAll(Documento.TIPO, Afiche.TIPO);
        cmbModalidad.getItems().setAll(Documento.MODALIDAD_BN, Documento.MODALIDAD_COLOR);
        cmbTamano.getItems().setAll(Afiche.TAMANO_A3, Afiche.TAMANO_A2);
        cmbAcabado.getItems().setAll(Afiche.ACABADO_MAT, Afiche.ACABADO_BRI);

        cmbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return c == null ? "" : c.getCodigo() + " · " + c.getNombre();
            }

            @Override
            public Cliente fromString(String s) {
                return null;
            }
        });

        boxDocumento.setDisable(true);
        boxAfiche.setDisable(true);
        cmbTipo.setOnAction(e -> habilitarCamposPorTipo());

        habilitarClienteNuevo();
        chkClienteNuevo.setOnAction(e -> habilitarClienteNuevo());

        lblMensaje.setText("");
    }

    private void habilitarCamposPorTipo() {
        String tipo = cmbTipo.getValue();
        boxDocumento.setDisable(!Documento.TIPO.equals(tipo));
        boxAfiche.setDisable(!Afiche.TIPO.equals(tipo));
    }

    private void habilitarClienteNuevo() {
        boolean nuevo = chkClienteNuevo.isSelected();
        cmbCliente.setDisable(nuevo);
        txtClienteCodigo.setDisable(!nuevo);
        txtClienteNombre.setDisable(!nuevo);
        txtClienteCorreo.setDisable(!nuevo);
    }

    public void setRepository(OrdenImpresionRepository repository) {
        this.repository = repository;
        try {
            cmbCliente.getItems().setAll(repository.obtenerClientes());
        } catch (PersistenciaException e) {
            lblMensaje.setText("No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    public void setOrden(OrdenImpresion orden) {
        this.ordenEditar = orden;
        if (orden == null) {
            lblTitulo.setText("Nueva orden");
            return;
        }
        lblTitulo.setText("Editar orden");
        txtCodigo.setText(orden.getCodigoOrden());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtCopias.setText(String.valueOf(orden.getCopias()));

        if (orden instanceof Documento d) {
            cmbTipo.setValue(Documento.TIPO);
            txtPaginas.setText(String.valueOf(d.getPaginas()));
            cmbModalidad.setValue(d.getModalidad());
        } else if (orden instanceof Afiche a) {
            cmbTipo.setValue(Afiche.TIPO);
            cmbTamano.setValue(a.getTamano());
            cmbAcabado.setValue(a.getAcabado());
        }
        habilitarCamposPorTipo();
        cmbTipo.setDisable(true);

        for (Cliente c : cmbCliente.getItems()) {
            if (c.getCodigo().equals(orden.getCliente().getCodigo())) {
                cmbCliente.setValue(c);
            }
        }
    }

    private OrdenImpresion construirOrden(String codigo, String descripcion, int copias, Cliente cliente, String tipo) {
        if (tipo.equals(Documento.TIPO)) {
            int paginas = leerEntero(txtPaginas, "El número de páginas", 1, 500);
            String modalidad = leerCombo(cmbModalidad, "La modalidad");
            return new Documento(codigo, descripcion, copias, cliente, paginas, modalidad);
        }
        String tamano = leerCombo(cmbTamano, "El tamaño");
        String acabado = leerCombo(cmbAcabado, "El acabado");
        return new Afiche(codigo, descripcion, copias, cliente, tamano, acabado);
    }

    private void aplicarCambios(OrdenImpresion destino, OrdenImpresion nueva) {
        destino.setDescripcion(nueva.getDescripcion());
        destino.setCopias(nueva.getCopias());
        destino.setCliente(nueva.getCliente());

        if (destino instanceof Documento d && nueva instanceof Documento n) {
            d.setPaginas(n.getPaginas());
            d.setModalidad(n.getModalidad());
        } else if (destino instanceof Afiche a && nueva instanceof Afiche n) {
            a.setTamano(n.getTamano());
            a.setAcabado(n.getAcabado());
        }
    }

    private String validarCodigoOrden() throws PersistenciaException {
        String codigo = txtCodigo.getText().trim();
        if (!codigo.startsWith("IMP-") || codigo.length() != 8) {
            throw new IllegalArgumentException("El código de orden debe iniciar con el formato IMP-");
        }

        if (ordenEditar == null) {
            for (OrdenImpresion o : repository.obtenerTodos()) {
                if (o.getCodigoOrden().equals(codigo)) {
                    throw new IllegalArgumentException("Ya existe una orden con el código " + codigo);
                }
            }
        }

        return codigo;
    }

    private Cliente clienteSeleccionado() {
        Cliente c = cmbCliente.getValue();
        if (c == null) {
            throw new IllegalArgumentException("Seleccione un cliente o registre uno nuevo");
        }
        return c;
    }

    private Cliente construirClienteNuevo() throws PersistenciaException {
        String codigo = txtClienteCodigo.getText().trim();
        String nombre = leerTexto(txtClienteNombre, "El nombre del cliente");
        String correo = txtClienteCorreo.getText().trim();

        if (!codigo.startsWith("CLI-") || codigo.length() != 8) {
            throw new IllegalArgumentException("El código del cliente debe iniciar con el formato CLI-");
        }

        for (Cliente c : repository.obtenerClientes()) {
            if (c.getCodigo().equals(codigo)) {
                throw new IllegalArgumentException("Ya existe un cliente con el código " + codigo);
            }
        }

        if (!correo.contains("@") || !correo.contains(".")) {
            throw new IllegalArgumentException("Ingrese un correo válido para el cliente");
        }
        return new Cliente(codigo, nombre, correo);
    }

    private String leerTexto(TextField campo, String nombreCampo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + " no puede estar vacio");
        }
        return texto;
    }

    private int leerEntero(TextField campo, String nombreCampo, int min, int max) {
        int valor;
        try {
            valor = Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombreCampo + " debe ser un número entero");
        }
        if (valor < min || valor > max) {
            throw new IllegalArgumentException((nombreCampo + " debe estar entre " + min + " y " + max));
        }
        return valor;
    }

    private String leerCombo(ComboBox<String> combo, String nombreCampo) {
        if (combo.getValue() == null) {
            throw new IllegalArgumentException("Seleccione " + nombreCampo);
        }
        return combo.getValue();
    }

}


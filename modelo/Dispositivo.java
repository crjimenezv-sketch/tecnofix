package cl.duoc.tecnofix.modelo;

import cl.duoc.tecnofix.excepciones.ValidacionException;

public abstract class Dispositivo implements DiagnosticoGenerable {
    private String codigoOrden;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private EstadoOrden estado;
    private Cliente cliente;

    public Dispositivo(String codigoOrden, String marca, String modelo, int anioFabricacion, EstadoOrden estado, Cliente cliente) throws ValidacionException {
        setCodigoOrden(codigoOrden);
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract double calcularCostoReparacion();

    public abstract String getTipoDispositivo();

    public abstract String getDetalleTecnico();

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public void setCodigoOrden(String codigoOrden) throws ValidacionException {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new ValidacionException("El código de orden es obligatorio.");
        }
        this.codigoOrden = codigoOrden.trim().toUpperCase();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) throws ValidacionException {
        if (marca == null || marca.trim().isEmpty()) {
            throw new ValidacionException("La marca del dispositivo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) throws ValidacionException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ValidacionException("El modelo del dispositivo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) throws ValidacionException {
        if (anioFabricacion < 2010 || anioFabricacion > 2026) {
            throw new ValidacionException("El año de fabricación debe estar entre 2010 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("El estado de la orden no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Todo dispositivo debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    public void avanzarEstado() throws ValidacionException {
        this.estado = this.estado.siguienteEstado();
    }

    @Override
    public String generarResumenOrden() {
        return String.format("[%s] %s %s (%d) | Dueño: %s | Estado: %s | Tarifa: $%,.0f",
                codigoOrden, marca, modelo, anioFabricacion,
                cliente.getNombreCompleto(), estado.getEtiqueta(), calcularCostoReparacion());
    }
}

package cl.duoc.tecnofix.modelo;

import cl.duoc.tecnofix.excepciones.ValidacionException;

public enum EstadoOrden {
    INGRESADO("Ingresado"),
    EN_DIAGNOSTICO("En diagnóstico"),
    REPARADO("Reparado"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoOrden siguienteEstado() throws ValidacionException {
        return switch (this) {
            case INGRESADO -> EN_DIAGNOSTICO;
            case EN_DIAGNOSTICO -> REPARADO;
            case REPARADO -> ENTREGADO;
            case ENTREGADO -> throw new ValidacionException("La orden ya se encuentra en estado Entregado y no puede avanzar más.");
        };
    }

    public static EstadoOrden desdeTexto(String texto) throws ValidacionException {
        if (texto == null) {
            throw new ValidacionException("El estado de la orden no puede ser nulo.");
        }
        for (EstadoOrden e : values()) {
            if (e.etiqueta.equalsIgnoreCase(texto.trim()) || e.name().equalsIgnoreCase(texto.trim())) {
                return e;
            }
        }
        throw new ValidacionException("Estado de orden no reconocido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

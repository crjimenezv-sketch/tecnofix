package cl.duoc.tecnofix.modelo;

import cl.duoc.tecnofix.excepciones.ValidacionException;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) throws ValidacionException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws ValidacionException {
        if (rut == null || !rut.trim().matches("^[0-9]{7,8}-[0-9Kk]$")) {
            throw new ValidacionException("RUT inválido. Debe ingresarse sin puntos y con guion (ej: 12345678-9).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new ValidacionException("El nombre completo del cliente debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new ValidacionException("El teléfono debe contener exactamente 9 dígitos numéricos (ej: 987654321).");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new ValidacionException("El correo electrónico ingresado no tiene un formato válido.");
        }
        this.correo = correo.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}

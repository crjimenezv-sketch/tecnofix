package cl.duoc.tecnofix.modelo;

import cl.duoc.tecnofix.excepciones.ValidacionException;

public class Notebook extends Dispositivo {
    private int ramGb;
    private String tipoAlmacenamiento; // SSD o HDD

    public Notebook(String codigoOrden, String marca, String modelo, int anioFabricacion,
                    EstadoOrden estado, Cliente cliente, int ramGb, String tipoAlmacenamiento) throws ValidacionException {
        super(codigoOrden, marca, modelo, anioFabricacion, estado, cliente);
        if (!getCodigoOrden().matches("^NB-[0-9]{4}$")) {
            throw new ValidacionException("El código de un Notebook debe tener formato NB-0000 (ej: NB-1001).");
        }
        setRamGb(ramGb);
        setTipoAlmacenamiento(tipoAlmacenamiento);
    }

    public int getRamGb() {
        return ramGb;
    }

    public void setRamGb(int ramGb) throws ValidacionException {
        if (ramGb < 4 || ramGb > 64) {
            throw new ValidacionException("La memoria RAM del notebook debe estar entre 4 y 64 GB.");
        }
        this.ramGb = ramGb;
    }

    public String getTipoAlmacenamiento() {
        return tipoAlmacenamiento;
    }

    public void setTipoAlmacenamiento(String tipoAlmacenamiento) throws ValidacionException {
        if (tipoAlmacenamiento == null || (!tipoAlmacenamiento.equalsIgnoreCase("SSD") && !tipoAlmacenamiento.equalsIgnoreCase("HDD"))) {
            throw new ValidacionException("El tipo de almacenamiento del notebook debe ser SSD o HDD.");
        }
        this.tipoAlmacenamiento = tipoAlmacenamiento.trim().toUpperCase();
    }

    @Override
    public double calcularCostoReparacion() {
        double tarifa = 35000.0;
        if (ramGb > 16) {
            tarifa += 10000.0;
        }
        if ("HDD".equalsIgnoreCase(tipoAlmacenamiento)) {
            tarifa -= 5000.0;
        }
        return tarifa;
    }

    @Override
    public String getTipoDispositivo() {
        return "Notebook";
    }

    @Override
    public String getDetalleTecnico() {
        return ramGb + " GB RAM / " + tipoAlmacenamiento;
    }
}

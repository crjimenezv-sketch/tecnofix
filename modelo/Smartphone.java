package cl.duoc.tecnofix.modelo;

import cl.duoc.tecnofix.excepciones.ValidacionException;

public class Smartphone extends Dispositivo {
    private int almacenamientoGb;
    private String sistemaOperativo; // Android o iOS

    public Smartphone(String codigoOrden, String marca, String modelo, int anioFabricacion,
                      EstadoOrden estado, Cliente cliente, int almacenamientoGb, String sistemaOperativo) throws ValidacionException {
        super(codigoOrden, marca, modelo, anioFabricacion, estado, cliente);
        if (!getCodigoOrden().matches("^SP-[0-9]{4}$")) {
            throw new ValidacionException("El código de un Smartphone debe tener formato SP-0000 (ej: SP-2001).");
        }
        setAlmacenamientoGb(almacenamientoGb);
        setSistemaOperativo(sistemaOperativo);
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public void setAlmacenamientoGb(int almacenamientoGb) throws ValidacionException {
        if (almacenamientoGb < 32 || almacenamientoGb > 1024) {
            throw new ValidacionException("El almacenamiento del smartphone debe estar entre 32 y 1024 GB.");
        }
        this.almacenamientoGb = almacenamientoGb;
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) throws ValidacionException {
        if (sistemaOperativo == null || (!sistemaOperativo.equalsIgnoreCase("Android") && !sistemaOperativo.equalsIgnoreCase("iOS"))) {
            throw new ValidacionException("El sistema operativo del smartphone debe ser Android o iOS.");
        }
        this.sistemaOperativo = sistemaOperativo.equalsIgnoreCase("ios") ? "iOS" : "Android";
    }

    @Override
    public double calcularCostoReparacion() {
        double tarifa = 25000.0;
        if ("iOS".equalsIgnoreCase(sistemaOperativo)) {
            tarifa += 8000.0;
        }
        return tarifa;
    }

    @Override
    public String getTipoDispositivo() {
        return "Smartphone";
    }

    @Override
    public String getDetalleTecnico() {
        return almacenamientoGb + " GB / " + sistemaOperativo;
    }
}

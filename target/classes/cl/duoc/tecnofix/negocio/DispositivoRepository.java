package cl.duoc.tecnofix.negocio;

import cl.duoc.tecnofix.excepciones.ValidacionException;
import cl.duoc.tecnofix.modelo.Cliente;
import cl.duoc.tecnofix.modelo.Dispositivo;
import cl.duoc.tecnofix.persistencia.ClienteDAO;
import cl.duoc.tecnofix.persistencia.DispositivoDAO;

import java.sql.SQLException;
import java.util.List;

public class DispositivoRepository {
    // Regla de Negocio R2: Máximo 3 dispositivos por cliente
    public static final int MAX_DISPOSITIVOS_POR_CLIENTE = 3;

    private final DispositivoDAO dispositivoDAO;
    private final ClienteDAO clienteDAO;

    public DispositivoRepository() {
        this.dispositivoDAO = new DispositivoDAO();
        this.clienteDAO = new ClienteDAO();
    }

    public List<Dispositivo> obtenerTodos() throws SQLException, ValidacionException {
        return dispositivoDAO.listarTodos();
    }

    public List<Cliente> obtenerClientes() throws SQLException, ValidacionException {
        return clienteDAO.listarTodos();
    }

    public void registrarDispositivo(Dispositivo dispositivo) throws SQLException, ValidacionException {
        if (dispositivoDAO.existeCodigo(dispositivo.getCodigoOrden())) {
            throw new ValidacionException("Ya existe una orden registrada con el código: " + dispositivo.getCodigoOrden());
        }

        // Validación Regla R2
        int cantidadActual = dispositivoDAO.contarPorCliente(dispositivo.getCliente().getRut());
        if (cantidadActual >= MAX_DISPOSITIVOS_POR_CLIENTE) {
            throw new ValidacionException(
                    "Regla R2: El cliente " + dispositivo.getCliente().getNombreCompleto() +
                    " (" + dispositivo.getCliente().getRut() + ") ya alcanzó el máximo permitido de " +
                    MAX_DISPOSITIVOS_POR_CLIENTE + " dispositivos registrados."
            );
        }

        clienteDAO.guardarOActualizar(dispositivo.getCliente());
        dispositivoDAO.insertar(dispositivo);
    }

    public void actualizarDispositivo(Dispositivo dispositivo) throws SQLException, ValidacionException {
        if (!dispositivoDAO.existeCodigo(dispositivo.getCodigoOrden())) {
            throw new ValidacionException("No se encontró el dispositivo a actualizar: " + dispositivo.getCodigoOrden());
        }
        clienteDAO.guardarOActualizar(dispositivo.getCliente());
        dispositivoDAO.actualizar(dispositivo);
    }

    public void avanzarEstadoDispositivo(Dispositivo dispositivo) throws SQLException, ValidacionException {
        dispositivo.avanzarEstado();
        dispositivoDAO.actualizar(dispositivo);
    }

    public void eliminarDispositivo(String codigoOrden) throws SQLException {
        dispositivoDAO.eliminar(codigoOrden);
    }
}

package cl.duoc.tecnofix.persistencia;

import cl.duoc.tecnofix.excepciones.ValidacionException;
import cl.duoc.tecnofix.modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DispositivoDAO {

    public List<Dispositivo> listarTodos() throws SQLException, ValidacionException {
        List<Dispositivo> lista = new ArrayList<>();
        String sql = """
                SELECT d.CODIGO_ORDEN, d.TIPO_DISPOSITIVO, d.MARCA, d.MODELO,
                       d.ANIO_FABRICACION, d.ESTADO, d.RAM_GB, d.TIPO_ALMACENAMIENTO,
                       d.ALMACENAMIENTO_GB, d.SISTEMA_OPERATIVO,
                       c.RUT, c.NOMBRE_COMPLETO, c.TELEFONO, c.CORREO
                FROM DISPOSITIVOS d
                INNER JOIN CLIENTES c ON d.RUT_CLIENTE = c.RUT
                ORDER BY d.CODIGO_ORDEN ASC
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearDispositivo(rs));
            }
        }
        return lista;
    }

    public int contarPorCliente(String rut) throws SQLException {
        String sql = "SELECT COUNT(*) AS TOTAL FROM DISPOSITIVOS WHERE UPPER(RUT_CLIENTE) = UPPER(?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("TOTAL");
                }
            }
        }
        return 0;
    }

    public boolean existeCodigo(String codigoOrden) throws SQLException {
        String sql = "SELECT COUNT(*) AS TOTAL FROM DISPOSITIVOS WHERE UPPER(CODIGO_ORDEN) = UPPER(?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("TOTAL") > 0;
                }
            }
        }
        return false;
    }

    public void insertar(Dispositivo d) throws SQLException {
        String sql = """
                INSERT INTO DISPOSITIVOS
                (CODIGO_ORDEN, TIPO_DISPOSITIVO, MARCA, MODELO, ANIO_FABRICACION,
                 ESTADO, RUT_CLIENTE, RAM_GB, TIPO_ALMACENAMIENTO, ALMACENAMIENTO_GB, SISTEMA_OPERATIVO)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getCodigoOrden());
            ps.setString(3, d.getMarca());
            ps.setString(4, d.getModelo());
            ps.setInt(5, d.getAnioFabricacion());
            ps.setString(6, d.getEstado().getEtiqueta());
            ps.setString(7, d.getCliente().getRut());

            if (d instanceof Notebook nb) {
                ps.setString(2, "NOTEBOOK");
                ps.setInt(8, nb.getRamGb());
                ps.setString(9, nb.getTipoAlmacenamiento());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
            } else if (d instanceof Smartphone sp) {
                ps.setString(2, "SMARTPHONE");
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, sp.getAlmacenamientoGb());
                ps.setString(11, sp.getSistemaOperativo());
            }

            ps.executeUpdate();
        }
    }

    public void actualizar(Dispositivo d) throws SQLException {
        String sql = """
                UPDATE DISPOSITIVOS
                SET MARCA = ?, MODELO = ?, ANIO_FABRICACION = ?, ESTADO = ?,
                    RAM_GB = ?, TIPO_ALMACENAMIENTO = ?,
                    ALMACENAMIENTO_GB = ?, SISTEMA_OPERATIVO = ?
                WHERE UPPER(CODIGO_ORDEN) = UPPER(?)
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getMarca());
            ps.setString(2, d.getModelo());
            ps.setInt(3, d.getAnioFabricacion());
            ps.setString(4, d.getEstado().getEtiqueta());

            if (d instanceof Notebook nb) {
                ps.setInt(5, nb.getRamGb());
                ps.setString(6, nb.getTipoAlmacenamiento());
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
            } else if (d instanceof Smartphone sp) {
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.VARCHAR);
                ps.setInt(7, sp.getAlmacenamientoGb());
                ps.setString(8, sp.getSistemaOperativo());
            }

            ps.setString(9, d.getCodigoOrden());
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigoOrden) throws SQLException {
        String sql = "DELETE FROM DISPOSITIVOS WHERE UPPER(CODIGO_ORDEN) = UPPER(?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden.trim());
            ps.executeUpdate();
        }
    }

    private Dispositivo mapearDispositivo(ResultSet rs) throws SQLException, ValidacionException {
        Cliente cliente = new Cliente(
                rs.getString("RUT"),
                rs.getString("NOMBRE_COMPLETO"),
                rs.getString("TELEFONO"),
                rs.getString("CORREO")
        );

        String codigo = rs.getString("CODIGO_ORDEN");
        String tipo = rs.getString("TIPO_DISPOSITIVO");
        String marca = rs.getString("MARCA");
        String modelo = rs.getString("MODELO");
        int anio = rs.getInt("ANIO_FABRICACION");
        EstadoOrden estado = EstadoOrden.desdeTexto(rs.getString("ESTADO"));

        if ("NOTEBOOK".equalsIgnoreCase(tipo)) {
            int ram = rs.getInt("RAM_GB");
            String tipoAlm = rs.getString("TIPO_ALMACENAMIENTO");
            return new Notebook(codigo, marca, modelo, anio, estado, cliente, ram, tipoAlm);
        } else {
            int alm = rs.getInt("ALMACENAMIENTO_GB");
            String so = rs.getString("SISTEMA_OPERATIVO");
            return new Smartphone(codigo, marca, modelo, anio, estado, cliente, alm, so);
        }
    }
}

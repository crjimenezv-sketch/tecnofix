package cl.duoc.tecnofix.persistencia;

import cl.duoc.tecnofix.excepciones.ValidacionException;
import cl.duoc.tecnofix.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public List<Cliente> listarTodos() throws SQLException, ValidacionException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT RUT, NOMBRE_COMPLETO, TELEFONO, CORREO FROM CLIENTES ORDER BY NOMBRE_COMPLETO ASC";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("RUT"),
                        rs.getString("NOMBRE_COMPLETO"),
                        rs.getString("TELEFONO"),
                        rs.getString("CORREO")
                ));
            }
        }
        return clientes;
    }

    public Cliente buscarPorRut(String rut) throws SQLException, ValidacionException {
        String sql = "SELECT RUT, NOMBRE_COMPLETO, TELEFONO, CORREO FROM CLIENTES WHERE UPPER(RUT) = UPPER(?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("RUT"),
                            rs.getString("NOMBRE_COMPLETO"),
                            rs.getString("TELEFONO"),
                            rs.getString("CORREO")
                    );
                }
            }
        }
        return null;
    }

    public void guardarOActualizar(Cliente cliente) throws SQLException {
        String sqlMerge = """
                MERGE INTO CLIENTES c
                USING (SELECT ? AS RUT, ? AS NOMBRE_COMPLETO, ? AS TELEFONO, ? AS CORREO FROM DUAL) src
                ON (UPPER(c.RUT) = UPPER(src.RUT))
                WHEN MATCHED THEN
                    UPDATE SET c.NOMBRE_COMPLETO = src.NOMBRE_COMPLETO,
                               c.TELEFONO = src.TELEFONO,
                               c.CORREO = src.CORREO
                WHEN NOT MATCHED THEN
                    INSERT (RUT, NOMBRE_COMPLETO, TELEFONO, CORREO)
                    VALUES (src.RUT, src.NOMBRE_COMPLETO, src.TELEFONO, src.CORREO)
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlMerge)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.executeUpdate();
        }
    }
}

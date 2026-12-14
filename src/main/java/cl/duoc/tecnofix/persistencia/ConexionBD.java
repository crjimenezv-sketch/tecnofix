package cl.duoc.tecnofix.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    // URL estándar para Oracle XE (XEPDB1). Si usas Oracle 23ai Free, cambia XEPDB1 por FREEPDB1.
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USUARIO = "TECNOFIX";
    private static final String CLAVE = "tecnofix123";

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de Oracle (ojdbc11).", e);
        }
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}

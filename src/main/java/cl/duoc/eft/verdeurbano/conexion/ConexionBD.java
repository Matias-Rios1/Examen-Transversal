package cl.duoc.eft.verdeurbano.conexion;

import java.sql.*;

public class ConexionBD {
    private static final String URL = "";
    private static final String USUARIO = "";
    private static final String CLAVE = "";

    public Connection conexion() throws SQLException{
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}

package sn.isep.isepcash;
import java.sql.*;
public class ConnexionBD {
    private String url = "jdbc:mysql://localhost:3306/isepcash";
    private String user = "root";
    private String password = "";
    public Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}

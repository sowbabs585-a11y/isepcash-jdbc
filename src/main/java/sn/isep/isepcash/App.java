package sn.isep.isepcash;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;
public class App {
    public static void main(String[] args) throws Exception {
        Properties p = new Properties();
        try (InputStream in = App.class.getClassLoader().getResourceAsStream("db.properties")) { p.load(in); }
        HikariConfig c = new HikariConfig();
        c.setJdbcUrl(p.getProperty("db.url"));
        c.setUsername(p.getProperty("db.user"));
        c.setPassword(p.getProperty("db.password"));
        c.setMaximumPoolSize(5);
        try (HikariDataSource ds = new HikariDataSource(c); Connection con = ds.getConnection(); Statement st = con.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS clients(id INT AUTO_INCREMENT PRIMARY KEY, nom VARCHAR(100), telephone VARCHAR(50))");
            st.execute("CREATE TABLE IF NOT EXISTS comptes(id INT AUTO_INCREMENT PRIMARY KEY, client_id INT, solde DECIMAL(15,2) DEFAULT 0, FOREIGN KEY(client_id) REFERENCES clients(id))");
            st.execute("INSERT INTO clients(nom, telephone) VALUES('Babacar Sow','771234567') ON DUPLICATE KEY UPDATE nom=nom");
            ResultSet rs = st.executeQuery("SELECT * FROM clients");
            System.out.println("ISEPCASH - TP JDBC OK");
            while(rs.next()) System.out.println(rs.getInt("id")+" | "+rs.getString("nom")+" | "+rs.getString("telephone"));
        }
    }
}

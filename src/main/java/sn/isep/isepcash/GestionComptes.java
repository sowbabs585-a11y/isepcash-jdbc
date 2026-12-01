package sn.isep.isepcash;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestionComptes {
    private ConnexionBD db = new ConnexionBD();

    public void executer(String sql) throws SQLException {
        try (Connection c = db.ouvrir(); Statement s = c.createStatement()) {
            s.execute(sql);
        }
    }

    public void creerTable() throws SQLException {
        executer("CREATE TABLE IF NOT EXISTS compte (numero varchar(9) PRIMARY KEY, titulaire varchar(80) NOT NULL, type char(3) NOT NULL, solde bigint NOT NULL)");
        System.out.println("Table compte creee !");
    }

    public Compte trouver(String numero) throws SQLException {
        try (Connection c = db.ouvrir()) { return trouver(c, numero); }
    }

    private Compte trouver(Connection c, String numero) throws SQLException {
        String sql = "SELECT * FROM compte WHERE numero = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, numero);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Compte(rs.getString("numero"), rs.getString("titulaire"), rs.getString("type"), rs.getLong("solde"));
            }
            return null;
        }
    }

    public boolean ajouter(Compte cp) throws SQLException {
        if (trouver(cp.getNumero()) != null) return false;
        String sql = "INSERT INTO compte(numero, titulaire, type, solde) VALUES(?,?,?,?)";
        try (Connection c = db.ouvrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cp.getNumero());
            ps.setString(2, cp.getTitulaire());
            ps.setString(3, cp.getType());
            ps.setLong(4, cp.getSolde());
            ps.executeUpdate();
            return true;
        }
    }

    public List<Compte> lister() throws SQLException {
        List<Compte> liste = new ArrayList<>();
        String sql = "SELECT * FROM compte ORDER BY numero";
        try (Connection c = db.ouvrir(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Compte(rs.getString("numero"), rs.getString("titulaire"), rs.getString("type"), rs.getLong("solde")));
            }
        }
        return liste;
    }

    private boolean majSolde(Connection c, String numero, long nouveauSolde) throws SQLException {
        String sql = "UPDATE compte SET solde = ? WHERE numero = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, nouveauSolde);
            ps.setString(2, numero);
            return ps.executeUpdate() == 1;
        }
    }

    private boolean majSolde(String numero, long nouveauSolde) throws SQLException {
        try (Connection c = db.ouvrir()) { return majSolde(c, numero, nouveauSolde); }
    }

    public boolean depot(String numero, long montant) throws SQLException {
        if (montant <= 0) return false;
        Compte c = trouver(numero);
        if (c == null) return false;
        return majSolde(numero, c.getSolde() + montant);
    }

    public boolean retrait(String numero, long montant) throws SQLException {
        if (montant <= 0) return false;
        Compte c = trouver(numero);
        if (c == null) return false;
        if (c.getType().equals("MAR")) return false;
        if (montant > c.getSolde()) return false;
        return majSolde(numero, c.getSolde() - montant);
    }

    public boolean supprimer(String numero) throws SQLException {
        String sql = "DELETE FROM compte WHERE numero = ?";
        try (Connection c = db.ouvrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, numero);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean virement(String de, String vers, long montant) throws SQLException {
        if (montant <= 0) return false;
        if (de.equals(vers)) return false;
        Connection c = db.ouvrir();
        try {
            c.setAutoCommit(false);
            Compte src = trouver(c, de);
            Compte dst = trouver(c, vers);
            if (src == null || dst == null) { c.rollback(); return false; }
            if (src.getType().equals("MAR")) { c.rollback(); return false; }
            if (montant > src.getSolde()) { c.rollback(); return false; }
            majSolde(c, de, src.getSolde() - montant);
            majSolde(c, vers, dst.getSolde() + montant);
            c.commit();
            return true;
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
            c.close();
        }
    }
}

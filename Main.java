package sn.isep.isepcash;
public class Main {
    public static void main(String[] args) {
        try {
            ConnexionBD bd = new ConnexionBD();
            GestionComptes g = new GestionComptes(bd);
            g.creerTable();
            System.out.println("Table compte creee !");
            System.out.println("Colonnes : " + g.colonnes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

package sn.isep.isepcash;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        GestionComptes g = new GestionComptes();
        g.creerTable();
        Scanner sc = new Scanner(System.in);
        int choix = -1;
        while (choix != 0) {
            System.out.println("\n=== ISEPCASH ===");
            System.out.println("1. Creer compte");
            System.out.println("2. Lister comptes");
            System.out.println("3. Depot");
            System.out.println("4. Retrait");
            System.out.println("5. Virement");
            System.out.println("6. Supprimer compte");
            System.out.println("7. Rechercher compte");
            System.out.println("0. Quitter");
            System.out.print("Choix : ");
            choix = sc.nextInt(); sc.nextLine();
            switch (choix) {
                case 1 -> {
                    System.out.print("Numero : "); String num = sc.nextLine();
                    System.out.print("Titulaire : "); String tit = sc.nextLine();
                    System.out.print("Type (STD/PRM/MAR) : "); String type = sc.nextLine();
                    System.out.print("Solde initial : "); long solde = sc.nextLong(); sc.nextLine();
                    System.out.println(g.ajouter(new Compte(num, tit, type, solde)) ? "Compte cree !" : "Echec : numero deja existant");
                }
                case 2 -> { for (Compte c : g.lister()) System.out.println(c); }
                case 3 -> {
                    System.out.print("Numero : "); String num = sc.nextLine();
                    System.out.print("Montant : "); long m = sc.nextLong(); sc.nextLine();
                    System.out.println(g.depot(num, m) ? "Depot OK" : "Echec depot");
                }
                case 4 -> {
                    System.out.print("Numero : "); String num = sc.nextLine();
                    System.out.print("Montant : "); long m = sc.nextLong(); sc.nextLine();
                    System.out.println(g.retrait(num, m) ? "Retrait OK" : "Echec retrait");
                }
                case 5 -> {
                    System.out.print("De : "); String de = sc.nextLine();
                    System.out.print("Vers : "); String vers = sc.nextLine();
                    System.out.print("Montant : "); long m = sc.nextLong(); sc.nextLine();
                    System.out.println(g.virement(de, vers, m) ? "Virement OK" : "Echec virement");
                }
                case 6 -> {
                    System.out.print("Numero : "); String num = sc.nextLine();
                    System.out.println(g.supprimer(num) ? "Supprime !" : "Echec : inexistant");
                }
                case 7 -> {
                    System.out.print("Numero : "); String num = sc.nextLine();
                    Compte c = g.trouver(num);
                    System.out.println(c != null ? c : "Compte introuvable");
                }
                case 0 -> System.out.println("Au revoir !");
                default -> System.out.println("Choix invalide");
            }
        }
        sc.close();
    }
}

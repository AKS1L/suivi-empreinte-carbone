package ma.emsi.carbone.session;

import ma.emsi.carbone.model.Utilisateur;

public final class SessionManager {

    private static Utilisateur utilisateurCourant;

    private SessionManager() {
    }

    public static void ouvrir(Utilisateur utilisateur) {
        utilisateurCourant = utilisateur;
    }

    public static void fermer() {
        utilisateurCourant = null;
    }

    public static Utilisateur getUtilisateur() {
        return utilisateurCourant;
    }

    public static Integer getIdUtilisateur() {
        return utilisateurCourant.getIdUtilisateur();
    }

    public static boolean estAdmin() {
        return utilisateurCourant != null
                && utilisateurCourant.getRole() != null
                && "ADMIN".equals(utilisateurCourant.getRole().getNomRole());
    }
}
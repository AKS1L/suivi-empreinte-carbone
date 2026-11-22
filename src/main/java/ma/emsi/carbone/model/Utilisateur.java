
package ma.emsi.carbone.model;

import java.time.LocalDateTime;

public class Utilisateur {

    private int idUtilisateur;
    private String nom;
    private String email;
    private String motDePasse;
    private LocalDateTime dateInscription;
    private int idRole;

    // Empty constructor
    public Utilisateur() {
    }

    // Constructor
    public Utilisateur(int idUtilisateur, String nom, String email,
                       String motDePasse, LocalDateTime dateInscription,
                       int idRole) {
        this.idUtilisateur = idUtilisateur;
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.dateInscription = dateInscription;
        this.idRole = idRole;
    }

    // Getters and Setters
    public int getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public LocalDateTime getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDateTime dateInscription) {
        this.dateInscription = dateInscription;
    }

    public int getIdRole() {
        return idRole;
    }

    public void setIdRole(int idRole) {
        this.idRole = idRole;
    }
}

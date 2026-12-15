package sn.isep.modele;

public abstract class Utilisateur {

    private int id;
    private String nom;
    private String email;
    private String motDePasseHash;
    private String telephone;
    private final RoleUtilisateur role;

    protected Utilisateur(int id, String nom, String email,
                          String motDePasseHash, String telephone,
                          RoleUtilisateur role) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.telephone = telephone;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public String getTelephone() {
        return telephone;
    }

    public RoleUtilisateur getRole() {
        return role;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}

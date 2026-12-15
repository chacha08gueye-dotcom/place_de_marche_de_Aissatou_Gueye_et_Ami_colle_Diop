package sn.isep.modele;

public class AdresseLivraison {
    private final int id;
    private final String libelle;
    private final String adresse;
    private final String ville;
    private final String telephone;
    private boolean parDefaut;

    public AdresseLivraison(int id, String libelle, String adresse,
            String ville, String telephone, boolean parDefaut) {
        if (id < 0) {
            throw new IllegalArgumentException("L'identifiant ne peut pas être négatif");
        }
        this.id = id;
        this.libelle = exigerTexte(libelle, "Le libellé est obligatoire");
        this.adresse = exigerTexte(adresse, "L'adresse est obligatoire");
        this.ville = exigerTexte(ville, "La ville est obligatoire");
        this.telephone = telephone;
        this.parDefaut = parDefaut;
    }

    private static String exigerTexte(String valeur, String message) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return valeur.trim();
    }

    public int getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getVille() {
        return ville;
    }

    public String getTelephone() {
        return telephone;
    }

    public boolean isParDefaut() {
        return parDefaut;
    }

    void setParDefaut(boolean parDefaut) {
        this.parDefaut = parDefaut;
    }
}

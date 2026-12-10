package sn.isep.modele;

public class Utilisateur {

    // Les attributs de l'utilisateur

    private int id;
    private String nom;
    private String email;
    private String motDePasseHash;
    private String telephone;

     // Constructeur
    

    public Utilisateur(int id, String nom, String email,
String motDePasseHash, String telephone) {
 this.id = id;
 this.nom = nom;
 this.email = email;
 this.motDePasseHash = motDePasseHash;
 this.telephone = telephone;
 }

 // Getters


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

    // Setters
    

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
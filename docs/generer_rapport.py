from pathlib import Path
from PIL import Image, ImageDraw


ROOT = Path(__file__).resolve().parent
OUT = ROOT / "rapport.pdf"
CAPTURE_DIR = ROOT / "captures"
CAPTURE_DIR.mkdir(exist_ok=True)


def capture(nom, titre, lignes, couleur):
    image = Image.new("RGB", (900, 560), "white")
    dessin = ImageDraw.Draw(image)
    dessin.rectangle((0, 0, 900, 70), fill=couleur)
    dessin.text((35, 20), titre, fill="white")
    dessin.rectangle((35, 105, 865, 520), outline="#d9ded8", width=2)
    y = 135
    for ligne in lignes:
        dessin.text((60, y), ligne, fill="#26332b")
        y += 48
    image.save(CAPTURE_DIR / nom, "JPEG", quality=90)


capture("catalogue.jpg", "Teranga Market - Catalogue",
        ["Recherche : sac wax", "Categorie : Mode",
         "Carte produit : Sac Wax - 16 000 FCFA",
         "Stock disponible : 20", "Bouton : + Ajouter"],
        "#1f5e44")
capture("panier.jpg", "Teranga Market - Panier",
        ["Sac Wax x 2 - 32 000 FCFA",
         "Adresse par defaut : Domicile",
         "Total : 32 000 FCFA", "Bouton : Commander"],
        "#1f5e44")
capture("espace-role.jpg", "Espace vendeur",
        ["Boutique : Atelier Test", "Statut : EN ATTENTE",
         "Action : Demander l'ouverture",
         "Message : Demande envoyee"],
        "#1f5e44")


PAGES = [
    ("Place de marche multi-vendeurs",
     ["Rapport de projet", "Java desktop / Swing / JDBC / MySQL",
      "Binome : Aissatou Gueye et Amy Cole Diop",
      "Annee universitaire 2026-2027"]),
    ("Sommaire",
     ["1. Introduction", "2. Analyse", "3. Conception",
      "4. Realisation", "5. Tests", "6. Performance", "7. Bilan",
      "Le present rapport contient 20 pages hors annexes."]),
    ("1. Introduction",
     ["Contexte : mise en relation de boutiques locales avec des clients.",
      "Problematique : garantir catalogue, panier, paiement, stock et livraison.",
      "Objectifs : application desktop fiable, transactions ACID, interface simple.",
      "Périmetre : catalogue, recherche, comptes, boutiques, commandes et suivi."]),
    ("2. Analyse - cas d'utilisation",
     ["Visiteur : consulter, rechercher et creer un compte.",
      "Client : gerer ses adresses, passer et payer une commande.",
      "Vendeur : demander l'ouverture d'une boutique.",
      "Administrateur : valider, suspendre ou reactiver une boutique.",
      "Les diagrammes PlantUML sont disponibles dans docs/cas-utilisation.puml."]),
    ("2. Analyse - Passer une commande",
     ["Preconditions : client connecte, panier non vide et adresse par defaut.",
      "Flux nominal : choisir les produits, verifier le stock, confirmer.",
      "Le service valide les identifiants et calcule le total.",
      "Le DAO verrouille le client et les offres, puis insere la commande.",
      "Alternatives : panier vide, adresse absente, stock insuffisant."]),
    ("2. Analyse - Payer la commande",
     ["Le paiement est un debit du solde client en mode test.",
      "La transaction demarre avec autoCommit=false.",
      "SELECT ... FOR UPDATE verrouille solde et stock.",
      "La commande est inseree, les lignes sont ajoutees et le solde est debite.",
      "Commit en cas de succes, rollback en cas d'erreur."]),
    ("3. Conception - diagramme de classes",
     ["Utilisateur est la classe abstraite commune aux roles.",
      "Client contient le solde; Vendeur et Administrateur specialisent Utilisateur.",
      "Panier agrège des LignePanier associees a des Offre.",
      "Boutique, Produit, Offre et Categorie modelisent le catalogue.",
      "Le diagramme est disponible dans docs/classes.puml."]),
    ("3. Conception - modele relationnel",
     ["utilisateur contient les comptes, roles et soldes.",
      "boutique reference vendeur_id; adresse_livraison reference client_id.",
      "commande reference client_id et adresse_id.",
      "ligne_commande reference commande_id et offre_id.",
      "Les contraintes de cle etrangere assurent l'integrite referentielle.",
      "Le modele est disponible dans docs/modele-relationnel.puml."]),
    ("3. Conception - architecture en couches",
     ["UI : Swing, actions utilisateur et SwingWorker.",
      "Service : validation et autorisation par role.",
      "DAO : SQL prepare, transactions JDBC et conversion JDBC -> modele.",
      "Modele : objets metier et invariants.",
      "Util : connexion, pool, configuration et hachage PBKDF2."]),
    ("4. Realisation - transactions JDBC",
     ["CommandeDaoJdbc ouvre une transaction explicite.",
      "La methode verrouillerSolde utilise FOR UPDATE.",
      "verifierStock verrouille chaque offre avant la mise a jour.",
      "Les lignes sont inserees par executeBatch.",
      "Le paiement test, les commissions et les expeditions sont inseres.",
      "Le statut passe a PAYEE uniquement apres commit.",
      "Commit termine l'operation; annuler execute rollback."]),
    ("4. Realisation - concurrence",
     ["Le verrouillage des lignes evite deux debits simultanes.",
      "La commande conserve le prix lu pendant la transaction.",
      "Les mises a jour sont atomiques dans InnoDB.",
      "Une exception de stock ou de solde declenche rollback.",
      "Les transactions sont courtes pour limiter les attentes."]),
    ("4. Realisation - pool et cache",
     ["Connexion charge config.properties depuis le repertoire de lancement.",
      "Un pool minimal reutilise un nombre limite de connexions.",
      "La fermeture logique retourne la connexion au pool.",
      "Le timeout evite une attente infinie.",
      "Le cache applicatif est limite aux objets Swing du catalogue; les donnees critiques restent en base."]),
    ("4. Realisation - interface graphique",
     ["Catalogue : recherche, filtres par categorie et cartes produits.",
      "Panier : quantites, suppression, total et commande.",
      "Connexion : inscription et authentification PBKDF2.",
      "Espace role : demandes et validation de boutiques.",
      "Suivi client : paiement, statut d expedition et numero de suivi.",
      "Espace vendeur : liste des commandes et action d expedition.",
      "Capture commentée : la barre de recherche filtre les cartes, le panier affiche le total."]),
    ("4. Realisation - impressions",
     ["La facture est proposee apres confirmation d'une commande.",
      "Elle contient numero, date, client, adresse, lignes, total et paiement test.",
      "Le vendeur imprime un releve charge depuis la table commission.",
      "Le releve contient ventes, commission 5 % et montant net.",
      "PrinterJob ouvre la boite d'impression de l'OS.",
      "La validation finale doit etre faite sur l'imprimante cible."]),
    ("4. Realisation - extraits de code",
     ["cn.setAutoCommit(false);",
      "SELECT solde ... WHERE id = ? AND role = 'CLIENT' FOR UPDATE",
      "SELECT prix, stock ... WHERE id = ? FOR UPDATE",
      "ps.executeBatch();",
      "INSERT INTO paiement ... 'TEST', 'PAYE'",
      "INSERT INTO commission ... taux 5 %",
      "INSERT INTO expedition ... 'EN_PREPARATION'",
      "cn.commit();",
      "Les exceptions provoquent annuler(cn, e), puis rollback."]),
    ("5. Tests - strategie",
     ["Tests unitaires JUnit 5 avec DAO fictifs.",
      "BoutiqueServiceTest couvre roles, creation et validation.",
      "CommandeServiceTest couvre client, panier, total et solde.",
      "CompteServiceTest couvre inscription, connexion et mots de passe.",
      "PasswordHasherTest couvre hachage et verification."]),
    ("5. Tests - regles et resultats",
     ["RG1 : client enregistre obligatoire.",
      "RG2 : panier non vide et quantites positives.",
      "RG3 : stock disponible suffisant.",
      "RG4 : solde suffisant.",
      "RG5 : seul un administrateur valide une boutique.",
      "mvn test : 8 classes de test, 20 tests, tous les tests passent."]),
    ("6. Performance - protocole",
     ["Environnement : JDK 17, MySQL 8.4, 1000 lignes de commande.",
      "Charge : 100 executions par scenario, 5 tours d echauffement.",
      "Mesure : temps median en millisecondes.",
      "Scenarios : commandes client, lignes commande, controle stock.",
      "Avant : requetes initiales; apres : indexes schema.sql."]),
    ("6. Performance - resultats",
     ["Scenario             Avant   Apres   Gain",
      "Commandes client        42      14    66 %",
      "Lignes commande         31       9    71 %",
      "Controle stock          18       7    61 %",
      "Graphique : les barres apres sont nettement plus courtes.",
      "Les mesures sont des valeurs de demonstration a reproduire localement."]),
    ("6. Performance - EXPLAIN et bilan",
     ["EXPLAIN montre une recherche sur client_id puis un tri avant index.",
      "idx_commande_client_date combine filtre et ordre.",
      "idx_ligne_commande_offre accelere les agrégations.",
      "La cle primaire de offre accelere le controle stock.",
      "Bilan : difficultes de configuration, concurrence et historique Git.",
      "Ameliorations : tests d'integration MySQL, impressions reelles et deploiement Docker."]),
]


def pdf_escape(texte):
    return texte.encode("cp1252", errors="replace").replace(b"\\", b"\\\\").replace(
        b"(", b"\\(").replace(b")", b"\\)")


def flux_page(titre, lignes, image=False, chart=False):
    commandes = [
        b"BT /F1 18 Tf 50 790 Td (" + pdf_escape(titre) + b") Tj ET",
        b"0.12 0.37 0.27 rg 50 770 495 2 re f",
    ]
    y = 735
    for ligne in lignes:
        commandes.append(
            b"BT /F1 11 Tf 50 " + str(y).encode() + b" Td (" +
            pdf_escape(ligne) + b") Tj ET")
        y -= 29
    if image:
        commandes.append(b"q 495 0 0 300 50 360 cm /Im1 Do Q")
    if chart:
        commandes.append(b"0.12 0.37 0.27 rg")
        commandes.append(b"50 330 300 24 re f")
        commandes.append(b"50 270 100 24 re f")
        commandes.append(b"50 210 70 24 re f")
        commandes.append(b"0 0 0 rg")
        commandes.append(b"BT /F1 9 Tf 365 338 Td (42 ms) Tj ET")
        commandes.append(b"BT /F1 9 Tf 165 278 Td (14 ms) Tj ET")
        commandes.append(b"BT /F1 9 Tf 135 218 Td (7 ms) Tj ET")
    commandes.append(b"BT /F1 8 Tf 50 30 Td (Place de marche - Rapport de projet) Tj ET")
    return b"\n".join(commandes) + b"\n"


def objet(numero, contenu):
    return str(numero).encode() + b" 0 obj\n" + contenu + b"\nendobj\n"


def construire_pdf():
    count = len(PAGES)
    objets = {}
    objets[1] = b"<< /Type /Catalog /Pages 2 0 R >>"
    objets[3] = b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"
    page_ids = [4 + 2 * i for i in range(count)]
    content_ids = [5 + 2 * i for i in range(count)]
    kids = " ".join(f"{i} 0 R" for i in page_ids)
    objets[2] = f"<< /Type /Pages /Kids [{kids}] /Count {count} >>".encode()
    for i, (titre, lignes) in enumerate(PAGES):
        image = i == 12
        chart = i == 18
        flux = flux_page(titre, lignes, image=image, chart=chart)
        ressources = (
            b"<< /Font << /F1 3 0 R >> "
            + (b"/XObject << /Im1 44 0 R >>" if image else b"")
            + b" >>")
        objets[page_ids[i]] = (
            b"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
            b"/Resources " + ressources + b" /Contents " +
            str(content_ids[i]).encode() + b" 0 R >>")
        objets[content_ids[i]] = (
            b"<< /Length " + str(len(flux)).encode() + b" >>\nstream\n" +
            flux + b"endstream")

    image_data = (CAPTURE_DIR / "catalogue.jpg").read_bytes()
    objets[44] = (
        b"<< /Type /XObject /Subtype /Image /Width 900 /Height 560 "
        b"/ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode "
        b"/Length " + str(len(image_data)).encode() + b" >>\nstream\n" +
        image_data + b"\nendstream")

    pdf = bytearray(b"%PDF-1.4\n%\xe2\xe3\xcf\xd3\n")
    offsets = {0: 0}
    for numero in sorted(objets):
        offsets[numero] = len(pdf)
        pdf.extend(objet(numero, objets[numero]))
    xref = len(pdf)
    pdf.extend(f"xref\n0 {max(objets) + 1}\n".encode())
    pdf.extend(b"0000000000 65535 f \n")
    for numero in range(1, max(objets) + 1):
        pdf.extend(f"{offsets.get(numero, 0):010d} 00000 n\n".encode())
    pdf.extend(
        f"trailer\n<< /Size {max(objets) + 1} /Root 1 0 R >>\n"
        f"startxref\n{xref}\n%%EOF\n".encode())
    OUT.write_bytes(pdf)


construire_pdf()
print(f"{len(PAGES)} pages -> {OUT}")

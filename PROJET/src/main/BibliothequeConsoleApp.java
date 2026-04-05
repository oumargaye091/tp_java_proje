package main;

import exception.BibliothequeException;
import model.Amende;
import model.Caisse;
import model.Catalogue;
import model.ConditionsConservation;
import model.Emprunt;
import model.EtatExemplaire;
import model.Exemplaire;
import model.Livre;
import model.Membre;
import model.StatutEmprunt;
import model.Stock;
import model.Vehicule;
import repository.AmendeRepository;
import repository.CaisseRepository;
import repository.DatabaseManager;
import repository.EmpruntRepository;
import repository.ExemplaireRepository;
import repository.LivreRepository;
import repository.MembreRepository;
import service.CaisseService;
import service.CatalogueService;
import service.ConservationService;
import service.IdGenerator;
import service.MembreService;
import service.PretService;
import service.StockService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class BibliothequeConsoleApp {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
    private final CatalogueService catalogueService;
    private final StockService stockService;
    private final MembreService membreService;
    private final ConservationService conservationService;
    private final PretService pretService;
    private final CaisseService caisseService;
    private final Vehicule vehicule;

    public BibliothequeConsoleApp() {
        DatabaseManager.initialize();
        IdGenerator.synchronizeWith(DatabaseManager.findGlobalMaxId());

        Catalogue catalogue = new Catalogue();
        Stock stock = new Stock();

        LivreRepository livreRepository = new LivreRepository();
        ExemplaireRepository exemplaireRepository = new ExemplaireRepository(livreRepository);
        MembreRepository membreRepository = new MembreRepository();
        EmpruntRepository empruntRepository = new EmpruntRepository(membreRepository, exemplaireRepository);
        AmendeRepository amendeRepository = new AmendeRepository();
        CaisseRepository caisseRepository = new CaisseRepository();

        this.catalogueService = new CatalogueService(catalogue, livreRepository);
        this.stockService = new StockService(stock, exemplaireRepository);
        this.membreService = new MembreService(membreRepository);
        this.conservationService = new ConservationService();
        this.pretService = new PretService(empruntRepository, exemplaireRepository, amendeRepository);
        this.caisseService = new CaisseService(caisseRepository, amendeRepository);
        this.vehicule = new Vehicule(IdGenerator.nextId(), "DK-2458-LM", "Renault Kangoo", 18, true);
    }

    public void start() {
        afficherAccueil();
        boolean continuer = true;

        while (continuer) {
            try {
                afficherResume();
                afficherMenu();
                continuer = traiterChoix(lireTexte("Votre choix"));
            } catch (BibliothequeException e) {
                afficherErreur(e.getMessage());
                pauseSilencieuse();
            } catch (IOException e) {
                afficherErreur("Lecture impossible dans le terminal.");
                return;
            } catch (RuntimeException e) {
                afficherErreur("Une erreur inattendue est survenue : " + e.getMessage());
                pauseSilencieuse();
            }
        }

        afficherBloc("Fermeture");
        System.out.println("Merci d'avoir utilise le systeme de gestion de la bibliotheque.");
    }

    private boolean traiterChoix(String choix) throws IOException {
        return switch (choix) {
            case "1" -> {
                lancerDemonstrationGuidee();
                yield true;
            }
            case "2" -> {
                ajouterLivreInteractif();
                yield true;
            }
            case "3" -> {
                ajouterExemplaireInteractif();
                yield true;
            }
            case "4" -> {
                inscrireMembreInteractif();
                yield true;
            }
            case "5" -> {
                enregistrerEmpruntInteractif();
                yield true;
            }
            case "6" -> {
                enregistrerRetourInteractif();
                yield true;
            }
            case "7" -> {
                encaisserAmendeInteractive();
                yield true;
            }
            case "8" -> {
                verifierConservationInteractive();
                yield true;
            }
            case "9" -> {
                afficherEtatComplet();
                pause();
                yield true;
            }
            case "0" -> false;
            default -> {
                afficherErreur("Choix invalide. Saisissez un numero du menu.");
                pause();
                yield true;
            }
        };
    }

    private void lancerDemonstrationGuidee() throws IOException {
        if (!catalogueService.listerLivres().isEmpty()
                || !stockService.listerExemplaires().isEmpty()
                || !membreService.listerMembres().isEmpty()
                || !pretService.listerEmprunts().isEmpty()) {
            afficherErreur("La demonstration guidee est prevue pour une base vide.");
            System.out.println("Supprimez data/bibliotheque.db si vous voulez rejouer la demonstration depuis zero.");
            pause();
            return;
        }

        ConditionsConservation papierStandard = new ConditionsConservation(16, 24, 35, 60);
        Livre livre1 = new Livre(
                IdGenerator.nextId(),
                "978-2070368228",
                "Livre exemple 1",
                "Utilisateur 1",
                1943,
                "Roman",
                papierStandard
        );
        Livre livre2 = new Livre(
                IdGenerator.nextId(),
                "978-2070413119",
                "Livre exemple 2",
                "Utilisateur 2",
                1942,
                "Roman",
                papierStandard
        );

        afficherBloc("Demonstration guidee - Etape 1/9");
        System.out.println("Ajout de deux livres dans le catalogue municipal.");
        catalogueService.ajouterLivre(livre1);
        catalogueService.ajouterLivre(livre2);
        afficherLivres(catalogueService.listerLivres());
        pause();

        afficherBloc("Demonstration guidee - Etape 2/9");
        System.out.println("Creation des exemplaires disponibles au pret.");
        Exemplaire exemplaire1 = new Exemplaire(IdGenerator.nextId(), "EXP-0001", livre1, EtatExemplaire.BON, true);
        Exemplaire exemplaire2 = new Exemplaire(IdGenerator.nextId(), "EXP-0002", livre1, EtatExemplaire.NEUF, true);
        Exemplaire exemplaire3 = new Exemplaire(IdGenerator.nextId(), "EXP-0003", livre2, EtatExemplaire.BON, true);
        stockService.ajouterExemplaire(exemplaire1);
        stockService.ajouterExemplaire(exemplaire2);
        stockService.ajouterExemplaire(exemplaire3);
        afficherExemplaires(stockService.listerExemplaires());
        pause();

        afficherBloc("Demonstration guidee - Etape 3/9");
        System.out.println("Inscription d'un membre a la bibliotheque.");
        Membre membre = new Membre(
                IdGenerator.nextId(),
                "MBR-2026-001",
                "Utilisateur 1",
                "utilisateur1@bibliotheque.local",
                true
        );
        membreService.inscrire(membre);
        afficherMembres(membreService.listerMembres());
        pause();

        afficherBloc("Demonstration guidee - Etape 4/9");
        System.out.println("Verification des conditions de conservation avant la mise a disposition.");
        conservationService.verifier(livre1, 21, 45);
        Emprunt emprunt = pretService.emprunter(membre, exemplaire1, LocalDate.of(2026, 3, 1));
        System.out.println("Le livre a ete emprunte avec succes.");
        afficherEmprunts(List.of(emprunt));
        afficherVehicule();
        pause();

        afficherBloc("Demonstration guidee - Etape 5/9");
        System.out.println("Affichage de l'etat du systeme apres l'emprunt.");
        afficherEtatComplet();
        pause();

        afficherBloc("Demonstration guidee - Etape 6/9");
        System.out.println("Enregistrement d'un retour apres la date limite.");
        Emprunt retour = pretService.retourner(emprunt, LocalDate.of(2026, 3, 20));
        afficherEmprunts(List.of(retour));
        pause();

        afficherBloc("Demonstration guidee - Etape 7/9");
        System.out.println("Calcul automatique de l'amende de retard.");
        Amende amende = pretService.chargerAmende(retour.getId());
        afficherAmende(amende);
        pause();

        afficherBloc("Demonstration guidee - Etape 8/9");
        System.out.println("Paiement de l'amende par la caisse.");
        caisseService.payerAmende(amende);
        afficherAmende(pretService.chargerAmende(retour.getId()));
        afficherCaisse(caisseService.chargerCaisse());
        pause();

        afficherBloc("Demonstration guidee - Etape 9/9");
        System.out.println("Etat final de la bibliotheque apres la demonstration.");
        afficherEtatComplet();
        pause();
    }

    private void ajouterLivreInteractif() throws IOException {
        afficherBloc("Ajout d'un livre");
        String isbn = lireTexte("ISBN du livre");
        String titre = lireTexte("Titre du livre");
        String auteur = lireTexte("Auteur");
        int annee = lireInt("Annee de publication");
        String genre = lireTexte("Genre");
        double temperatureMin = lireDouble("Temperature minimale de conservation");
        double temperatureMax = lireDouble("Temperature maximale de conservation");
        double humiditeMin = lireDouble("Humidite minimale");
        double humiditeMax = lireDouble("Humidite maximale");

        ConditionsConservation conditions = new ConditionsConservation(
                temperatureMin,
                temperatureMax,
                humiditeMin,
                humiditeMax
        );
        Livre livre = new Livre(IdGenerator.nextId(), isbn, titre, auteur, annee, genre, conditions);
        catalogueService.ajouterLivre(livre);

        afficherSucces("Le livre a bien ete ajoute au catalogue.");
        afficherLivres(catalogueService.listerLivres());
        pause();
    }

    private void ajouterExemplaireInteractif() throws IOException {
        afficherBloc("Ajout d'un exemplaire");
        Livre livre = choisirLivre();
        if (livre == null) {
            pause();
            return;
        }

        String codeBarres = lireTexte("Code-barres de l'exemplaire");
        EtatExemplaire etat = choisirEtatExemplaire();
        Exemplaire exemplaire = new Exemplaire(IdGenerator.nextId(), codeBarres, livre, etat, true);
        stockService.ajouterExemplaire(exemplaire);

        afficherSucces("L'exemplaire a ete ajoute au stock.");
        afficherExemplaires(stockService.listerExemplaires());
        pause();
    }

    private void inscrireMembreInteractif() throws IOException {
        afficherBloc("Inscription d'un membre");
        String numeroAdherent = lireTexte("Numero d'adherent");
        String nomComplet = lireTexte("Nom complet");
        String email = lireTexte("Adresse e-mail");

        Membre membre = new Membre(IdGenerator.nextId(), numeroAdherent, nomComplet, email, true);
        membreService.inscrire(membre);

        afficherSucces("Le membre a ete inscrit avec succes.");
        afficherMembres(membreService.listerMembres());
        pause();
    }

    private void enregistrerEmpruntInteractif() throws IOException {
        afficherBloc("Enregistrement d'un emprunt");
        Membre membre = choisirMembre();
        if (membre == null) {
            pause();
            return;
        }

        Exemplaire exemplaire = choisirExemplaireDisponible();
        if (exemplaire == null) {
            pause();
            return;
        }

        double temperature = lireDouble("Temperature actuelle de la zone de stockage");
        double humidite = lireDouble("Humidite actuelle de la zone de stockage");
        conservationService.verifier(exemplaire.getLivre(), temperature, humidite);

        LocalDate dateEmprunt = lireDateAvecDefaut(
                "Date d'emprunt (format JJ/MM/AAAA, laisser vide pour aujourd'hui)",
                LocalDate.now()
        );

        Emprunt emprunt = pretService.emprunter(membre, exemplaire, dateEmprunt);
        afficherSucces("L'emprunt a ete enregistre.");
        afficherEmprunts(List.of(emprunt));
        pause();
    }

    private void enregistrerRetourInteractif() throws IOException {
        afficherBloc("Enregistrement d'un retour");
        Emprunt emprunt = choisirEmpruntActif();
        if (emprunt == null) {
            pause();
            return;
        }

        LocalDate dateRetour = lireDateAvecDefaut(
                "Date de retour (format JJ/MM/AAAA, laisser vide pour aujourd'hui)",
                LocalDate.now()
        );
        Emprunt retour = pretService.retourner(emprunt, dateRetour);

        afficherSucces("Le retour a ete enregistre.");
        afficherEmprunts(List.of(retour));
        if (retour.getAmende() != null) {
            afficherAmende(retour.getAmende());
        }
        pause();
    }

    private void encaisserAmendeInteractive() throws IOException {
        afficherBloc("Paiement d'une amende");
        List<Emprunt> empruntsAvecAmende = pretService.listerEmprunts().stream()
                .filter(emprunt -> emprunt.getAmende() != null && !emprunt.getAmende().isPayee())
                .toList();

        if (empruntsAvecAmende.isEmpty()) {
            System.out.println("Aucune amende impayee n'est actuellement en attente.");
            pause();
            return;
        }

        afficherEmprunts(empruntsAvecAmende);
        long empruntId = lireLong("Identifiant de l'emprunt dont vous voulez regler l'amende");
        Optional<Emprunt> empruntSelectionne = empruntsAvecAmende.stream()
                .filter(emprunt -> emprunt.getId() == empruntId)
                .findFirst();

        if (empruntSelectionne.isEmpty()) {
            afficherErreur("Aucun emprunt avec amende impayee ne correspond a cet identifiant.");
            pause();
            return;
        }

        caisseService.payerAmende(empruntSelectionne.get().getAmende());
        afficherSucces("Le paiement a ete enregistre en caisse.");
        afficherAmende(pretService.chargerAmende(empruntId));
        afficherCaisse(caisseService.chargerCaisse());
        pause();
    }

    private void verifierConservationInteractive() throws IOException {
        afficherBloc("Verification des conditions de conservation");
        Livre livre = choisirLivre();
        if (livre == null) {
            pause();
            return;
        }

        double temperature = lireDouble("Temperature actuelle");
        double humidite = lireDouble("Humidite actuelle");
        conservationService.verifier(livre, temperature, humidite);

        afficherSucces("Les conditions sont conformes pour ce livre.");
        afficherLivre(livre);
        pause();
    }

    private void afficherEtatComplet() {
        afficherBloc("Etat complet de la bibliotheque");
        afficherVehicule();
        afficherLivres(catalogueService.listerLivres());
        afficherExemplaires(stockService.listerExemplaires());
        afficherMembres(membreService.listerMembres());
        afficherEmprunts(pretService.listerEmprunts());
        afficherCaisse(caisseService.chargerCaisse());
    }

    private void afficherAccueil() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("      SYSTEME DE GESTION D'UNE BIBLIOTHEQUE MUNICIPALE      ");
        System.out.println("============================================================");
        System.out.println("Cette application fonctionne en mode console interactif.");
        System.out.println("Choisissez une action et laissez-vous guider pas a pas.");
    }

    private void afficherResume() {
        List<Livre> livres = catalogueService.listerLivres();
        List<Exemplaire> exemplaires = stockService.listerExemplaires();
        List<Membre> membres = membreService.listerMembres();
        List<Emprunt> emprunts = pretService.listerEmprunts();
        long exemplairesDisponibles = exemplaires.stream().filter(Exemplaire::isDisponible).count();
        long empruntsActifs = emprunts.stream().filter(emprunt -> emprunt.getStatut() == StatutEmprunt.ACTIF).count();
        long amendesImpayees = emprunts.stream()
                .filter(emprunt -> emprunt.getAmende() != null && !emprunt.getAmende().isPayee())
                .count();

        System.out.println();
        System.out.println("Resume actuel");
        System.out.println("  Livres references      : " + livres.size());
        System.out.println("  Exemplaires en stock   : " + exemplaires.size());
        System.out.println("  Exemplaires disponibles: " + exemplairesDisponibles);
        System.out.println("  Membres actifs         : " + membres.size());
        System.out.println("  Emprunts en cours      : " + empruntsActifs);
        System.out.println("  Amendes impayees       : " + amendesImpayees);
        System.out.println("  Solde de la caisse     : " + formatMontant(caisseService.chargerCaisse().getSolde()));
        System.out.println();
    }

    private void afficherMenu() {
        System.out.println("Menu principal");
        System.out.println("  1 - Lancer la demonstration guidee");
        System.out.println("  2 - Ajouter un livre");
        System.out.println("  3 - Ajouter un exemplaire");
        System.out.println("  4 - Inscrire un membre");
        System.out.println("  5 - Enregistrer un emprunt");
        System.out.println("  6 - Enregistrer un retour");
        System.out.println("  7 - Encaisser une amende");
        System.out.println("  8 - Verifier les conditions de conservation");
        System.out.println("  9 - Afficher l'etat complet de la bibliotheque");
        System.out.println("  0 - Quitter");
    }

    private void afficherLivres(List<Livre> livres) {
        System.out.println();
        System.out.println("Catalogue des livres");
        if (livres.isEmpty()) {
            System.out.println("  Aucun livre n'est encore enregistre.");
            return;
        }
        for (Livre livre : livres) {
            afficherLivre(livre);
        }
    }

    private void afficherLivre(Livre livre) {
        ConditionsConservation conditions = livre.getConditionsConservation();
        System.out.println("  [" + livre.getId() + "] " + livre.getTitre());
        System.out.println("      Auteur        : " + livre.getAuteur());
        System.out.println("      ISBN          : " + livre.getIsbn());
        System.out.println("      Genre         : " + livre.getGenre());
        System.out.println("      Publication   : " + livre.getAnneePublication());
        System.out.println("      Conservation  : temperature " + conditions.getTemperatureMin() + " a "
                + conditions.getTemperatureMax() + " C, humidite " + conditions.getHumiditeMin()
                + "% a " + conditions.getHumiditeMax() + "%");
    }

    private void afficherExemplaires(List<Exemplaire> exemplaires) {
        System.out.println();
        System.out.println("Stock des exemplaires");
        if (exemplaires.isEmpty()) {
            System.out.println("  Aucun exemplaire n'est encore disponible.");
            return;
        }
        for (Exemplaire exemplaire : exemplaires) {
            System.out.println("  [" + exemplaire.getId() + "] " + exemplaire.getLivre().getTitre()
                    + " - code " + exemplaire.getCodeBarres());
            System.out.println("      Etat          : " + libellerEtatExemplaire(exemplaire.getEtat()));
            System.out.println("      Disponibilite : " + (exemplaire.isDisponible() ? "Disponible" : "Actuellement emprunte"));
        }
    }

    private void afficherMembres(List<Membre> membres) {
        System.out.println();
        System.out.println("Membres inscrits");
        if (membres.isEmpty()) {
            System.out.println("  Aucun membre n'est enregistre.");
            return;
        }
        for (Membre membre : membres) {
            System.out.println("  [" + membre.getId() + "] " + membre.getNomComplet());
            System.out.println("      Numero        : " + membre.getNumeroAdherent());
            System.out.println("      E-mail        : " + membre.getEmail());
            System.out.println("      Statut        : " + (membre.isActif() ? "Actif" : "Inactif"));
        }
    }

    private void afficherEmprunts(List<Emprunt> emprunts) {
        System.out.println();
        System.out.println("Suivi des emprunts");
        if (emprunts.isEmpty()) {
            System.out.println("  Aucun emprunt n'est enregistre.");
            return;
        }
        for (Emprunt emprunt : emprunts) {
            System.out.println("  [" + emprunt.getId() + "] " + emprunt.getExemplaire().getLivre().getTitre());
            System.out.println("      Membre        : " + emprunt.getMembre().getNomComplet());
            System.out.println("      Exemplaire    : " + emprunt.getExemplaire().getCodeBarres());
            System.out.println("      Date emprunt  : " + formatDate(emprunt.getDateEmprunt()));
            System.out.println("      Date limite   : " + formatDate(emprunt.getDateEcheance()));
            System.out.println("      Date retour   : " + formatDate(emprunt.getDateRetour()));
            System.out.println("      Statut        : " + libellerStatutEmprunt(emprunt.getStatut()));
            if (emprunt.getAmende() == null) {
                System.out.println("      Amende        : aucune");
            } else {
                System.out.println("      Amende        : " + formatMontant(emprunt.getAmende().getMontant())
                        + " (" + (emprunt.getAmende().isPayee() ? "payee" : "impayee") + ")");
            }
        }
    }

    private void afficherAmende(Amende amende) {
        System.out.println();
        System.out.println("Details de l'amende");
        if (amende == null) {
            System.out.println("  Aucune amende n'est associee a cet emprunt.");
            return;
        }
        System.out.println("  Identifiant       : " + amende.getId());
        System.out.println("  Emprunt concerne  : " + amende.getEmpruntId());
        System.out.println("  Montant           : " + formatMontant(amende.getMontant()));
        System.out.println("  Motif             : " + amende.getMotif());
        System.out.println("  Paiement          : " + (amende.isPayee() ? "Reglee" : "En attente"));
    }

    private void afficherCaisse(Caisse caisse) {
        System.out.println();
        System.out.println("Situation de la caisse");
        System.out.println("  Solde actuel      : " + formatMontant(caisse.getSolde()));
        System.out.println("  Total encaisse    : " + formatMontant(caisse.getTotalEncaissements()));
    }

    private void afficherVehicule() {
        System.out.println();
        System.out.println("Vehicule de livraison");
        System.out.println("  Modele            : " + vehicule.getModele());
        System.out.println("  Immatriculation   : " + vehicule.getImmatriculation());
        System.out.println("  Capacite          : " + vehicule.getCapaciteCaisses() + " caisses");
        System.out.println("  Disponibilite     : " + (vehicule.isDisponible() ? "Disponible" : "Indisponible"));
    }

    private Livre choisirLivre() throws IOException {
        List<Livre> livres = catalogueService.listerLivres();
        if (livres.isEmpty()) {
            afficherErreur("Aucun livre n'est disponible dans le catalogue.");
            return null;
        }
        afficherLivres(livres);
        while (true) {
            long id = lireLong("Identifiant du livre");
            Optional<Livre> livre = livres.stream().filter(element -> element.getId() == id).findFirst();
            if (livre.isPresent()) {
                return livre.get();
            }
            afficherErreur("Aucun livre ne correspond a cet identifiant.");
        }
    }

    private Membre choisirMembre() throws IOException {
        List<Membre> membres = membreService.listerMembres();
        if (membres.isEmpty()) {
            afficherErreur("Aucun membre n'est enregistre.");
            return null;
        }
        afficherMembres(membres);
        while (true) {
            long id = lireLong("Identifiant du membre");
            Optional<Membre> membre = membres.stream().filter(element -> element.getId() == id).findFirst();
            if (membre.isPresent()) {
                return membre.get();
            }
            afficherErreur("Aucun membre ne correspond a cet identifiant.");
        }
    }

    private Exemplaire choisirExemplaireDisponible() throws IOException {
        List<Exemplaire> exemplairesDisponibles = stockService.listerExemplaires().stream()
                .filter(Exemplaire::isDisponible)
                .toList();
        if (exemplairesDisponibles.isEmpty()) {
            afficherErreur("Aucun exemplaire disponible ne peut etre emprunte.");
            return null;
        }
        afficherExemplaires(exemplairesDisponibles);
        while (true) {
            long id = lireLong("Identifiant de l'exemplaire");
            Optional<Exemplaire> exemplaire = exemplairesDisponibles.stream()
                    .filter(element -> element.getId() == id)
                    .findFirst();
            if (exemplaire.isPresent()) {
                return exemplaire.get();
            }
            afficherErreur("Aucun exemplaire disponible ne correspond a cet identifiant.");
        }
    }

    private Emprunt choisirEmpruntActif() throws IOException {
        List<Emprunt> empruntsActifs = pretService.listerEmprunts().stream()
                .filter(emprunt -> emprunt.getStatut() == StatutEmprunt.ACTIF)
                .toList();
        if (empruntsActifs.isEmpty()) {
            afficherErreur("Aucun emprunt actif n'est enregistre.");
            return null;
        }
        afficherEmprunts(empruntsActifs);
        while (true) {
            long id = lireLong("Identifiant de l'emprunt");
            Optional<Emprunt> emprunt = empruntsActifs.stream().filter(element -> element.getId() == id).findFirst();
            if (emprunt.isPresent()) {
                return emprunt.get();
            }
            afficherErreur("Aucun emprunt actif ne correspond a cet identifiant.");
        }
    }

    private EtatExemplaire choisirEtatExemplaire() throws IOException {
        while (true) {
            System.out.println("Etat de l'exemplaire");
            System.out.println("  1 - Neuf");
            System.out.println("  2 - Bon etat");
            System.out.println("  3 - Use");
            System.out.println("  4 - En reparation");
            String choix = lireTexte("Votre choix");
            switch (choix) {
                case "1":
                    return EtatExemplaire.NEUF;
                case "2":
                    return EtatExemplaire.BON;
                case "3":
                    return EtatExemplaire.USE;
                case "4":
                    return EtatExemplaire.EN_REPARATION;
                default:
                    afficherErreur("Choix invalide. Recommencez.");
            }
        }
    }

    private String lireTexte(String message) throws IOException {
        while (true) {
            System.out.print(message + " : ");
            String valeur = reader.readLine();
            if (valeur != null) {
                String valeurNormalisee = valeur.replace("\uFEFF", "").trim();
                if (!valeurNormalisee.isBlank()) {
                    return valeurNormalisee;
                }
            }
            afficherErreur("Cette information est obligatoire.");
        }
    }

    private int lireInt(String message) throws IOException {
        while (true) {
            try {
                return Integer.parseInt(lireTexte(message));
            } catch (NumberFormatException e) {
                afficherErreur("Saisissez un nombre entier valide.");
            }
        }
    }

    private long lireLong(String message) throws IOException {
        while (true) {
            try {
                return Long.parseLong(lireTexte(message));
            } catch (NumberFormatException e) {
                afficherErreur("Saisissez un identifiant numerique valide.");
            }
        }
    }

    private double lireDouble(String message) throws IOException {
        while (true) {
            try {
                return Double.parseDouble(lireTexte(message).replace(',', '.'));
            } catch (NumberFormatException e) {
                afficherErreur("Saisissez une valeur numerique valide.");
            }
        }
    }

    private LocalDate lireDateAvecDefaut(String message, LocalDate valeurParDefaut) throws IOException {
        while (true) {
            System.out.print(message + " : ");
            String valeur = reader.readLine();
            if (valeur == null || valeur.isBlank()) {
                return valeurParDefaut;
            }
            try {
                return LocalDate.parse(valeur.trim(), DATE_FORMAT);
            } catch (DateTimeParseException e) {
                afficherErreur("Format attendu : JJ/MM/AAAA.");
            }
        }
    }

    private void pause() throws IOException {
        System.out.println();
        System.out.print("Appuyez sur Entree pour revenir au menu...");
        reader.readLine();
        System.out.println();
    }

    private void pauseSilencieuse() {
        try {
            pause();
        } catch (IOException ignored) {
        }
    }

    private void afficherBloc(String titre) {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println(titre);
        System.out.println("------------------------------------------------------------");
    }

    private void afficherSucces(String message) {
        System.out.println();
        System.out.println("Succes : " + message);
    }

    private void afficherErreur(String message) {
        System.out.println();
        System.out.println("Erreur : " + message);
    }

    private String formatDate(LocalDate date) {
        return date == null ? "non renseignee" : date.format(DATE_FORMAT);
    }

    private String formatMontant(BigDecimal montant) {
        BigDecimal valeur = montant.stripTrailingZeros();
        if (valeur.scale() <= 0) {
            return formatEntier(valeur.longValueExact()) + " FCFA";
        }
        return montant.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',') + " FCFA";
    }

    private String formatEntier(long valeur) {
        String brut = Long.toString(valeur);
        StringBuilder resultat = new StringBuilder();
        int compteur = 0;
        for (int index = brut.length() - 1; index >= 0; index--) {
            resultat.append(brut.charAt(index));
            compteur++;
            if (compteur == 3 && index > 0) {
                resultat.append(' ');
                compteur = 0;
            }
        }
        return resultat.reverse().toString();
    }

    private String libellerEtatExemplaire(EtatExemplaire etat) {
        return switch (etat) {
            case NEUF -> "Neuf";
            case BON -> "Bon etat";
            case USE -> "Use";
            case EN_REPARATION -> "En reparation";
        };
    }

    private String libellerStatutEmprunt(StatutEmprunt statut) {
        return switch (statut) {
            case ACTIF -> "En cours";
            case RETOURNE -> "Retourne dans les temps";
            case EN_RETARD -> "Retour effectue avec retard";
        };
    }
}

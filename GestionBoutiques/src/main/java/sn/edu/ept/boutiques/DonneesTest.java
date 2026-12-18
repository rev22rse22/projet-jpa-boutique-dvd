package sn.edu.ept.boutiques;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.ept.boutiques.entites.*;
import sn.edu.ept.boutiques.enums.*;
import sn.edu.ept.boutiques.repositories.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

// Quelques donnees pour verifier que le nouveau modele regle les limites de l'ancien :
// - un employe qui travaille dans 2 boutiques
// - un client qui loue dans 2 boutiques
// - un meme film avec un prix different selon la boutique
@Component
public class DonneesTest implements CommandLineRunner {

    private final PaysRepository paysRepo;
    private final VilleRepository villeRepo;
    private final BoutiqueRepository boutiqueRepo;
    private final EmployeRepository employeRepo;
    private final AffectationRepository affectationRepo;
    private final ClientRepository clientRepo;
    private final LangueRepository langueRepo;
    private final CategorieRepository categorieRepo;
    private final ActeurRepository acteurRepo;
    private final FilmRepository filmRepo;
    private final TarifFilmRepository tarifRepo;
    private final ExemplaireRepository exemplaireRepo;
    private final LocationRepository locationRepo;
    private final PaiementRepository paiementRepo;

    public DonneesTest(PaysRepository paysRepo, VilleRepository villeRepo, BoutiqueRepository boutiqueRepo,
                       EmployeRepository employeRepo, AffectationRepository affectationRepo,
                       ClientRepository clientRepo, LangueRepository langueRepo,
                       CategorieRepository categorieRepo, ActeurRepository acteurRepo, FilmRepository filmRepo,
                       TarifFilmRepository tarifRepo, ExemplaireRepository exemplaireRepo,
                       LocationRepository locationRepo, PaiementRepository paiementRepo) {
        this.paysRepo = paysRepo;
        this.villeRepo = villeRepo;
        this.boutiqueRepo = boutiqueRepo;
        this.employeRepo = employeRepo;
        this.affectationRepo = affectationRepo;
        this.clientRepo = clientRepo;
        this.langueRepo = langueRepo;
        this.categorieRepo = categorieRepo;
        this.acteurRepo = acteurRepo;
        this.filmRepo = filmRepo;
        this.tarifRepo = tarifRepo;
        this.exemplaireRepo = exemplaireRepo;
        this.locationRepo = locationRepo;
        this.paiementRepo = paiementRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // --- lieux ---
        Pays senegal = new Pays();
        senegal.setNom("Senegal");
        senegal.setCodeIso("SN");
        paysRepo.save(senegal);

        Ville dakar = ville("Dakar", senegal);
        Ville thies = ville("Thies", senegal);

        // --- deux boutiques ---
        Boutique bDakar = boutique("DVD Plus Dakar", dakar, "Avenue Cheikh Anta Diop");
        Boutique bThies = boutique("DVD Plus Thies", thies, "Route de Mbour");

        // --- un employe affecte aux deux boutiques ---
        Employe fatou = new Employe();
        fatou.setPrenom("Fatou");
        fatou.setNom("Diop");
        fatou.setEmail("fatou.diop@dvdplus.sn");
        fatou.setLogin("fdiop");
        fatou.setMotDePasse(new BCryptPasswordEncoder().encode("passer123"));
        employeRepo.save(fatou);

        affectation(fatou, bDakar, Role.GERANT);
        affectation(fatou, bThies, Role.VENDEUR);

        // --- un client du reseau ---
        Client moussa = new Client();
        moussa.setPrenom("Moussa");
        moussa.setNom("Fall");
        moussa.setEmail("moussa.fall@gmail.com");
        moussa.setBoutiqueInscription(bDakar);
        clientRepo.save(moussa);

        // --- catalogue ---
        Langue francais = new Langue();
        francais.setCode("fr");
        francais.setNom("Francais");
        langueRepo.save(francais);

        Categorie drame = new Categorie();
        drame.setNom("Drame");
        categorieRepo.save(drame);

        Acteur acteur = new Acteur();
        acteur.setPrenom("Omar");
        acteur.setNom("Sy");
        acteurRepo.save(acteur);

        Film film = new Film();
        film.setTitre("FADEL'S FANTASTIC DREAM");
        film.setDescription("Le reve fantastique de Fadel");
        film.setAnneeSortie(2026);
        film.setDuree(110);
        film.setClassification(Classification.PG_13);
        film.setLangue(francais);
        film.setActeurs(Set.of(acteur));
        film.setCategories(Set.of(drame));
        film.setBonus(Set.of(Bonus.BANDE_ANNONCE, Bonus.COULISSES));
        filmRepo.save(film);

        // --- meme film, prix different selon la boutique ---
        tarif(bDakar, film, "1500", 3);
        tarif(bThies, film, "1000", 5);

        Exemplaire dvdDakar = exemplaire(film, bDakar, "DK-0001");
        Exemplaire dvdThies = exemplaire(film, bThies, "TH-0001");

        // --- le client loue dans les deux boutiques ---
        Location l1 = location(dvdDakar, moussa, bDakar, fatou, "1500");
        Location l2 = location(dvdThies, moussa, bThies, fatou, "1000");
        paiement(l1, "1500");
        paiement(l2, "1000");

        System.out.println(">>> Donnees de test inserees : " + boutiqueRepo.count() + " boutiques, "
                + locationRepo.count() + " locations, " + paiementRepo.count() + " paiements");
    }

    private Ville ville(String nom, Pays pays) {
        Ville v = new Ville();
        v.setNom(nom);
        v.setPays(pays);
        return villeRepo.save(v);
    }

    private Boutique boutique(String nom, Ville ville, String rue) {
        Adresse a = new Adresse();
        a.setRue(rue);
        a.setVille(ville);
        Boutique b = new Boutique();
        b.setNom(nom);
        b.setAdresse(a);
        return boutiqueRepo.save(b);
    }

    private void affectation(Employe e, Boutique b, Role role) {
        Affectation a = new Affectation();
        a.setEmploye(e);
        a.setBoutique(b);
        a.setRole(role);
        a.setDateDebut(LocalDate.now());
        affectationRepo.save(a);
    }

    private void tarif(Boutique b, Film f, String prix, int jours) {
        TarifFilm t = new TarifFilm();
        t.setBoutique(b);
        t.setFilm(f);
        t.setPrixLocation(new BigDecimal(prix));
        t.setDureeLocation(jours);
        t.setCoutRemplacement(new BigDecimal("10000"));
        tarifRepo.save(t);
    }

    private Exemplaire exemplaire(Film f, Boutique b, String code) {
        Exemplaire e = new Exemplaire();
        e.setFilm(f);
        e.setBoutique(b);
        e.setCodeBarre(code);
        return exemplaireRepo.save(e);
    }

    private Location location(Exemplaire ex, Client c, Boutique b, Employe e, String prix) {
        Location l = new Location();
        l.setExemplaire(ex);
        l.setClient(c);
        l.setBoutique(b);
        l.setEmploye(e);
        l.setDateLocation(LocalDateTime.now());
        l.setDateRetourPrevue(LocalDateTime.now().plusDays(3));
        l.setPrix(new BigDecimal(prix));
        ex.setEtat(EtatExemplaire.LOUE);
        return locationRepo.save(l);
    }

    private void paiement(Location l, String montant) {
        Paiement p = new Paiement();
        p.setLocation(l);
        p.setClient(l.getClient());
        p.setBoutique(l.getBoutique());
        p.setEmploye(l.getEmploye());
        p.setMontant(new BigDecimal(montant));
        p.setDevise(l.getBoutique().getDevise());
        p.setMode(ModePaiement.MOBILE_MONEY);
        p.setDatePaiement(LocalDateTime.now());
        paiementRepo.save(p);
    }
}

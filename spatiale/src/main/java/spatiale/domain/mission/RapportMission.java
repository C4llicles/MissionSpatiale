package spatiale.domain.mission;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rapportMission")
public class RapportMission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Integer et pas int pour avoir null au lieu de 0 par défaut

    @Column(nullable = false)
    private String nomMission;

    @Column(nullable = false)
    private LocalTime heure;

    @Column(nullable = false)
    private String nomCorpsCeleste;

    private int tailleCarte;
    private int nbreZonesObjectives;
    private int nbreZonesExplorees;
    private int nbreZonesObjectifsExplorees;
    private int nbreEchantillons;
    private int interetScientifiqueTotal;
    private boolean reussite;
    private int budget;

    public RapportMission() {
    } // constructeur vide requis par JPA

    public RapportMission(
            String nomMission,
            LocalTime heure,
            String nomCorpsCeleste,
            int tailleCarte,
            int nbreZonesObjectives,
            int nbreZonesExplorees,
            int nbreZonesObjectifsExplorees,
            int nbreEchantillons,
            int interetScientifiqueTotal,
            boolean reussite,
            int budget) {
        this.nomMission = nomMission;
        this.heure = heure;
        this.nomCorpsCeleste = nomCorpsCeleste;
        this.tailleCarte = tailleCarte;
        this.nbreZonesObjectives = nbreZonesObjectives;
        this.nbreZonesExplorees = nbreZonesExplorees;
        this.nbreZonesObjectifsExplorees = nbreZonesObjectifsExplorees;
        this.nbreEchantillons = nbreEchantillons;
        this.interetScientifiqueTotal = interetScientifiqueTotal;
        this.reussite = reussite;
        this.budget = budget;
    }

    public Integer getId() {
        return id;
    }

    public String getNomMission() {
        return nomMission;
    }

    public LocalTime getHeure() {
        return heure;
    }

    public String getNomCorpsCeleste() {
        return nomCorpsCeleste;
    }

    public int getNbreZonesObjectives() {
        return nbreZonesObjectives;
    }

    public int getNbreZonesExplorees() {
        return nbreZonesExplorees;
    }

    public int getNbreEchantillons() {
        return nbreEchantillons;
    }

    public int getInteretScientifiqueTotal() {
        return interetScientifiqueTotal;
    }

    public boolean isReussite() {
        return reussite;
    }

    public int getBudget() {
        return budget;
    }

    @Override
    public String toString() {
        String buf = "Mission \"" + nomMission + "\"\n"
                + heure + "\n"
                + "Destination : " + nomCorpsCeleste + "\n"
                + "Taille totale : " + tailleCarte + "\n"
                + "Nombre de zones objectifs du corps celeste : " + nbreZonesObjectives + "\n"
                + "Zones explorées (cartographiées) au total : " + nbreZonesExplorees + "\n"
                + "Nombre de zones prélevées : " + nbreEchantillons + "\n"
                + "Dont zones objectifs : " + nbreZonesObjectifsExplorees + "\n"
                + "Taux d'exploration (Zones prélevées) de " + nomCorpsCeleste + " : "
                + (nbreEchantillons * 100) / tailleCarte + "%\n"
                + "Budget : " + budget + "\n";
        if (reussite) {
            buf += "Réussie";
        } else {
            buf += "Échouée";
        }
        return buf;
    }
}
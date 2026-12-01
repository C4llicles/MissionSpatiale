package spatiale.domain.exploration;

import spatiale.domain.exploration.CorpsCeleste.TypeTerrain;

public class Zone {
    TypeTerrain type;
    int interet; // 0-10
    boolean preleve;
    boolean cartographie;
    boolean objectif;
    boolean aRisque;
    TypeEchantillon typeEchantillon;

    public enum TypeEchantillon {
        Roche,
        Gaz,
        Plante,
        Sable
    }

    public Zone(CorpsCeleste.TypeTerrain type, int interet, boolean preleve, boolean cartographie) {
        this.type = type;
        this.interet = interet;
        this.preleve = preleve;
        this.cartographie = cartographie;
        this.objectif = false;
    }

    public CorpsCeleste.TypeTerrain getTypeTerrain() {
        return type;
    }

    public TypeEchantillon getTypeEchantillon() {
        return typeEchantillon;
    }

    public int getInteret() {
        return interet;
    }

    public boolean isPreleve() {
        return preleve;
    }

    public boolean isCartographie() {
        return cartographie;
    }

    public boolean isObjectif() {
        return objectif;
    }

    public boolean isARisque() {
        return aRisque;
    }

    public void setType(TypeTerrain type) {
        this.type = type;
        if (type == TypeTerrain.Plaine) {
            this.typeEchantillon = TypeEchantillon.Plante;
        } else if (type == TypeTerrain.Cratere) {
            this.typeEchantillon = TypeEchantillon.Roche;
        } else if (type == TypeTerrain.Falaise) {
            this.typeEchantillon = TypeEchantillon.Gaz;
        } else if (type == TypeTerrain.Desert) {
            this.typeEchantillon = TypeEchantillon.Sable;
        }
    }

    public void setInteret(int interet) {
        this.interet = interet;
    }

    public void setPreleve(boolean preleve) {
        this.preleve = preleve;
    }

    public void setCartographie(boolean cartographie) {
        this.cartographie = cartographie;
    }

    public void setObjectif(boolean objectif) {
        this.objectif = objectif;
    }
}
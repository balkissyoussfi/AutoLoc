package tn.esprit.autoloc.calcul;

public enum VehiculeOffre {
    STANDARD("standardOffre"),
    WEEKEND("weekendOffre"),
    LONGUE_DUREE("longueDureeOffre");

    private final String beanName;

    VehiculeOffre(String beanName) {
        this.beanName = beanName;
    }

    public String getBeanName() {
        return beanName;
    }
}
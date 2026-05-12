package utils;

import model.Medecin;

public final class Session {

    private static Medecin current;

    private Session() {
    }

    public static void setMedecin(Medecin medecin) {
        current = medecin;
    }

    public static Medecin getMedecin() {
        return current;
    }

    public static int getMedecinId() {
        return current == null ? 0 : current.getId();
    }

    public static boolean isLoggedIn() {
        return current != null;
    }

    public static void clear() {
        current = null;
    }
}

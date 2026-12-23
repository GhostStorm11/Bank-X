package service;

import model.Kullanici;

public final class Session {
    private static Kullanici aktifKullanici;

    private Session() {
    }

    public static void setAktifKullanici(Kullanici kullanici) {
        aktifKullanici = kullanici;
    }

    public static Kullanici getAktifKullanici() {
        return aktifKullanici;
    }

    public static void temizle() {
        aktifKullanici = null;
    }
}

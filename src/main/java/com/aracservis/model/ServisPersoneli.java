package com.aracservis.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Servis personeli: müşteri, araç, randevu ve iş emri süreçlerini yönetir. */
public class ServisPersoneli extends Kullanici {

    private static final Set<Yetki> YETKILER = Collections.unmodifiableSet(EnumSet.of(
            Yetki.PROFIL_YONET,
            Yetki.MUSTERI_YONET,
            Yetki.ARAC_YONET,
            Yetki.RANDEVU_YONET,
            Yetki.IS_EMRI_YONET,
            Yetki.TUM_SERVIS_GECMISINI_GORUNTULE
    ));

    @Override
    public Rol getRol() {
        return Rol.PERSONEL;
    }

    @Override
    protected Set<Yetki> getYetkiler() {
        return YETKILER;
    }

    @Override
    public String getAnaEkranFxml() {
        return "personel-ana.fxml";
    }
}

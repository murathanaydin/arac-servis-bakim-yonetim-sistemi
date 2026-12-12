package com.aracservis.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Yönetici: personel ve servis türlerini yönetir, tüm randevu/iş emirlerini ve özetleri görür. */
public class Yonetici extends Kullanici {

    private static final Set<Yetki> YETKILER = Collections.unmodifiableSet(EnumSet.of(
            Yetki.PROFIL_YONET,
            Yetki.PERSONEL_YONET,
            Yetki.SERVIS_TURU_YONET,
            Yetki.TUM_RANDEVU_VE_IS_EMIRLERINI_LISTELE,
            Yetki.TUM_SERVIS_GECMISINI_GORUNTULE,
            Yetki.OZET_RAPOR_GORUNTULE
    ));

    @Override
    public Rol getRol() {
        return Rol.YONETICI;
    }

    @Override
    protected Set<Yetki> getYetkiler() {
        return YETKILER;
    }

    @Override
    public String getAnaEkranFxml() {
        return "yonetici-ana.fxml";
    }
}

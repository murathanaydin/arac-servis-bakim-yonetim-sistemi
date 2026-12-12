package com.aracservis.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Müşteri: yalnızca kendi profili, araçları, randevuları ve servis geçmişi üzerinde yetkilidir. */
public class Musteri extends Kullanici {

    private static final Set<Yetki> YETKILER = Collections.unmodifiableSet(EnumSet.of(
            Yetki.PROFIL_YONET,
            Yetki.KENDI_ARACLARINI_YONET,
            Yetki.KENDI_RANDEVULARINI_YONET,
            Yetki.KENDI_SERVIS_GECMISINI_GORUNTULE
    ));

    @Override
    public Rol getRol() {
        return Rol.MUSTERI;
    }

    @Override
    protected Set<Yetki> getYetkiler() {
        return YETKILER;
    }

    @Override
    public String getAnaEkranFxml() {
        return "musteri-ana.fxml";
    }
}

package com.aracservis.state;

import com.aracservis.model.IsEmri;
import com.aracservis.strategy.UcretHesabi;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

/**
 * Bakım/onarım sürüyor. Yalnızca tamamlanabilir; üzerinde çalışılan araç için
 * iş emri iptal edilemez. Tamamlanırken servis ücreti kaydedilir.
 */
public class DevamEdiyorDurumu extends IsEmriDurumu {

    public static final String KOD = "DEVAM_EDIYOR";

    @Override public String getKod() { return KOD; }
    @Override public String getAd() { return "Bakım/Onarım Devam Ediyor"; }
    @Override public String getKisaAd() { return "Devam Ediyor"; }
    @Override public int getSira() { return 3; }

    @Override
    public void tamamla(IsEmri isEmri, UcretHesabi ucret, String ucretTuru) {
        if (ucret == null) {
            throw gecersiz("ücret hesaplanmadan tamamlanamaz");
        }
        isEmri.ucretBilgisiniKaydet(ucret, ucretTuru);
        isEmri.setTamamlanma(LocalDateTime.now());
        isEmri.durumuDegistir(new TamamlandiDurumu());
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        throw gecersiz("iptal edilemez; araç üzerinde çalışma sürüyor");
    }

    @Override
    public Set<IsEmriIslemi> izinliIslemler() {
        return EnumSet.of(IsEmriIslemi.TAMAMLA);
    }

    @Override
    public boolean duzenlenebilir() {
        return true;
    }
}

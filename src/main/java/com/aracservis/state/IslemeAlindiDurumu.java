package com.aracservis.state;

import com.aracservis.model.IsEmri;

import java.util.EnumSet;
import java.util.Set;

/** Araç servise kabul edildi. Bakım/onarım başlatılabilir veya iptal edilebilir. */
public class IslemeAlindiDurumu extends IsEmriDurumu {

    public static final String KOD = "ISLEME_ALINDI";

    @Override public String getKod() { return KOD; }
    @Override public String getAd() { return "İşleme Alındı"; }
    @Override public int getSira() { return 2; }

    @Override
    public void bakimaBasla(IsEmri isEmri) {
        isEmri.durumuDegistir(new DevamEdiyorDurumu());
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        isEmri.durumuDegistir(new IptalEdildiDurumu());
    }

    @Override
    public Set<IsEmriIslemi> izinliIslemler() {
        return EnumSet.of(IsEmriIslemi.BASLAT, IsEmriIslemi.IPTAL_ET);
    }

    @Override
    public boolean duzenlenebilir() {
        return true;
    }
}

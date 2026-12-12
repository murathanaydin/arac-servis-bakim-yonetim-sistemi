package com.aracservis.state;

import com.aracservis.model.IsEmri;

import java.util.EnumSet;
import java.util.Set;

/** İş emri oluşturuldu, araç henüz servise alınmadı. İşleme alınabilir veya iptal edilebilir. */
public class BekliyorDurumu extends IsEmriDurumu {

    public static final String KOD = "BEKLIYOR";

    @Override public String getKod() { return KOD; }
    @Override public String getAd() { return "Bekliyor"; }
    @Override public int getSira() { return 1; }

    @Override
    public void islemeAl(IsEmri isEmri) {
        isEmri.durumuDegistir(new IslemeAlindiDurumu());
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        isEmri.durumuDegistir(new IptalEdildiDurumu());
    }

    @Override
    public Set<IsEmriIslemi> izinliIslemler() {
        return EnumSet.of(IsEmriIslemi.ISLEME_AL, IsEmriIslemi.IPTAL_ET);
    }

    @Override
    public boolean duzenlenebilir() {
        return true;
    }
}

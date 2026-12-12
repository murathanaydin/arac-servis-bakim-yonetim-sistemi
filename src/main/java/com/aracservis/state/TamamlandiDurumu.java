package com.aracservis.state;

import com.aracservis.model.IsEmri;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

/** Bakım/onarım bitti, ücret belli. Araç müşteriye teslim edilebilir. */
public class TamamlandiDurumu extends IsEmriDurumu {

    public static final String KOD = "TAMAMLANDI";

    @Override public String getKod() { return KOD; }
    @Override public String getAd() { return "Tamamlandı"; }
    @Override public int getSira() { return 4; }

    @Override
    public void teslimEt(IsEmri isEmri) {
        isEmri.setTeslimTarihi(LocalDateTime.now());
        isEmri.durumuDegistir(new TeslimEdildiDurumu());
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        throw gecersiz("iptal edilemez; işlem tamamlanmış ve servis geçmişine işlenmiştir");
    }

    @Override
    public Set<IsEmriIslemi> izinliIslemler() {
        return EnumSet.of(IsEmriIslemi.TESLIM_ET);
    }
}

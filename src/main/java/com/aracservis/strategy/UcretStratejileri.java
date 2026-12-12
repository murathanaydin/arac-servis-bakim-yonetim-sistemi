package com.aracservis.strategy;

import java.util.List;

/** Kullanılabilir ücret stratejilerinin listesi. Yeni strateji eklemek için listeye bir satır eklenir. */
public final class UcretStratejileri {

    private static final List<UcretHesaplamaStratejisi> TUMU = List.of(
            new StandartUcretStratejisi(),
            new GarantiKapsamiStratejisi(),
            new SadikMusteriIndirimiStratejisi()
    );

    private UcretStratejileri() { }

    public static List<UcretHesaplamaStratejisi> tumu() {
        return TUMU;
    }

    /** Kayıtlı koddan stratejinin görünen adını bulur (detay ekranları için). */
    public static String adi(String kod) {
        return TUMU.stream().filter(s -> s.getKod().equals(kod)).map(UcretHesaplamaStratejisi::getAd)
                .findFirst().orElse(kod == null ? "-" : kod);
    }
}

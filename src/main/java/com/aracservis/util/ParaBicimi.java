package com.aracservis.util;

import java.util.Locale;

/** Tutarları Türkçe biçimde göstermek için: 1250.5 → "1.250,50 ₺" */
public final class ParaBicimi {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private ParaBicimi() { }

    public static String bicimle(Double tutar) {
        return tutar == null ? "-" : String.format(TR, "%,.2f ₺", tutar);
    }
}

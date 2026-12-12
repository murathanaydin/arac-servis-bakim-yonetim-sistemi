package com.aracservis.exception;

/** İş emrinin mevcut durumunda yapılamayacak bir geçiş istendiğinde fırlatılır (State deseni). */
public class GecersizDurumGecisiException extends IsKuraliException {
    public GecersizDurumGecisiException(String mesaj) {
        super(mesaj);
    }
}

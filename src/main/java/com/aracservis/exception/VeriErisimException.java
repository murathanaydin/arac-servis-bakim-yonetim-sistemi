package com.aracservis.exception;

/** Veritabanı (SQL) hatalarını üst katmanlara taşımak için kullanılır. */
public class VeriErisimException extends RuntimeException {
    public VeriErisimException(String mesaj, Throwable sebep) {
        super(mesaj, sebep);
    }
}

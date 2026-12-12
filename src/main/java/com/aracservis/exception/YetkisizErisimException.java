package com.aracservis.exception;

/** Kullanıcının rolünün izin vermediği bir ekrana veya işleme erişmeye çalışıldığında fırlatılır. */
public class YetkisizErisimException extends RuntimeException {
    public YetkisizErisimException(String mesaj) {
        super(mesaj);
    }
}

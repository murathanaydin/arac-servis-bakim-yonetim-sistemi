package com.aracservis.state;

/** İş emri üzerinde yapılabilecek durum geçişi işlemleri (arayüzde buton olarak görünür). */
public enum IsEmriIslemi {
    ISLEME_AL("İşleme Al"),
    BASLAT("Bakım/Onarımı Başlat"),
    TAMAMLA("Tamamla ve Ücretlendir"),
    TESLIM_ET("Aracı Teslim Et"),
    IPTAL_ET("İş Emrini İptal Et");

    private final String gorunenAd;

    IsEmriIslemi(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }
}

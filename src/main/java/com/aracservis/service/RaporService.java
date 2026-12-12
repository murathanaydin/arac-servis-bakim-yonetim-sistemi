package com.aracservis.service;

import com.aracservis.dao.RaporDao;
import com.aracservis.model.OzetSatiri;
import com.aracservis.model.Yetki;
import com.aracservis.state.IsEmriDurumu;
import com.aracservis.util.SessionManager;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Yöneticinin servis yoğunluğu ve tamamlanan iş emirleri özetleri (yalnızca yönetici). */
public class RaporService {

    private static final DateTimeFormatter GUN = DateTimeFormatter.ofPattern("d MMM EEE", Locale.forLanguageTag("tr-TR"));

    private final RaporDao dao = new RaporDao();

    /** Özet kutucuklarının değerleri. */
    public record Ozet(int bugunkuRandevu, int onayBekleyen, int acikIsEmri,
                       int buAyTamamlanan, double buAyCiro) { }

    public Ozet ozet() {
        yetki();
        OzetSatiri buAy = dao.aylikTamamlanan(YearMonth.now().toString());
        return new Ozet(dao.gunlukAktifRandevu(LocalDate.now()), dao.onayBekleyenRandevu(),
                dao.acikIsEmri(), buAy.sayi(), buAy.tutar());
    }

    /** İş emirleri, durum akışı sırasıyla (sayısı 0 olan durumlar da dahil). */
    public List<OzetSatiri> isEmriDurumDagilimi() {
        yetki();
        Map<String, OzetSatiri> sayilar = dao.isEmriDurumDagilimi().stream()
                .collect(Collectors.toMap(OzetSatiri::etiket, Function.identity()));
        List<OzetSatiri> sonuc = new ArrayList<>();
        for (IsEmriDurumu d : IsEmriDurumu.tumDurumlar()) {
            OzetSatiri s = sayilar.get(d.getKod());
            sonuc.add(new OzetSatiri(d.getKisaAd(), s == null ? 0 : s.sayi(), s == null ? 0 : s.tutar()));
        }
        return sonuc;
    }

    /** Bugünden itibaren 7 günün randevu sayısı (randevusu olmayan günler 0). */
    public List<OzetSatiri> haftalikRandevuYogunlugu() {
        yetki();
        LocalDate bugun = LocalDate.now();
        Map<String, Integer> sayilar = dao.gunlukRandevuYogunlugu(bugun, bugun.plusDays(6)).stream()
                .collect(Collectors.toMap(OzetSatiri::etiket, OzetSatiri::sayi));
        List<OzetSatiri> sonuc = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate g = bugun.plusDays(i);
            sonuc.add(new OzetSatiri(g.format(GUN), sayilar.getOrDefault(g.toString(), 0), 0));
        }
        return sonuc;
    }

    public List<OzetSatiri> servisTuruYogunlugu() {
        yetki();
        return dao.servisTuruYogunlugu();
    }

    public List<OzetSatiri> personelPerformansi() {
        yetki();
        return dao.personelPerformansi();
    }

    private void yetki() {
        SessionManager.getInstance().yetkiGerektir(Yetki.OZET_RAPOR_GORUNTULE);
    }
}

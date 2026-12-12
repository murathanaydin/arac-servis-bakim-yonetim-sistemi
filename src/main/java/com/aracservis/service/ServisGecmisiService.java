package com.aracservis.service;

import com.aracservis.dao.ServisGecmisiDao;
import com.aracservis.model.Kullanici;
import com.aracservis.model.ServisGecmisi;
import com.aracservis.model.Yetki;
import com.aracservis.util.SessionManager;

import java.util.List;

/** Araç bakım/onarım geçmişi: müşteri kendi araçlarınınkini, personel/yönetici tümünü görür. */
public class ServisGecmisiService {

    private final ServisGecmisiDao dao = new ServisGecmisiDao();
    private final AracService aracService = new AracService();

    public List<ServisGecmisi> gecmisim() {
        Kullanici k = SessionManager.getInstance().yetkiGerektir(Yetki.KENDI_SERVIS_GECMISINI_GORUNTULE);
        return dao.musteriGecmisi(k.getId());
    }

    public List<ServisGecmisi> aracGecmisi(int aracId) {
        // aracGetir: müşteri yalnızca kendi aracına erişebilir
        int sahibi = aracService.aracGetir(aracId).getMusteriId();
        SessionManager.getInstance().kayitErisimKontrol(sahibi,
                Yetki.KENDI_SERVIS_GECMISINI_GORUNTULE, Yetki.TUM_SERVIS_GECMISINI_GORUNTULE);
        return dao.aracGecmisi(aracId);
    }

    public List<ServisGecmisi> ara(String metin) {
        SessionManager.getInstance().yetkiGerektir(Yetki.TUM_SERVIS_GECMISINI_GORUNTULE);
        return dao.ara(metin);
    }
}

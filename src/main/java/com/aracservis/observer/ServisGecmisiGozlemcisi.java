package com.aracservis.observer;

import com.aracservis.dao.ServisGecmisiDao;
import com.aracservis.model.IsEmri;
import com.aracservis.model.ServisGecmisi;
import com.aracservis.state.IsEmriDurumu;
import com.aracservis.state.TamamlandiDurumu;

import java.time.LocalDateTime;

/**
 * Gözlemci 2: İş emri "Tamamlandı" durumuna geçtiğinde aracın servis geçmişine kayıt ekler.
 * (Yönerge: "Servis tamamlandığında araç servis geçmişi güncellenmelidir.")
 */
public class ServisGecmisiGozlemcisi implements IsEmriGozlemcisi {

    private final ServisGecmisiDao servisGecmisiDao;

    public ServisGecmisiGozlemcisi(ServisGecmisiDao servisGecmisiDao) {
        this.servisGecmisiDao = servisGecmisiDao;
    }

    @Override
    public void durumDegisti(IsEmri isEmri, IsEmriDurumu eskiDurum, IsEmriDurumu yeniDurum) {
        if (!(yeniDurum instanceof TamamlandiDurumu) || servisGecmisiDao.isEmriIcinVarMi(isEmri.getId())) {
            return;
        }
        ServisGecmisi kayit = new ServisGecmisi();
        kayit.setAracId(isEmri.getAracId());
        kayit.setIsEmriId(isEmri.getId());
        kayit.setTarih(isEmri.getTamamlanma() != null ? isEmri.getTamamlanma() : LocalDateTime.now());
        kayit.setKilometre(isEmri.getAracKilometre());
        kayit.setYapilanIslemler(isEmri.getIslemlerMetni());
        kayit.setUcret(isEmri.getNihaiUcret() == null ? 0 : isEmri.getNihaiUcret());
        servisGecmisiDao.ekle(kayit);
    }
}

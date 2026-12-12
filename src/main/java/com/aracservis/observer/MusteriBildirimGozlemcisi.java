package com.aracservis.observer;

import com.aracservis.dao.BildirimDao;
import com.aracservis.model.IsEmri;
import com.aracservis.state.IsEmriDurumu;
import com.aracservis.state.TamamlandiDurumu;

/** Gözlemci 1: İş emrinin her durum değişikliğinde araç sahibine bildirim gönderir. */
public class MusteriBildirimGozlemcisi implements IsEmriGozlemcisi {

    private final BildirimDao bildirimDao;

    public MusteriBildirimGozlemcisi(BildirimDao bildirimDao) {
        this.bildirimDao = bildirimDao;
    }

    @Override
    public void durumDegisti(IsEmri isEmri, IsEmriDurumu eskiDurum, IsEmriDurumu yeniDurum) {
        String mesaj;
        if (eskiDurum == null) {
            mesaj = isEmri.getPlaka() + " plakalı aracınız için iş emri #" + isEmri.getId()
                    + " oluşturuldu. Tahmini maliyet: " + isEmri.getTahminiMaliyetMetni() + ".";
        } else if (yeniDurum instanceof TamamlandiDurumu) {
            mesaj = isEmri.getPlaka() + " plakalı aracınızın bakım/onarımı tamamlandı. "
                    + "Servis ücreti: " + isEmri.getUcretMetni() + ". Aracınızı teslim alabilirsiniz.";
        } else {
            mesaj = isEmri.getPlaka() + " plakalı aracınızın iş emri #" + isEmri.getId()
                    + " durumu: " + eskiDurum.getAd() + " → " + yeniDurum.getAd() + ".";
        }
        bildirimDao.bildirimGonder(isEmri.getMusteriId(), mesaj);
    }
}

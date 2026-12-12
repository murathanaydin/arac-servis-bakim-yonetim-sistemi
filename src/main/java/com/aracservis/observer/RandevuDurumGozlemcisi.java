package com.aracservis.observer;

import com.aracservis.dao.RandevuDao;
import com.aracservis.model.IsEmri;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.state.IptalEdildiDurumu;
import com.aracservis.state.IsEmriDurumu;
import com.aracservis.state.TamamlandiDurumu;

/**
 * Gözlemci 3: İş emri tamamlandığında veya iptal edildiğinde bağlı randevunun durumunu
 * da güncelleyerek randevu ile iş emrinin tutarlı kalmasını sağlar.
 */
public class RandevuDurumGozlemcisi implements IsEmriGozlemcisi {

    private final RandevuDao randevuDao;

    public RandevuDurumGozlemcisi(RandevuDao randevuDao) {
        this.randevuDao = randevuDao;
    }

    @Override
    public void durumDegisti(IsEmri isEmri, IsEmriDurumu eskiDurum, IsEmriDurumu yeniDurum) {
        if (yeniDurum instanceof TamamlandiDurumu) {
            randevuDao.durumGuncelle(isEmri.getRandevuId(), RandevuDurumu.TAMAMLANDI);
        } else if (yeniDurum instanceof IptalEdildiDurumu) {
            randevuDao.durumGuncelle(isEmri.getRandevuId(), RandevuDurumu.IPTAL_EDILDI);
        }
    }
}

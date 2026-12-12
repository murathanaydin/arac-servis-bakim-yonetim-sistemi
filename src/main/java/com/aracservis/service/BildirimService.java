package com.aracservis.service;

import com.aracservis.dao.BildirimDao;
import com.aracservis.model.Bildirim;
import com.aracservis.model.Kullanici;
import com.aracservis.util.SessionManager;

import java.util.List;

/** Oturumdaki kullanıcının bildirimleri. */
public class BildirimService {

    private final BildirimDao dao = new BildirimDao();

    public List<Bildirim> bildirimlerim() {
        return dao.kullanicininBildirimleri(aktif().getId());
    }

    public int okunmamisSayisi() {
        return dao.okunmamisSayisi(aktif().getId());
    }

    public void tumunuOkunduYap() {
        dao.tumunuOkunduYap(aktif().getId());
    }

    private Kullanici aktif() {
        Kullanici k = SessionManager.getInstance().getAktifKullanici();
        if (k == null) {
            throw new IllegalStateException("Oturum yok");
        }
        return k;
    }
}

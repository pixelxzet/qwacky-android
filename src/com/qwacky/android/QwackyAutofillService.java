package com.qwacky.android;

import android.app.assist.AssistStructure;
import android.content.SharedPreferences;
import android.os.CancellationSignal;
import android.service.autofill.AutofillService;
import android.service.autofill.Dataset;
import android.service.autofill.FillCallback;
import android.service.autofill.FillContext;
import android.service.autofill.FillRequest;
import android.service.autofill.FillResponse;
import android.service.autofill.SaveCallback;
import android.service.autofill.SaveRequest;
import android.text.InputType;
import android.view.View;
import android.view.autofill.AutofillId;
import android.view.autofill.AutofillValue;
import android.widget.RemoteViews;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Isi otomatis Qwacky: menawarkan alamat utama dan alamat @duck.com yang
 * tersimpan sebagai pilihan saat user mengisi kolom email di aplikasi
 * lain. Datanya dibaca dari simpanan lokal aplikasi yang sama (daftar
 * akun aktif dan alamatnya) - tidak ada jaringan dan tidak ada izin
 * tambahan. Service ini hanya berjalan bila user mengaktifkannya di
 * Pengaturan HP > Isi otomatis.
 */
public class QwackyAutofillService extends AutofillService {

    @Override
    public void onFillRequest(FillRequest request, CancellationSignal cancellationSignal,
                              FillCallback callback) {
        try {
            List<FillContext> contexts = request.getFillContexts();
            if (contexts.isEmpty()) {
                callback.onSuccess(null);
                return;
            }
            AssistStructure structure = contexts.get(contexts.size() - 1).getStructure();
            List<AutofillId> kolomEmail = new ArrayList<>();
            for (int i = 0; i < structure.getWindowNodeCount(); i++) {
                cariKolomEmail(structure.getWindowNodeAt(i).getRootViewNode(), kolomEmail);
            }
            if (kolomEmail.isEmpty()) {
                callback.onSuccess(null);
                return;
            }
            List<String> alamat = daftarAlamat();
            if (alamat.isEmpty()) {
                callback.onSuccess(null);
                return;
            }
            FillResponse.Builder builder = new FillResponse.Builder();
            for (String a : alamat) {
                RemoteViews tampilan = new RemoteViews(getPackageName(), R.layout.autofill_item);
                tampilan.setTextViewText(R.id.autofill_text, a);
                Dataset.Builder dataset = new Dataset.Builder(tampilan);
                for (AutofillId id : kolomEmail) {
                    dataset.setValue(id, AutofillValue.forText(a), tampilan);
                }
                builder.addDataset(dataset.build());
            }
            callback.onSuccess(builder.build());
        } catch (Exception e) {
            try {
                callback.onSuccess(null);
            } catch (Exception ignored) { }
        }
    }

    @Override
    public void onSaveRequest(SaveRequest request, SaveCallback callback) {
        // Qwacky tidak menyimpan apa pun dari aplikasi lain.
        callback.onSuccess();
    }

    /** Telusuri pohon tampilan dan kumpulkan kolom yang tampak seperti kolom email. */
    private void cariKolomEmail(AssistStructure.ViewNode node, List<AutofillId> hasil) {
        if (node == null) return;
        if (tampakSepertiEmail(node) && node.getAutofillId() != null
                && !hasil.contains(node.getAutofillId())) {
            hasil.add(node.getAutofillId());
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            cariKolomEmail(node.getChildAt(i), hasil);
        }
    }

    private boolean tampakSepertiEmail(AssistStructure.ViewNode node) {
        String[] hints = node.getAutofillHints();
        if (hints != null) {
            for (String h : hints) {
                if (h != null && h.toLowerCase().contains("email")) return true;
            }
        }
        int variasi = node.getInputType() & InputType.TYPE_MASK_VARIATION;
        if (variasi == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                || variasi == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS) {
            return true;
        }
        String petunjuk = node.getHint();
        if (petunjuk != null && petunjuk.toLowerCase().contains("email")) return true;
        String idEntry = node.getIdEntry();
        if (idEntry != null && idEntry.toLowerCase().contains("email")) return true;
        return false;
    }

    /**
     * Alamat yang ditawarkan: alamat utama akun aktif lebih dulu, lalu
     * alamat tersimpan akun itu. Skema kunci sama dengan MainActivity.
     */
    private List<String> daftarAlamat() {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        try {
            SharedPreferences prefs = getSharedPreferences("qwacky_data", MODE_PRIVATE);
            String user = prefs.getString("current_account", null);
            if (user == null || user.isEmpty()) return new ArrayList<>();
            set.add(user + "@duck.com");
            String awalan = "akun::" + user + "::";
            tambahDariJson(set, prefs.getString(awalan + "local_addresses", "[]"));
            tambahDariJson(set, prefs.getString(awalan + "dashboard_addresses", "[]"));
            // Alamat yang sedang di tempat sampah tidak ditawarkan.
            try {
                org.json.JSONObject sampah = new org.json.JSONObject(
                        prefs.getString(awalan + "trash_map", "{}"));
                java.util.Iterator<String> it = sampah.keys();
                while (it.hasNext()) {
                    set.remove(it.next() + "@duck.com");
                }
            } catch (Exception ignored) { }
            // Alamat yang sudah dihapus selamanya tidak ditawarkan.
            try {
                JSONArray terhapus = new JSONArray(
                        prefs.getString(awalan + "deleted_list", "[]"));
                for (int i = 0; i < terhapus.length(); i++) {
                    set.remove(terhapus.getString(i) + "@duck.com");
                }
            } catch (Exception ignored) { }
        } catch (Exception ignored) { }
        return new ArrayList<>(set);
    }

    private void tambahDariJson(LinkedHashSet<String> set, String json) {
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                String v = arr.getString(i);
                if (!v.contains("@")) v = v + "@duck.com";
                set.add(v);
            }
        } catch (Exception ignored) { }
    }
}

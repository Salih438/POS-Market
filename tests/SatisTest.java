import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SatisTest {
    public static void main(String[] args) throws Exception {
        kontrol(!Files.exists(Path.of("salih.db")), "Testi boş bir klasörde çalıştırın.");
        DatabaseManager kasa = new DatabaseManager();
        DatabaseManager ikinciKasa = new DatabaseManager();
        kontrol(kasa.urunEkle("Elma", "Meyve", "KG", 10, 0.3), "Elma eklendi");
        kontrol(kasa.urunEkle("Süt", "Süt", "Adet", 10, 1), "Süt eklendi");

        kontrol(kasa.satisiTamamla(3, List.of(satir(1, 0.1), satir(1, 0.2)))
                == DatabaseManager.SatisSonucu.BASARILI, "Ondalık ve tekrarlı satırlar satılmalı");
        kontrol(sayi("SELECT stock FROM products WHERE id = 1") == 0, "Ondalık stok sıfırlanmalı");

        kontrol(kasa.satisiTamamla(20, List.of(satir(2, 1), satir(1, 1)))
                == DatabaseManager.SatisSonucu.YETERSIZ_STOK, "İkinci satırdaki stok eksikliği reddedilmeli");
        kontrol(kasa.satisiTamamla(10, List.<Object[]>of(satir(999, 1)))
                == DatabaseManager.SatisSonucu.YETERSIZ_STOK, "Silinmiş ürün reddedilmeli");
        kontrol(kasa.satisiTamamla(10, List.<Object[]>of(new Object[]{2, "Süt", "Adet", Double.NaN, 10d}))
                == DatabaseManager.SatisSonucu.GECERSIZ_SEPET, "Geçersiz miktar reddedilmeli");
        kontrol(sayi("SELECT stock FROM products WHERE id = 2") == 1, "Başarısız satış stok değiştiremez");
        kontrol(sayi("SELECT count(*) FROM invoices") == 1 && sayi("SELECT count(*) FROM invoice_items") == 2,
                "Başarısız satış fatura bırakamaz");

        sql("CREATE TRIGGER test_fatura_hatasi BEFORE INSERT ON invoice_items"
                + " BEGIN SELECT RAISE(ABORT, 'test satır hatası'); END");
        kontrol(kasa.satisiTamamla(10, List.<Object[]>of(satir(2, 1)))
                == DatabaseManager.SatisSonucu.KAYIT_HATASI, "Kayıt hatası ayrı bildirilmeli");
        kontrol(sayi("SELECT stock FROM products WHERE id = 2") == 1 && sayi("SELECT count(*) FROM invoices") == 1,
                "Satır yazma hatası stok ve faturayı geri almalı");
        sql("DROP TRIGGER test_fatura_hatasi");

        var basla = new CountDownLatch(1);
        var havuz = Executors.newFixedThreadPool(2);
        try {
            var ilk = havuz.submit(() -> {
                basla.await();
                return kasa.satisiTamamla(10, List.<Object[]>of(satir(2, 1)));
            });
            var ikinci = havuz.submit(() -> {
                basla.await();
                return ikinciKasa.satisiTamamla(10, List.<Object[]>of(satir(2, 1)));
            });
            basla.countDown();
            var sonuclar = List.of(ilk.get(10, TimeUnit.SECONDS), ikinci.get(10, TimeUnit.SECONDS));
            kontrol(sonuclar.contains(DatabaseManager.SatisSonucu.BASARILI)
                    && sonuclar.contains(DatabaseManager.SatisSonucu.YETERSIZ_STOK), "Son ürünü tek kasa alabilmeli");
        } finally {
            havuz.shutdownNow();
        }
        kontrol(sayi("SELECT stock FROM products WHERE id = 2") == 0, "Son stok sıfır olmalı");
        kontrol(sayi("SELECT count(*) FROM invoices") == 2 && sayi("SELECT count(*) FROM invoice_items") == 3,
                "Son ürüne ait tek fatura ve satır olmalı");
        System.out.println("POS stok ve satış kontrolleri geçti.");
    }

    private static Object[] satir(int id, double miktar) {
        return new Object[]{id, "Test ürünü", "KG", miktar, 10 * miktar};
    }

    private static void sql(String ifade) throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:salih.db");
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(ifade);
        }
    }

    private static double sayi(String sql) throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:salih.db");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getDouble(1);
        }
    }

    private static void kontrol(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }
}

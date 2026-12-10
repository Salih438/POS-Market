# Hipermarket POS System (Hypermarket Kasa ve Depo Otomasyonu)

Bu proje, Java (Swing) ve SQLite kullanarak geliştirilmiş, kapsamlı bir satış ve stok yönetim otomasyonudur. Küçük ve orta ölçekli işletmelerin ihtiyaç duyabileceği tüm temel süreçleri yönetmek üzere tasarlanmıştır.

## 🚀 Öne Çıkan Özellikler
- **Çoklu Satış Modu:** Hem Adet hem de Kilogram bazlı ürün satışı yapabilir.
- **Arka Ofis Yönetimi:** Satış ekranından bağımsız, ayrı bir pencerede ürün ekleme, düzenleme ve stok yönetimi.
- **Klavye Odaklı Kullanım:** Hızlı satış için "Enter" ile sepete ekleme, klavye ile sayısal giriş ve hızlı ödeme (Numpad) desteği.
- **Transaction Yönetimi:** Hatalı işlemlere karşı ACID prensibiyle çalışan güvenli satış kaydı.
- **Geçmiş Analizi:** Yapılan tüm satışların fatura dökümleri ve içerik analizi.

## 🛠️ Kullanılan Teknolojiler
- **Java Swing:** Modern ve Flat Design arayüz.
- **SQLite:** Hafif ve hızlı yerel veritabanı.
- **OOP Mimari:** Sorumlulukların ayrılığı prensibine dayalı modüler kod yapısı.

## 💻 Nasıl Çalıştırılır?
1. JDK yüklü olduğundan emin olun.
2. Projeyi bilgisayarınıza klonlayın.
3. SQLite JDBC kütüphanesini projeye ekleyin.
4. `Main` sınıfını çalıştırın.

## Satışta stok kontrolü

Ödeme alınırken stok veritabanından yeniden kontrol edilir. Bir ürün silinmişse veya stok yetersizse fatura, satış satırları ve stok güncellemeleri birlikte geri alınır. Kasa ekranı güncel ürün listesini yükler ve sepetin yeniden hazırlanmasını ister.

## SQLite regresyon testi

Java 17 ve SQLite JDBC ile test sınıfını derleyin. PowerShell'de, depo kökünde `$sqliteJdbc` değişkenine JDBC ve gerekiyorsa SLF4J JAR dosyalarının bulunduğu dizini girin. Test kendi `salih.db` dosyasını geçici bir klasörde oluşturur.

```powershell
$classes = Join-Path ([System.IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
$testDir = Join-Path $classes "test"
New-Item -ItemType Directory -Path $testDir -Force | Out-Null
javac --release 17 -encoding UTF-8 -d $classes (Get-ChildItem src,tests -Filter *.java).FullName
if ($LASTEXITCODE -ne 0) { throw "Derleme başarısız" }
Push-Location $testDir
try { java -cp "$classes;$sqliteJdbc\*" SatisTest } finally { Pop-Location }
```

---
*Developed by Salih Balta.*

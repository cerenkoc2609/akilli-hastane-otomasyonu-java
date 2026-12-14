# Akıllı Hastane - Triyaj ve Hasta Güvenliği Otomasyonu

- **Ders:** BLP 203 Nesne Tabanlı Programlama
- **Öğretim Görevlisi:** Öğr. Gör. Hasan BALCI
- **5. Grup:** Ceren Koç (Grup Başkanı), İdil Derin Yarçın, Muhammed Furkan Gençkurt

## Proje Hakkında

Acil servise gelen hastaları vital bulgularına göre değerlendirip Kırmızı / Sarı / Yeşil alana
atayan bir Java Swing uygulaması. Hastalar risk puanına göre otomatik sıralanıyor, doktorlara
dengeli dağıtılıyor ve reçete yazılırken ilaç güvenliği kontrol ediliyor.

## Ortak Kısım (Klasik Hastane Otomasyonu)

Ortak kısmı üçümüz paylaştık.

- Ceren Koç: `HastaneYoneticisi`, rol bazlı giriş (yönetici, doktor, hemşire), `Kisi` / `Personel` / `Hemsire` sınıfları, personel listesi ve işlem geçmişi ekranları
- İdil Derin Yarçın: `Hasta` sınıfı, yeni hasta kayıt formu, klavye kuralları ve hatalı veri kontrolleri (`Dogrulama`)
- Muhammed Furkan Gençkurt: ana pencere, istatistik ekranı ve hocamızın örnek projesindeki tasarım sınıflarının uyarlanması

Birim testlerinde herkes kendi kısmının testlerini yazdı.

## Modül 1 - Reçete & İlaç Etkileşim / Alerji Güvenlik Kontrolü

Sorumlu: İdil Derin Yarçın

- Reçeteye ilaç eklerken hastanın alerjilerine ve kronik hastalıklarına bakıyoruz.
- İlaç, reçetedeki başka bir ilaçla etkileşime giriyorsa eklenmiyor.
- Risk varsa kendi yazdığımız `IlacEtkilesimException` fırlatılıyor, try-catch ile yakalayıp ekranda uyarı gösteriyoruz.

Dosyalar: `Ilac`, `Recete`, `RiskEtiketi`, `IlacEtkilesimException`, `ReceteKontrolServisi`, `ReceteDiyalog`

## Modül 2 - Poliklinik ve Doktor Yük Dengeleme / Kapasite Kuralı

Sorumlu: Ceren Koç

- Her doktorun bir kapasitesi var. Hasta sayısı private tutuluyor, sadece kontrollü metotlarla değişiyor.
- Poliklinik listesinde her polikliniğin yanında örnek şikayetler yazıyor, seçerken yol gösteriyor.
- Yeni hasta, poliklinikteki en az dolu doktora atanıyor.
- Doluluk %85'i geçince uyarı veriyoruz, poliklinik dolunca Kaydet butonu pasif oluyor.
- Dolu doktora hasta atanmak istenirse `KapasiteAsimiException` fırlatılıyor.

Dosyalar: `Doktor`, `Poliklinik`, `Kapasiteli`, `KapasiteAsimiException`, `DoktorDolulukPaneli`

## Modül 3 - Akıllı Triyaj ve Dinamik Sıra Önceliklendirme

Sorumlu: Muhammed Furkan Gençkurt

- Ateş, nabız, SpO2, ağrı, yaş ve kronik durumlara göre risk puanı hesaplıyoruz.
- Puana göre Kırmızı / Sarı / Yeşil alan atanıyor, kritik bir bulgu varsa hasta direkt Kırmızı Alana geçiyor.
- Çocuk, yetişkin ve yaşlı hasta için ayrı sınıflar yaptık, yaş risk puanını her biri kendisi hesaplıyor.
- Sıra Comparator ile otomatik güncelleniyor. Canlı izleme açılınca Timer her 3 saniyede bir saatlik ölçüm yapıyor, değerler değişiyor ve sıra kendiliğinden yenileniyor.

Dosyalar: `CocukHasta`, `YetiskinHasta`, `YasliHasta`, `VitalBulgular`, `TriyajSeviyesi`, `TriyajSonucu`, `TriyajMotoru`, `HastaOncelikKarsilastirici`, `HastaDetayDiyalog`

## Çalıştırma

1. Projeyi IntelliJ IDEA ile açın (File → Open, proje klasörünü seçin).
2. JDK seçili değilse 17 veya üstü bir JDK seçin.
3. `src/Main.java` dosyasına sağ tıklayıp Run deyin.

Testler için `src/test/SistemTestleri.java` dosyasına sağ tıklayıp Run deyin.

## Giriş Bilgileri

| Rol | Kullanıcı adı | Şifre | Yapabildikleri |
|---|---|---|---|
| Yönetici | `admin` | `admin123` | Tüm işlemler, hasta silme, personel ve raporlar |
| Doktor | `doktor` | `doktor123` | Hasta ekler, muayene eder, reçete yazar |
| Hemşire | `hemsire` | `hemsire123` | Hasta ekler, vitalleri izler, detay görür |

3 kez yanlış girilirse program kapanır.

## T.C. Kimlik No Kuralı

11 haneli olmalı, sadece rakam içermeli ve 0 ile başlamamalı. Denemelerde gerçek kimlik numarası kullanmayın, 12345678901 gibi uydurma bir numara yeterli.

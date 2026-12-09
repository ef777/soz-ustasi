<p align="center"><img src="docs/ikon.png" width="110" alt="Söz Ustası simgesi"></p>

# SÖZ USTASI — 3D Canlı Kelime Yarışması

Canlı TV yarışması havasında, **Three.js** ile yapılmış bir Türkçe kelime oyunu. Tarayıcıda ve **Android**'de çalışır.
Sunucu tanımı okur, sen kelimeyi bilmeye çalışırsın: süre akar, harf alırsın, seyirci alkışlar, ışıklar yanar.

| | |
|---|---|
| **▶ Tarayıcıda oyna** | https://ef777.github.io/soz-ustasi/ |
| **📱 Android APK indir** | [Son sürüm (Releases)](https://github.com/ef777/soz-ustasi/releases/latest) |

![Oynanış](docs/demo.gif)

> Kurulum yok, sunucu yok, derleme yok: tek bir HTML dosyası + kelime havuzu. Android uygulaması da aynı dosyayı paketler.

---

## Özellikler

- **20.000+ Türkçe kelime**, 4 zorluk seviyesi: TDK Güncel Türkçe Sözlük tanımlarından üretilmiş, kullanım sıklığına göre derecelendirilmiş.
  | Seviye | Kelime | Ana süre | Cevap süresi |
  |---|---|---|---|
  | Kolay | ~1.500 | 5 dk | 30 sn |
  | Normal | ~2.400 | 4 dk | 20 sn |
  | Zor | ~8.600 | 4 dk | 15 sn |
  | Uzman | ~7.700 | 4 dk | 12 sn |
- **Konuşan sunucu**: tarayıcının Türkçe sesiyle soruları okur, harf alınca, seri yakalayınca, süre azalınca yorum yapar (ses yoksa altyazı gösterilir).
- **Gerilim anı**: cevabı verince sunucu tekrarlar, davul çalar, kamera panoya döner, sonra doğru/yanlış açılır.
- **Canlı yayın rejisi**: geniş plan, sunucu/yarışmacı yakın planları, seyirci planı, kamera geçişleri, alt yazı bantları (lower third).
- **Stüdyo**: LED ekran duvar, hareketli spot ışıkları ve ışık huzmeleri, yansıyan zemin, seyirci, konfeti, bloom + alan derinliği + TV kamera efekti.
- **Prosedürel ses**: müzik, alkış, davul, seyirci tepkileri. Hepsi WebAudio ile üretilir, ses dosyası yok. Son 30 saniyede müzik hızlanır.
- Seri (🔥), puan eşikleri, süre uyarıları, rekor tablosu, son çıkan kelimeleri tekrar sormama.
- **Grafik kalitesi** seçimi (Yüksek / Orta / Düşük): zayıf ekran kartlarında da çalışır.

- **📅 Günün Yarışması:** Her gün herkese aynı 14 soru sorulur. Skorunu paylaşıp arkadaşlarınla karşılaştırabilirsin.
- **📖 Kelime Defteri:** Sorulan her kelime tanımıyla birlikte kaydedilir. "Bilemediklerim" listesinden tekrar çalışabilirsin. Yarışma sayısı, en iyi skor, isabet oranı ve en uzun seri istatistikleri de burada.
- **Paylaş:** Sonucu 🟩🟥🟨 kareleriyle metin olarak paylaşırsın.

## 📱 Android sürümü

| | |
|---|---|
| ![Telefonda oyun](docs/mobil-oyun.jpg) | ![Ekran klavyesi](docs/mobil-klavye.jpg) |
| Telefonda (gerçek cihaz) | Türkçe Q ekran klavyesi |
| ![Sunucu](docs/mobil-sunucu.jpg) | ![Menü](docs/mobil-menu.jpg) |
| Sunucu, telefonun Türkçe sesiyle konuşur | Menü: Günün Yarışması, Kelime Defteri |

Web sürümünden farklı olarak Android uygulamasında şunlar var:

- **İnternetsiz çalışır:** Three.js ve 20.000 kelime APK'nın içinde (~800 KB).
- **Telefonun kendi Türkçe sesi:** Sunucu, Google veya Samsung TTS ile konuşur.
- **Titreşim:** Harf alırken, cevap verirken, doğru/yanlış açılırken ve son saniyelerde titrer.
- **Türkçe Q ekran klavyesi:** Sistem klavyesi açılmaz, sahne kapanmaz.
- **Ekran düzeni:** Yatay tam ekran, ekran kararmaz, çentikli ekran desteği.
- **Geri tuşu:** Oyunu duraklatır. Uygulama arka plana geçince oyun kendiliğinden durur.
- **Paylaşım:** Skor Android paylaşım menüsüyle gönderilir.

**Kurulum:** [Releases](https://github.com/ef777/soz-ustasi/releases/latest) sayfasından `SozUstasi-*.apk` dosyasını indir ve aç. Android "bilinmeyen kaynak" izni isteyebilir. En az Android 8.0 gerekir.

**Kaynaktan derlemek için:**

```bash
cd android
./gradlew assembleRelease        # Windows: gradlew.bat assembleRelease
# çıktı: android/app/build/outputs/apk/release/app-release.apk
adb install -r app/build/outputs/apk/release/app-release.apk
```

Derleme, depo kökündeki `index.html`, `words.js` ve `vendor/` dosyalarını otomatik olarak APK'ya kopyalar. Oyunda yaptığın değişiklik iki platforma da yansır.
Telefonun tarayıcısında açınca da web sürümü dokunmatik moda geçer: ekran klavyesi, duraklat düğmesi ve titreşim burada da çalışır.

## Kurallar

- 4'ten 10 harfe kadar her uzunlukta **2 soru**, toplam **14 soru**.
- Her harf **100 puan** değerindedir.
- **Harf al** (Boşluk): rastgele bir harf açılır, sorunun değeri 100 düşer.
- **Cevapla** (Enter ya da doğrudan yazmaya başla): ana süre durur, cevap süresi başlar.
- Doğru cevap sorunun değeri kadar puan kazandırır. Yanlış cevap veya süre dolması aynı miktarı kaybettirir.
- Ana süre biterse yarışma biter.

## Kontroller

| Tuş | İşlev |
|---|---|
| `Boşluk` | Harf al |
| `Enter` / harf yazmak | Cevap moduna geç |
| `Enter` | Cevabı gönder |
| `Esc` | Duraklat (telefonda ⏸ düğmesi / geri tuşu) |
| `M` | Sesi aç/kapat |

## Ekran görüntüleri

| | |
|---|---|
| ![Stüdyo](docs/studyo.jpg) | ![Menü](docs/menu.jpg) |
| Stüdyo, geniş plan | Menü ve zorluk seçimi |
| ![Soru](docs/soru.jpg) | ![Harf al](docs/harf-al.jpg) |
| Soru okunuyor | Harf alındı |
| ![Cevap](docs/cevap.jpg) | ![Doğru](docs/dogru.jpg) |
| Cevap yazılıyor | Doğru cevap |
| ![Sunucu](docs/sunucu.jpg) | ![Yarışmacı](docs/yarismaci.jpg) |
| Sunucu yakın plan | Yarışmacı tanıtımı |

## Yerelde çalıştırma

```bash
git clone https://github.com/ef777/soz-ustasi.git
cd soz-ustasi
python -m http.server 8000   # → http://localhost:8000  (tamamen çevrimdışı çalışır)
```

`index.html` dosyasını çift tıklayarak da açabilirsin. Bu durumda tarayıcı yerel modüllere izin vermediği için Three.js CDN'den yüklenir ve internet gerekir.

**Ses ipucu:** Sunucunun en doğal Türkçe sesi **Microsoft Edge**'deki *"Microsoft Emel Online (Natural)"*.
Chrome'da Türkçe ses yoksa oyun altyazıyla devam eder.

**Görüntü sorunu olursa** (kararma, takılma): menüden *Grafik → Orta* veya *Düşük* seç.

## Dosyalar

| Dosya | Açıklama |
|---|---|
| `index.html` | Oyunun tamamı (Three.js sahnesi, oyun mantığı, ses, arayüz, dokunmatik mod) |
| `words.js` | Kelime havuzu (`window.WORDS`, zorluk seviyesine göre) |
| `vendor/three/` | Three.js 0.170 (sadece kullanılan modüller, MIT) |
| `android/` | Android uygulaması (WebView kabuğu + TTS/titreşim/paylaşım köprüsü) |
| `build_words.py` | Kelime havuzunu sözlük + sıklık listesinden üreten betik |
| `index_v1.html` | Oyunun ilk sürümü (karşılaştırma için) |

### Kelime havuzunu yeniden üretmek

```bash
python build_words.py gts.json.gz tr_50k.txt words.js
```

- `gts.json.gz`: TDK GTS verisi ([Kabraxist/guncel-turkce-sozluk-stardict](https://github.com/Kabraxist/guncel-turkce-sozluk-stardict))
- `tr_50k.txt`: Türkçe sıklık listesi ([hermitdave/FrequencyWords](https://github.com/hermitdave/FrequencyWords))

Betik şunları yapar:

- 4–10 harfli, tek kelimelik maddeleri seçer ve her maddenin ilk anlamını alır.
- Argo ve hakaret içeren maddeleri eler.
- Cevabın kökünü içeren tanımları atar.
- Kelimeleri sıklığa göre zorluk seviyelerine dağıtır.

## Teknik notlar

- Three.js 0.170 (importmap; yerel kopya, `file://` ile açılınca CDN).
- Android: `WebView`, dosyaları `https://appassets.androidplatform.net/` sahte adresinden sunar, çünkü ES modülleri `file://` ile çalışmaz. JS köprüsünün adı `window.SozNative`: `speak`, `stopSpeak`, `vibrate`, `share`.
- Efekt zinciri: EffectComposer (MSAA HalfFloat), Bokeh DOF, UnrealBloom, özel TV geçişi (vinyet, gren, renk sapması).
- Bazı GPU'larda (ör. Intel Arc) shader'da oluşan NaN pikseller bloom ile siyah karelere dönüşebiliyor. Bunu önlemek için bloom'dan önce bir *sanitize* geçişi NaN/Inf değerleri temizler.
- Sunucu sesi: `speechSynthesis` (tr-TR).

## Lisans ve kaynaklar

- Kod: [MIT](LICENSE). Three.js: MIT (`vendor/three/LICENSE`).
- Kelime tanımları **TDK Güncel Türkçe Sözlük** verisinden türetilmiştir. Hakları Türk Dil Kurumu'na aittir. Bu veri yalnızca eğitim ve eğlence amaçlı, ticari olmayan kullanım için eklenmiştir.
- Sıklık verisi: hermitdave/FrequencyWords (CC BY-SA 4.0).
- Oyun, televizyondaki kelime yarışması formatlarından **esinlenmiş özgün** bir yapımdır. Sunucu, yarışma adı ve tasarım hayalîdir. Herhangi bir TV programıyla bağlantısı yoktur.

Katkılar, hata bildirimleri ve yeni kelime/ipucu önerileri memnuniyetle karşılanır. 🎙️

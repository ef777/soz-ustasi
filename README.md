# SÖZ USTASI — 3D Canlı Kelime Yarışması

Tarayıcıda çalışan, **Three.js** ile yapılmış, canlı TV yarışması havasında bir Türkçe kelime oyunu.
Sunucu tanımı okur, sen kelimeyi bilmeye çalışırsın: süre akar, harf alırsın, seyirci alkışlar, ışıklar yanar.

**▶ Hemen oyna:** https://ef777.github.io/soz-ustasi/

![Oynanış](docs/demo.gif)

> Kurulum yok, sunucu yok, derleme yok: tek bir HTML dosyası + kelime havuzu.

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
| `Esc` | Duraklat |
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

İnternet bağlantısı gerekir, çünkü Three.js CDN'den yüklenir.

```bash
git clone https://github.com/ef777/soz-ustasi.git
cd soz-ustasi
# index.html dosyasını Chrome / Edge ile açman yeterli.
# İstersen yerel sunucu ile:
python -m http.server 8000   # → http://localhost:8000
```

**Ses ipucu:** Sunucunun en doğal Türkçe sesi **Microsoft Edge**'deki *"Microsoft Emel Online (Natural)"*.
Chrome'da Türkçe ses yoksa oyun altyazıyla devam eder.

**Görüntü sorunu olursa** (kararma, takılma): menüden *Grafik → Orta* veya *Düşük* seç.

## Dosyalar

| Dosya | Açıklama |
|---|---|
| `index.html` | Oyunun tamamı (Three.js sahnesi, oyun mantığı, ses, arayüz) |
| `words.js` | Kelime havuzu (`window.WORDS`, zorluk seviyesine göre) |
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

- Three.js 0.170 (importmap ile CDN).
- Efekt zinciri: EffectComposer (MSAA HalfFloat), Bokeh DOF, UnrealBloom, özel TV geçişi (vinyet, gren, renk sapması).
- Bazı GPU'larda (ör. Intel Arc) shader'da oluşan NaN pikseller bloom ile siyah karelere dönüşebiliyor. Bunu önlemek için bloom'dan önce bir *sanitize* geçişi NaN/Inf değerleri temizler.
- Sunucu sesi: `speechSynthesis` (tr-TR).

## Lisans ve kaynaklar

- Kod: [MIT](LICENSE).
- Kelime tanımları **TDK Güncel Türkçe Sözlük** verisinden türetilmiştir. Hakları Türk Dil Kurumu'na aittir. Bu veri yalnızca eğitim ve eğlence amaçlı, ticari olmayan kullanım için eklenmiştir.
- Sıklık verisi: hermitdave/FrequencyWords (CC BY-SA 4.0).
- Oyun, televizyondaki kelime yarışması formatlarından **esinlenmiş özgün** bir yapımdır. Sunucu, yarışma adı ve tasarım hayalîdir. Herhangi bir TV programıyla bağlantısı yoktur.

Katkılar, hata bildirimleri ve yeni kelime/ipucu önerileri memnuniyetle karşılanır. 🎙️

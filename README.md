# Android Manual Control App

Bu klasör, FastAPI tabanlı manuel kontrol servisinize bağlanan sade Android uygulamasını içerir. Uygulama tek bir metin alanı (seçili hisse senedi kodu) ve iki buton ("Seçili Hissede Sat" ve "Tüm Pozisyonları Kapat") sunar.

## Kurulum Adımları
1. Flutter gerekmiyor; standart Android (Kotlin + Jetpack Compose) projesidir. Android Studio Giraffe+ veya komut satırında Gradle 8.5 kullanın.
2. `app/src/main/res/values/secrets.xml` dosyasındaki placeholder değerleri (veya tercihen `secrets.example.xml` dosyasını kopyalayarak) gerçek FastAPI servis bilgilerinizle güncelleyin:
   - `fastapi_base_url`: `http://100.121.163.5:8000` gibi Tailscale IP/port.
   - `fastapi_token`: FastAPI servisinde kullandığınız `ENGINE_REMOTE_TOKEN` değeri.
   - Değişiklikleri commit'lerken gerçek token'ı paylaşmamak için bu dosyayı `.git/info/exclude` içine de ekleyebilirsiniz.
3. Android Studio ile projeyi açın veya komut satırında Gradle wrapper oluşturup derleyin:

```powershell
cd android
gradle wrapper
./gradlew.bat assembleDebug
```

> Not: Depo boyutunu düşük tutmak için Gradle wrapper dosyaları eklenmedi. İlk derlemeden önce yukarıdaki `gradle wrapper` komutunu çalıştırmanız veya Android Studio içinden "Gradle wrapper" oluşturmanız gerekir.

4. Çıktı APK dosyası `app/build/outputs/apk/debug/app-debug.apk` yoluna düşer. APK'yı GitHub Releases bölümüne yükleyebilir veya doğrudan telefonunuza kopyalayabilirsiniz.

## Konfigürasyon Değişkenleri
| Anahtar               | Açıklama                                                                  |
|-----------------------|---------------------------------------------------------------------------|
| `fastapi_base_url`    | FastAPI servisinizin HTTP tabanı. Tailscale IP’sini kullanabilirsiniz.    |
| `fastapi_token`       | Bearer token (FastAPI `ENGINE_REMOTE_TOKEN`).                             |

Uygulama, bu değerleri build sırasında `R.string.fastapi_base_url` ve `R.string.fastapi_token` olarak çeker. Token derleme sonrası uygulamaya gömülü olur; APK’yı paylaşmadan önce yeni token üretmeniz önerilir.

## Özellik Özeti
- Jetpack Compose UI, sadece tek sayfa.
- OkHttp + Coroutines ile `POST /manual-sell` ve `POST /halt` çağrıları.
- Başarılı/başarısız durumlarda kullanıcıya anlık mesaj.
- Network Security Config ile Tailscale IP’nin HTTP bağlantısına izin.

## Test
Bu ortamda Android SDK bulunmadığından Gradle derlemesi çalıştırılamadı. Kod Compose Preview ve JVM birim testleriyle uyumlu olacak şekilde yazıldı. Lütfen Android Studio’da `Run > Run 'app'` veya `./gradlew assembleDebug` komutlarıyla doğrulayın.

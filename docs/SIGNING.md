# Firma release permanente (opzionale)

La CI genera APK debug e release unsigned anche senza chiave. Per ottenere un APK release installabile e aggiornabile stabilmente, crea un keystore sul tuo PC e conserva una copia offline protetta. Non commettere chiave e password nel repository.

Esempio (JDK, CMD Windows):

```
keytool -genkeypair -v -keystore baldphone-release.jks -alias baldphone -keyalg RSA -keysize 3072 -validity 10000
python -c "import base64; print(base64.b64encode(open('baldphone-release.jks','rb').read()).decode())"
```

Crea i repository secrets in Settings > Secrets and variables > Actions:

- ANDROID_KEYSTORE_BASE64: output della seconda riga, in una sola riga.
- ANDROID_KEYSTORE_PASSWORD: password keystore.
- ANDROID_KEY_ALIAS: baldphone (oppure il tuo alias).
- ANDROID_KEY_PASSWORD: password chiave (se identica, inserire la stessa).

La CI firma l'APK release già compilato usando apksigner e verifica la firma. L'APK `app-release-signed.apk` è incluso in Essentia-build-reports. Il debug può avere firma diversa: per passare da debug a release con chiavi diverse può servire disinstallare la versione precedente, perdendo i dati. Conserva la stessa chiave release per ogni aggiornamento. Non inviare keystore o password in chat. La procedura è predisposta ma non provata con chiavi reali in questo ambiente.

## Pubblicazione automatica

Dopo build e collaudo della beta, con tutti i secret configurati, crea e invia il tag `v0.9.10` (deve corrispondere a versionName):

```cmd
git tag v0.9.10
git push origin v0.9.10
```

Il job publish scarica esclusivamente l'artifact firmato e crea una prerelease con APK e SHA256SUMS.txt. Se manca la chiave o la firma fallisce, non viene pubblicato alcun APK. Non modificare un tag già pubblicato; incrementa versionCode e versionName per nuove versioni. Non pubblicare la 1.0 prima del collaudo.

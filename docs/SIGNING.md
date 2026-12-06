# Permanent release signing (PKCS12)

Use the same private signing key for every update of Essentia. A different key may prevent Android from installing the update. Keep your `.p12` file and its password in secure backups; never upload the file or password to the repository or share them in chat.

The workflow needs just two repository secrets (Settings > Secrets and variables > Actions):

- `KEYSTORE_BASE64`: the complete PKCS12 file encoded in Base64, without headers or footers.
- `KEYSTORE_PASSWORD`: the password used for both the keystore and its private key.

The PKCS12 file must contain a single signing key. Android `apksigner` selects its alias automatically. Multiple signing keys or separate key passwords require a different configuration; no arbitrary key is selected.

## Windows CMD (no Python or PowerShell needed)

Open CMD in the folder with your existing `.p12` file, outside the repository. Replace `nomefile.p12` with its actual name:

```cmd
certutil -encode "nomefile.p12" keystore_base64.txt
findstr /v /c:"-----" keystore_base64.txt > keystore_clean.txt
type keystore_clean.txt | clip
```

Paste the clipboard into `KEYSTORE_BASE64`, then enter the original password into `KEYSTORE_PASSWORD`. Wrapped lines, including CRLF, are accepted by the workflow. After saving both secrets:

```cmd
del keystore_base64.txt keystore_clean.txt
echo.|clip
```

Keep the original `.p12`. Do not generate a replacement if you already have a permanent signing key. If needed, and a JDK is available, check your existing key with `keytool -list -v -storetype PKCS12 -keystore nomefile.p12` (password prompted interactively).

## Build and release

Go to Actions > Android CI > Run workflow. With both secrets configured, the workflow signs the optimized APK and verifies the result before uploading `Essentia-signed`. Use this artifact for installation and updates. Debug APKs may use a different certificate. A partially configured pair of secrets fails the build; with neither secret, untagged builds still produce an unsigned release artifact; debug builds are available in the manual emulator workflow. Pull requests do not receive signing credentials through this step.

After testing the signed APK, publish by creating and pushing a version tag that matches `versionName`:

```cmd
git tag v0.9.10
git push origin v0.9.10
```

The publish job uses the signed artifact only and adds the APK and SHA-256 checksum to a GitHub prerelease. It requires both secrets for a tagged build. Do not reuse an already published tag. For a new application release, increase `versionName` and `versionCode`. No personal access token is needed by this workflow.


## Independent certificate pin (0.9.29+)

The two signing secrets remain unchanged. Set the optional repository **variable** `EXPECTED_APK_CERT_SHA256` (Settings > Secrets and variables > Actions > Variables) to the SHA-256 certificate fingerprint of an independently trusted, already installed/released signed Essentia APK. This is a public certificate digest, not a private key, password or APK file hash. Obtain it with `apksigner verify --print-certs Essentia-0.9.28.apk` and copy `Signer #1 certificate SHA-256 digest`. The workflow fails before upload on a mismatch. Without the variable it verifies the signature, records the fingerprint and warns that the signing identity is not independently pinned. The digest is included in `reports/apk-signing-certificate.txt`.

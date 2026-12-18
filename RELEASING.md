# Releasing Listenn for Android

The GitHub download uses the `freeRelease` variant and the existing Listenn distribution key. Update `versionName` and `versionCode` in `app/build.gradle.kts` before each release. The version code must increase so Android accepts the update.

## Check the release candidate

Run `./gradlew voiceUnitTest lintKotlin :app:lintFreeDebug` and the `:app:voiceDeviceFreeDebugAndroidTest` device suite. Test the candidate on a phone with the previous Listenn APK installed.

- Add a single chaptered audiobook and a multi-file folder. Create a bookmark, seek to a known timestamp, and record the current chapter and position.
- Install the signed candidate as an update. Open the library and check that the same books, bookmark, chapter, and position are still present. Force-stop Listenn, reopen it, and resume from that position.
- Remove the storage or revoke access to a test folder. Reopen the library, use **Reconnect audiobook folders**, and select the original folder. Confirm the book returns with its progress and bookmark.
- With the screen locked, pause and resume from the notification and a Bluetooth headset. Disconnect the headset during playback and check that playback pauses. Check that the sleep timer stops playback at the selected time or chapter boundary.
- With TalkBack and larger system text enabled, import a file, play it, and open the chapter picker and playback menu. Check that controls have understandable labels and are reachable without clipping.

## Publish from GitHub Actions

The repository needs two Actions secrets. Use the same PKCS#12 keystore and alias `listenn` that signed the existing GitHub APK.

- `LISTENN_KEYSTORE_BASE64` contains the base64-encoded contents of `listenn.p12`.
- `LISTENN_SIGNING_PASSWORD` contains that keystore’s password.

From **Actions → Publish Listenn Android release**, run the workflow on `main`. It runs CI, builds and verifies `Listenn.apk`, and publishes a versioned GitHub release with the APK and its SHA-256 checksum.

For an interim build, select **Publish a separately installable preview APK** when running the workflow. It publishes a debug prerelease that can be installed alongside the production app. The preview uses a separate library and needs no distribution keystore.

For a candidate signed on your own machine, place the keystore at `signing/listenn.p12` and supply the password in `LISTENN_SIGNING_PASSWORD`. Then run these commands.

```sh
./gradlew --no-configuration-cache :app:assembleFreeRelease
./scripts/verify-release-apk.sh app/build/outputs/apk/free/release/app-free-release.apk
```

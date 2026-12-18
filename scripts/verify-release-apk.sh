#!/usr/bin/env bash
set -euo pipefail

apk=${1:?Usage: verify-release-apk.sh APK}
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
apksigner=$(find "$ANDROID_HOME/build-tools" -name apksigner -type f | sort -V | tail -n 1)
if [[ -z "$apksigner" ]]; then
  echo 'Install Android SDK Build-Tools to verify the APK.' >&2
  exit 1
fi
tools_dir=${apksigner%/*}
badging=$("$tools_dir/aapt2" dump badging "$apk")

if ! grep -q "^package: name='io.github.falseavarice.listenn'" <<< "$badging"; then
  echo 'Unexpected application ID.' >&2
  exit 1
fi

if grep -q '^application-debuggable' <<< "$badging"; then
  echo 'Refusing to publish a debuggable APK.' >&2
  exit 1
fi

version_code=$(sed -n "s/^package: .*versionCode='\([0-9]*\)'.*/\1/p" <<< "$badging")
version=$(sed -n "s/^package: .*versionName='\([^']*\)'.*/\1/p" <<< "$badging")
if [[ ! "$version_code" =~ ^[0-9]+$ || "$version_code" -le 10007 || ! "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
  echo 'The APK needs a stable version name and a version code greater than the previous public build.' >&2
  exit 1
fi

# Use the certificate from the previously published Listenn.apk so this build can upgrade it.
published_signer=22713ab368ef5f51b7fae87ced9695d9ff8c1226492a5b2487082b95e24fd9e4
certificates=$("$apksigner" verify --print-certs "$apk")
signer=$(sed -n 's/^Signer #[0-9]* certificate SHA-256 digest: //p' <<< "$certificates")
if [[ "$signer" != "$published_signer" ]]; then
  echo 'The signing certificate differs from the previous Listenn APK.' >&2
  exit 1
fi

printf '%s\n' "$version"

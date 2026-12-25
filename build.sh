#!/usr/bin/env bash
set -euo pipefail

export LANG=C.UTF-8
export LC_ALL=C.UTF-8

PROJ="/storage/emulated/0/ken/Ai/公用AI项目/时区快切"
ANDROID_JAR="/root/android-sdk/platforms/android-35/android.jar"
AAPT2="/root/android-sdk/aapt2"
WORK="/tmp/tzbuild"
KEYSTORE="$PROJ/scripts/tzswitch-fix.jks"
OUT_APK="$PROJ/dist/tz-switch-1.4.2.apk"

rm -rf "$WORK"
mkdir -p "$WORK/src" "$WORK/res_clean" "$WORK/compiled_res" "$WORK/gen" "$WORK/classes" "$WORK/dex" "$PROJ/dist"

# Copy sources, manifest, resources, keystore to pure ASCII path (FUSE/Java UTF-8 safe)
cp -r "$PROJ/src/"* "$WORK/src/"
cp -r "$PROJ/res/"* "$WORK/res_clean/"
cp "$PROJ/AndroidManifest.xml" "$WORK/AndroidManifest.xml"
cp "$KEYSTORE" "$WORK/tzswitch-fix.jks"
rm -f "$WORK/res_clean/values/public.xml"

# 1. Compile & link resources with aapt2
"$AAPT2" compile --dir "$WORK/res_clean" -o "$WORK/compiled_res/res.zip"
"$AAPT2" link \
  -I "$ANDROID_JAR" \
  --manifest "$WORK/AndroidManifest.xml" \
  --java "$WORK/gen" \
  --min-sdk-version 24 \
  --target-sdk-version 35 \
  --auto-add-overlay \
  -o "$WORK/unsigned.apk" \
  "$WORK/compiled_res/res.zip"

# 2. Compile Java sources (excluding stale decompiled R.java)
find "$WORK/src" -name "*.java" ! -name "R.java" > "$WORK/sources.list"
find "$WORK/gen" -name "*.java" >> "$WORK/sources.list"

javac -source 11 -target 11 -encoding UTF-8 \
  -cp "$ANDROID_JAR" \
  -d "$WORK/classes" \
  @"$WORK/sources.list"

# 3. Dex with d8
find "$WORK/classes" -name "*.class" > "$WORK/classes.list"
d8 --min-api 24 --lib "$ANDROID_JAR" --output "$WORK/dex" @"$WORK/classes.list"

# 4. Add classes.dex into unsigned.apk with 4-byte alignment for stored entries (required for API 30+)
python3 - "$WORK/unsigned.apk" "$WORK/dex/classes.dex" "$WORK/aligned.apk" <<'PY'
import sys, zipfile

in_apk, dex_path, out_apk = sys.argv[1], sys.argv[2], sys.argv[3]

def write_aligned(zout, filename, data, compress_type):
    zi = zipfile.ZipInfo(filename)
    zi.compress_type = compress_type
    if compress_type == zipfile.ZIP_STORED:
        pos = zout.fp.tell()
        data_offset = pos + 30 + len(filename.encode('utf-8'))
        pad = (4 - (data_offset % 4)) % 4
        if pad:
            zi.extra = b'\x00' * pad
    zout.writestr(zi, data)

with zipfile.ZipFile(in_apk, 'r') as zin, zipfile.ZipFile(out_apk, 'w') as zout:
    for item in zin.infolist():
        data = zin.read(item.filename)
        ctype = zipfile.ZIP_STORED if item.filename == 'resources.arsc' else item.compress_type
        write_aligned(zout, item.filename, data, ctype)
    with open(dex_path, 'rb') as f:
        dex_bytes = f.read()
    write_aligned(zout, 'classes.dex', dex_bytes, zipfile.ZIP_DEFLATED)

with zipfile.ZipFile(out_apk, 'r') as zchk:
    info = zchk.getinfo('resources.arsc')
    with open(out_apk, 'rb') as f:
        f.seek(info.header_offset)
        hdr = f.read(30)
        fname_len = int.from_bytes(hdr[26:28], 'little')
        extra_len = int.from_bytes(hdr[28:30], 'little')
        off = info.header_offset + 30 + fname_len + extra_len
        assert info.compress_type == zipfile.ZIP_STORED, "resources.arsc not STORED"
        assert off % 4 == 0, f"resources.arsc not 4-byte aligned: offset={off}"
        print(f"Verified resources.arsc: STORED, 4-byte aligned (offset={off})")
PY

# 5. Sign APK (v1 + v2 + v3)
apksigner sign \
  --ks "$WORK/tzswitch-fix.jks" \
  --ks-pass pass:tzswitch \
  --key-pass pass:tzswitch \
  --ks-key-alias tzswitch \
  --out "$WORK/signed.apk" \
  "$WORK/aligned.apk"

apksigner verify --verbose --print-certs "$WORK/signed.apk"
rm -f "$PROJ/dist/tz-switch-1.4.1.apk"
cp "$WORK/signed.apk" "$OUT_APK"
cp "$WORK/signed.apk" "/storage/emulated/0/ken/项目包/APK/tz-switch-1.4.2.apk"
ls -lh "$OUT_APK"

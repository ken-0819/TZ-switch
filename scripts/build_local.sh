#!/bin/bash
# tz-switch 本地构建（Operit proot 环境，不依赖 Gradle / Antigravity 私有环境）
set -uo pipefail
PROJ='/sdcard/Ken/Ai/antigravity/时区快切'
BT=/root/Android/build-tools/35.0.0
AJ=/root/Android/platforms/android-35/android.jar
WORK=/root/tmp/tzbuild
KEYSTORE="$PROJ/scripts/tzswitch-fix.jks"
OUT="$PROJ/dist/tz-switch-1.4.1.apk"

echo "== 清理 =="
rm -rf "$WORK"
mkdir -p "$WORK/res_clean" "$WORK/compiled_res" "$WORK/gen" "$WORK/classes" "$WORK/dex" "$PROJ/dist"

echo "== 资源 =="
cp -r "$PROJ/res/"* "$WORK/res_clean/"
rm -f "$WORK/res_clean/values/public.xml"
"$BT/aapt2" compile --dir "$WORK/res_clean" -o "$WORK/compiled_res/res.zip" || { echo AAPT2_COMPILE_FAILED; exit 1; }
"$BT/aapt2" link -I "$AJ" \
  --manifest "$PROJ/AndroidManifest.xml" \
  --java "$WORK/gen" \
  --min-sdk-version 24 --target-sdk-version 35 \
  --auto-add-overlay -o "$WORK/unsigned.apk" \
  "$WORK/compiled_res/res.zip" || { echo AAPT2_LINK_FAILED; exit 1; }

echo "== 编译 Java =="
find "$PROJ/src" -name '*.java' ! -name 'R.java' > "$WORK/sources.list"
find "$WORK/gen" -name '*.java' >> "$WORK/sources.list"
javac -source 11 -target 11 -encoding UTF-8 -nowarn -cp "$AJ" -d "$WORK/classes" @"$WORK/sources.list" || { echo JAVAC_FAILED; exit 1; }

echo "== dex =="
find "$WORK/classes" -name '*.class' > "$WORK/classes.list"
"$BT/d8" --min-api 24 --lib "$AJ" --output "$WORK/dex" @"$WORK/classes.list" || { echo D8_FAILED; exit 1; }

echo "== 打包（resources.arsc 4 字节对齐）=="
python3 - "$WORK/unsigned.apk" "$WORK/dex/classes.dex" "$WORK/aligned.apk" <<'PY' || { echo ALIGN_FAILED; exit 1; }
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
        write_aligned(zout, 'classes.dex', f.read(), zipfile.ZIP_DEFLATED)
with zipfile.ZipFile(out_apk, 'r') as zchk:
    info = zchk.getinfo('resources.arsc')
    with open(out_apk, 'rb') as f:
        f.seek(info.header_offset)
        hdr = f.read(30)
        fname_len = int.from_bytes(hdr[26:28], 'little')
        extra_len = int.from_bytes(hdr[28:30], 'little')
        off = info.header_offset + 30 + fname_len + extra_len
        assert info.compress_type == zipfile.ZIP_STORED, "resources.arsc not STORED"
        assert off % 4 == 0, "resources.arsc not 4-byte aligned: %d" % off
        print("resources.arsc STORED & 4-byte aligned @%d" % off)
PY

echo "== 签名 =="
mkdir -p "$(dirname "$KEYSTORE")"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -storepass tzswitch -keypass tzswitch \
    -alias tzswitch -keyalg RSA -keysize 2048 -validity 10000 \
    -dname 'CN=TzSwitch, OU=Dev, O=TzSwitch, L=Local, ST=Local, C=CN' || { echo KEYTOOL_FAILED; exit 1; }
fi
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass pass:tzswitch --key-pass pass:tzswitch \
  --ks-key-alias tzswitch --out "$WORK/signed.apk" "$WORK/aligned.apk" || { echo SIGN_FAILED; exit 1; }
"$BT/apksigner" verify "$WORK/signed.apk" || { echo VERIFY_FAILED; exit 1; }
cp "$WORK/signed.apk" "$OUT"
echo "== 产物 =="
ls -l "$OUT"
md5sum "$OUT"

#!/bin/sh
# ينسخ ملفات الواجهة من الريبو جوه التطبيق (assets/www).
# التطبيق مالوش صلاحية إنترنت، فالنسخة اللي جواه هي اللي بتشتغل — لازم تتناسخ بعد أي تعديل للواجهة.
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/.." && pwd)
DEST="$HERE/app/src/main/assets/www"
rm -rf "$DEST"
mkdir -p "$DEST/js" "$DEST/icons" "$DEST/fonts"
cp "$ROOT/index.html" "$ROOT/app.css" "$ROOT/manifest.webmanifest" "$DEST/"
cp "$ROOT"/js/*.js "$DEST/js/"
cp "$ROOT"/icons/*.png "$DEST/icons/"
cp "$ROOT"/fonts/* "$DEST/fonts/"
echo "synced -> $DEST"

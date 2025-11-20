#!/bin/sh

TARGET_DIR=tools
FILE_URL=https://github.com/rstudio/tinytex-releases/releases/download/daily/TinyTeX-2.tgz
FILE_PATH=$TARGET_DIR/TinyTeX-2.tgz
CHECK_FILE=$TARGET_DIR/TinyTeX/bin/universal-darwin/pdflatex

if [ -f "$CHECK_FILE" ]; then
  echo "TinyTeX already installed."
  exit 0
fi

mkdir -p "$TARGET_DIR"

echo "Downloading..."
curl -L "$FILE_URL" -o "$FILE_PATH"

echo "Extracting..."
tar -xf "$FILE_PATH" -C "$TARGET_DIR"

rm "$FILE_PATH"

echo "Done."

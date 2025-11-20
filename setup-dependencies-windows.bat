@echo off
setlocal

set TARGET_DIR=tools
set FILE_URL=https://github.com/rstudio/tinytex-releases/releases/download/daily/TinyTeX-2.exe
set FILE_PATH=%TARGET_DIR%\TinyTeX.exe
set CHECK_FILE=%TARGET_DIR%\TinyTeX\bin\windows\pdflatex.exe

if exist "%CHECK_FILE%" (
  echo TinyTeX already installed.
  exit /b 0
)

if not exist "%TARGET_DIR%" mkdir "%TARGET_DIR%"

echo Downloading...
curl -L -o "%FILE_PATH%" "%FILE_URL%"

echo Extracting...
start /w "%cd%\%TARGET_DIR%" "%FILE_PATH%"

move "TinyTeX" "%TARGET_DIR%\TinyTeX"

del "%FILE_PATH%"

echo Done.
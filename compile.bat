@echo off
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib\*" -sourcepath src -d out src\studiofoto\Main.java src\studiofoto\UjiKoneksi.java
if %errorlevel%==0 (echo Kompilasi BERHASIL) else (echo Kompilasi GAGAL)

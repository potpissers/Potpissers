@echo off
rem Starts the database and the website for local use: start.cmd [path\to\backup.sql]
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start.ps1" %*

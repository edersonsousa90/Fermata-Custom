# Read-only diagnostics for the installed Custom media service.
$ErrorActionPreference = 'Stop'
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
if (!(Test-Path $adb)) { throw 'Android SDK Platform-Tools nao encontrado.' }
$pkg = 'me.aap.fermata.auto.edersonsousa90'
Write-Host '=== Pacotes Fermata ==='
& $adb shell pm list packages me.aap.fermata
Write-Host '=== Versao instalada do Custom ==='
& $adb shell dumpsys package $pkg | Select-String 'versionName=|versionCode=|FermataMediaService'
Write-Host '=== Servico de midia registrado ==='
& $adb shell cmd package query-services --brief -a android.media.browse.MediaBrowserService -p $pkg
Write-Host '=== Android Auto ==='
& $adb shell dumpsys package com.google.android.projection.gearhead | Select-String 'versionName='

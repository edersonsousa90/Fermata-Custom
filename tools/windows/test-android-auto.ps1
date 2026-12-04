# Starts the official Desktop Head Unit over ADB. No changes to the car or app.
$ErrorActionPreference = 'Stop'
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$adb = Join-Path $sdk 'platform-tools\adb.exe'
$dhu = Join-Path $sdk 'extras\google\auto\desktop-head-unit.exe'
if (!(Test-Path $adb)) { throw 'Instale Android SDK Platform-Tools pelo SDK Manager.' }
if (!(Test-Path $dhu)) { throw 'Instale Android Auto Desktop Head Unit Emulator pelo SDK Manager.' }
& $adb start-server
$devices = @(& $adb devices | Select-String '^\S+\s+device$')
if ($devices.Count -ne 1) {
    & $adb devices
    throw 'Conecte apenas um celular via USB, desbloqueie e autorize a depuracao USB.'
}
$serial = ($devices[0].Line -split '\s+')[0]
& $adb -s $serial shell pm list packages me.aap.fermata
Write-Host 'No Android Auto do celular, inicie o servidor da unidade principal pelo menu de desenvolvedor.'
Read-Host 'Pressione Enter quando o servidor estiver iniciado' | Out-Null
& $adb -s $serial forward tcp:5277 tcp:5277
if ($LASTEXITCODE -ne 0) { throw 'Falha no encaminhamento ADB.' }
Push-Location (Split-Path $dhu)
try { & $dhu } finally {
    Pop-Location
    & $adb -s $serial forward --remove tcp:5277
}

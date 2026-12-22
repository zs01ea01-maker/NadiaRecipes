# Upload APK to Catbox and optionally Telegram
# Uses Invoke-WebRequest for multipart/form-data POST

$apkPath = "app\build\outputs\apk\debug\app-debug.apk"
$catboxApi = "https://catbox.moe/resources/internals/api.php"

if (-Not (Test-Path $apkPath)) {
    Write-Error "APK not found at $apkPath"
    exit 1
}

# --- Catbox upload ---
try {
    $params = @{
        "Action" = "fileupload"
        "fileupload" = (Get-Content $apkPath -Encoding Byte)
        "maxFilesize" = "104857600"
        "maxMemSize" = "52428800"
    }
    $catboxResult = Invoke-WebRequest -Method Post -Uri $catboxApi -Body $params -UseBasicParsing
    if ($catboxResult.Content -match '([a-zA-Z0-9+/]+=?)') {
        $catboxUrl = $matches[0]
        Write-Host "Catbox upload successful: $catboxUrl"
    } else {
        Write-Warning "Catbox returned unexpected response: $($catboxResult.Content.Substring(0, 200))"
        $catboxUrl = $null
    }
}
catch {
    Write-Error "Catbox upload failed: $_"
    $catboxUrl = $null
}

# --- Telegram optional send ---
if ($env:TELEGRAM_BOT_TOKEN -and $env:TELEGRAM_CHAT_ID) {
    if ($catboxUrl) {
        $telegramMsg = "$catboxUrl"
        try {
            $telegramResult = Invoke-WebRequest -Method Post -Uri "https://api.telegram.org/$env:TELEGRAM_BOT_TOKEN/sendMessage" -Body @{ chat_id = $env:TELEGRAM_CHAT_ID; text = $telegramMsg } -UseBasicParsing
            Write-Host "Telegram sent successfully"
        }
        catch {
            Write-Error "Telegram send failed: $_"
        }
    }
}
else {
    Write-Host "Telegram not configured (set TELEGRAM_BOT_TOKEN and TELEGRAM_CHAT_ID env vars)"
}

# Return the Catbox URL
if ($catboxUrl) {
    Write-Host "APK available at: $catboxUrl"
    exit 0
}
else {
    Write-Error "No upload URL obtained"
    exit 1
}
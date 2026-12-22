$ErrorActionPreference = "Stop"
$base = "C:\Users\zs01e\AndroidStudioProjects\NadiaRecipes\app\src\main"
$ktFiles = Get-ChildItem -Path $base -Filter "*.kt" -Recurse
$xmlFiles = Get-ChildItem -Path $base -Filter "*.xml" -Recurse
$files = @($ktFiles + $xmlFiles)

$results = @()
foreach ($file in $files) {
    $raw = [System.IO.File]::ReadAllBytes($file.FullName)
    $utf8 = [System.Text.Encoding]::UTF8
    try {
        $text = $utf8.GetString($raw)
    } catch {
        try {
            $text = [System.IO.File]::ReadAllText($file.FullName, [System.Text.Encoding]::GetEncoding("windows-1252"))
        } catch {
            $results += "$($file.FullName)|ENCODE_ERROR|0|0|False"
            continue
        }
    }
    
    # Count Arabic chars (U+0600-U+06FF)
    $arabicRegex = [regex]::new('[\u0600-\u06FF]')
    $arabicMatches = $arabicRegex.Matches($text)
    $realArabic = $arabicMatches.Count
    
    # Count mojibake chars: specific suspicious codepoints
    $mojibakeChars = @()
    foreach ($c in [char[]]$text) {
        $code = [int]$c
        if ($code -eq 0x00F8 -or $code -eq 0x00D8 -or $code -eq 0x00F9) {
            $mojibakeChars += $c
        }
    }
    $mojibakeCount = $mojibakeChars.Count
    
    # Check for suspicious pattern: ø (U+00F8) present
    $hasSuspicious = $text -match '[\u00F8]'
    
    $status = "CLEAN"
    if ($realArabic -gt 0 -and $mojibakeCount -gt 0) {
        $status = "MOJIKAKE"
    } elseif ($mojibakeCount -gt 0) {
        $status = "MOJIKAKE_NO_ARABIC"
    } elseif ($realArabic -gt 0) {
        $status = "ARABIC_CLEAN"
    }
    
    $results += "$($file.FullName)|$status|Arabic=$realArabic|Mojibake=$mojibakeCount|Suspicious=$hasSuspicious"
    
    if ($status -ne "CLEAN" -and $status -ne "ARABIC_CLEAN") {
        Write-Host "  $status: $($file.FullName) arabic=$realArabic mojibake=$mojibakeCount"
    }
}
Write-Host "=== SUMMARY ==="
$mojibakeCount = ($results | Where-Object { $_ -split '\|'[1] -eq "MOJIKAKE" }).Count
$cleanCount = ($results | Where-Object { $_ -split '\|'[1] -eq "CLEAN" -or $_ -split '\|'[1] -eq "ARABIC_CLEAN" }).Count
Write-Host "Files with mojibake: $mojibakeCount"
Write-Host "Clean files: $cleanCount"
Write-Host "Total files: $($files.Count)"
# Write to file
$results | Out-File -Encoding UTF8 "mojibake_results_ps.txt"
Write-Host "Results written to mojibake_results_ps.txt"
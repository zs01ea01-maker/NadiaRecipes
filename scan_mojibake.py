#!/usr/bin/env python3
import os
import glob

base = r"C:\Users\zs01e\AndroidStudioProjects\NadiaRecipes\app\src\main"
kt_files = glob.glob(os.path.join(base, "**", "*.kt"), recursive=True)
xml_files = glob.glob(os.path.join(base, "**", "*.xml"), recursive=True)
all_files = kt_files + xml_files

print(f"Found {len(kt_files)} .kt files and {len(xml_files)} .xml files")

arabic_range = set(range(0x0600, 0x0700))

results = []

for f in all_files:
    try:
        with open(f, "rb") as fh:
            raw = fh.read()
        # Try UTF-8 decode
        try:
            text = raw.decode("utf-8")
        except:
            try:
                text = raw.decode("windows-1252")
            except:
                results.append((f, "ENCODE_ERROR", 0, 0))
                continue
        
        # Count Arabic chars (U+0600-U+06FF)
        arabic_chars = [c for c in text if ord(c) in arabic_range]
        real_arabic = len(arabic_chars)
        
        # Count mojibake chars - specific suspicious characters
        # U+00F8 = ø, U+00D8 = Ø, U+00F9 = ù
        mojibake_chars = [c for c in text if ord(c) in (0x00F8, 0x00D8, 0x00F9)]
        mojibake_count = len(mojibake_chars)
        
        # Check for suspicious pattern: ø followed by Arabic-looking text
        has_suspicious_pattern = False
        if '\u00F8' in text:
            idx = text.index('\u00F8')
            if idx + 2 < len(text):
                has_suspicious_pattern = True
        
        status = "CLEAN"
        if real_arabic > 0 and mojibake_count > 0:
            status = "MOJIKAKE"
        elif mojibake_count > 0:
            status = "MOJIKAKE_NO_ARABIC"
        elif real_arabic > 0:
            status = "ARABIC_CLEAN"
        
        results.append((f, status, real_arabic, mojibake_count, has_suspicious_pattern))
        
        if status in ("MOJIKAKE", "MOJIKAKE_NO_ARABIC"):
            print(f"  PROBLEM: {f}: arabic={real_arabic}, mojibake={mojibake_count}, status={status}")
            if has_suspicious_pattern:
                print(f"    SUSPICIOUS PATTERN: ø followed by text after it")
                
    except Exception as e:
        results.append((f, "ERROR", 0, 0, False))
        print(f"  ERROR: {f}: {e}")

# Summary
print("\n=== SUMMARY ===")
mojikake_files = [r for r in results if r[1] in ("MOJIKAKE", "MOJIKAKE_NO_ARABIC")]
clean_files = [r for r in results if r[1] in ("ARABIC_CLEAN", "CLEAN")]
print(f"Files with mojibake issues: {len(mojikake_files)}")
print(f"Clean files: {len(clean_files)}")
print(f"Total files: {len(results)}")

# Write results
with open("mojibake_scan_results.txt", "w", encoding="utf-8") as f:
    for r in results:
        fname, status, arabic, mojibake, pattern = r
        f.write(f"{fname}|{status}|arabic={arabic}|mojibake={mojibake}|pattern={pattern}\n")

print("\nResults written to mojibake_scan_results.txt")
#!/usr/bin/env bash
# Smoke test: install, walk through onboarding and every main tab, then random UI events. Records screenshots and crashes.
set -u
PKG=com.bernportal.dimension
OUT=qa-out
mkdir -p $OUT
adb logcat -c
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS || true
adb shell am start -n $PKG/.MainActivity
sleep 12

shot() { adb exec-out screencap -p > "$OUT/$1.png"; }

# tap the centre of the first UI node whose text or content-desc matches $1
tap() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
  b=$(python3 - "$1" <<'EOF'
import re,sys
t=sys.argv[1]; x=open('/tmp/ui.xml',encoding='utf-8').read()
for m in re.finditer(r'<node [^>]*>', x):
    n=m.group(0)
    tx=re.search(r' text="([^"]*)"',n).group(1); cd=re.search(r'content-desc="([^"]*)"',n).group(1)
    if tx==t or cd==t:
        a=list(map(int,re.findall(r'\d+',re.search(r'bounds="([^"]*)"',n).group(1))))
        print((a[0]+a[2])//2,(a[1]+a[3])//2); break
EOF
)
  if [ -n "$b" ]; then adb shell input tap $b; sleep 2; echo "tapped $1"; else echo "NOT FOUND: $1" | tee -a $OUT/missing.txt; fi
}

shot 00-launch
tap "Continue"; tap "I understand"; tap "Begin my journey"
sleep 3; shot 01-home
for t in Fasting Prayer Nutrition Fitness Meditate Sounds; do tap "$t"; sleep 2; shot "02-$t"; done
tap "Fasting"; tap "Normal fast (water only)"; shot 03-fast-detail; adb shell input keyevent 4; sleep 1
tap "Prayer"; tap "Opening of the spiritual eyes"; sleep 2; shot 04-prayer-detail; adb shell input keyevent 4; sleep 1
tap "Sounds"; tap "Library"; tap "Gentle rain"; sleep 3; shot 05-sound-playing; tap "Gentle rain"; sleep 1
tap "Menu"; sleep 1; shot 06-drawer; tap "Bible (KJV)"; sleep 4; shot 07-bible
tap "Menu"; tap "Dimension Companion"; sleep 2; shot 08-companion
tap "Plan my week"; sleep 2; shot 09-companion-reply
tap "Menu"; tap "Reminders & Watches"; sleep 2; shot 10-reminders
tap "Menu"; tap "Settings"; sleep 2; shot 11-settings
tap "Menu"; tap "365-Day Journey"; sleep 2; shot 12-journey

# random exploration restricted to the app
adb shell monkey -p $PKG --throttle 120 --pct-syskeys 0 --pct-appswitch 0 -s 4242 -v 1500 > $OUT/monkey.txt 2>&1 || true
sleep 3; shot 99-after-monkey

adb logcat -d > $OUT/logcat-full.txt
grep -A 40 "FATAL EXCEPTION" $OUT/logcat-full.txt > $OUT/crashes.txt || true
grep -E "AndroidRuntime|$PKG" $OUT/logcat-full.txt | tail -400 > $OUT/logcat-app.txt || true
tail -5 $OUT/monkey.txt
if [ -s $OUT/crashes.txt ]; then echo "CRASHES FOUND"; head -60 $OUT/crashes.txt; else echo "No crashes" > $OUT/result.txt; fi
exit 0

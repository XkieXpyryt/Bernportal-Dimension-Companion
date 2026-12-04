# Bernportal Dimension Companion

**Bernportal Faith & Wellness 360** · Bernportal System Innovation
*Strengthen Your Spirit. Renew Your Mind. Transform Your Body.*

A Christian fasting, prayer, Bible meditation, nutrition, fitness and sound companion for Android. Built with Kotlin, Jetpack Compose and Material 3. Works fully offline; all data stays on the phone.

## Download the APK
Every push to `main` builds the app with GitHub Actions:
- **Releases** page → `BernportalDimensionCompanion-release.apk` (install on your phone; allow "Install unknown apps").
- The `.aab` file is the Google Play bundle.

## What's inside (v1.0)
| Area | Highlights |
|---|---|
| Fasting | 24 programmes (biblical, intermittent, lifestyle/non-food, Angel Mode), each with all 14 sections; suitability check; live timer with pause/stop-when-unwell; history; week/month/year calendar; breaking-fast guidance |
| Prayer | 63 original Scripture-based prayers in 10 categories (incl. spiritual sight, favour, finances, warfare, binding & loosing, 8 prayer watches); 1–60 min timer with bells & Scripture prompts; personal/family/group/church modes; narration; requests & testimonies |
| Meditation | 21 meditations: daily rhythm, heart & mind, 5 levels of contemplation, dreams/visions/heavenly places, prayer walk; guided player with narration, ambience and bells; weekly & monthly themes; 365-day journey; whole-Bible reading plan |
| Sounds | 30 sounds generated live on the device (rain, ocean, noise colours, worship pads, solfeggio tones, binaural & isochronic beats, heartbeat); 3-layer mixing; sleep timer with fade; 9 guided sessions; background playback |
| Nutrition | 53 foods incl. Ghanaian/West African, British, European, raw (no fire), fruit-only; 11 dietary preferences; weekly meal planner; shopping list; Daniel Fast Academy; hydration tracker |
| Fitness | 41 exercises with steps, muscles, safety and modifications; 11 home/gym/chair workouts; 7–90 day programmes; workout player; walk/weight tracking; fasting-aware guidance |
| Bible | Full KJV (31,102 verses) offline; search; bookmarks, 6 highlight colours, notes; narration; memorisation; study topics; reading progress |
| Other | Home dashboard (customisable), Dimension Companion (offline guide), My Journey, Journal, Church groups (share by code), Achievements, Learning & Workflow Centres, Reminders (incl. 3-hourly watches 00–21h, sound/vibrate/silent, quiet hours), app lock, backup to Google Drive/phone, delete-all |

All 1,039 Scripture references in the content were checked against the bundled KJV text.

## Safety
Absolute (no-water) fasting is education-only. Angel Mode is opt-in and keeps water, the safety check and the stop button; water fasts are capped at 72 hours. No badges for fasting length. Nutrition values are approximate and await registered-dietitian review.

## Signing for Google Play
Add these repository secrets and the workflow will sign with your own key:
`BDC_KEYSTORE_BASE64`, `BDC_KEYSTORE_PASSWORD`, `BDC_KEY_ALIAS`, `BDC_KEY_PASSWORD`.
Without them the release APK is signed with a debug key (installs fine, but not accepted by Play).

## Not yet included (planned)
Cloud backend/admin portal, server-based community sync, LLM-powered assistant, licensed audio/video demonstrations, Health Connect integration, iOS.

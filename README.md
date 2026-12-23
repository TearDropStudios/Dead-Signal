# 📻 DEAD SIGNAL

> *Somewhere between the frequencies, something is listening.*

An offline, radio-based atmospheric horror and survival thriller set inside **Station 04: Meridian Central**.

**Developed by Teardrop Studios**

![Platform](https://img.shields.io/badge/Platform-Android-2ED19A?style=flat-square&logo=android&logoColor=0B0E0F)
![Mode](https://img.shields.io/badge/Play-100%25%20Offline-F5A623?style=flat-square)
![Endings](https://img.shields.io/badge/Endings-12%20to%20Discover-E53935?style=flat-square)
![UI](https://img.shields.io/badge/Built%20With-Kotlin%20%26%20Jetpack%20Compose-171E22?style=flat-square)

---

## About

You wake up alone in an abandoned underground metro station. The power is out, there is no cellular service, your phone is down to **3.00% battery**, and your only link to the outside world is an old **MK-IV hand-crank emergency radio**.

There are no weapons. No internet. Just a flickering phosphor oscilloscope, dying hardware, and whatever is moving through the dark above the tracks.

Every decision—when to speak, when to crank the dynamo, when to flash your torch, and when to cut the speaker completely—carries a cost.

---

## Features

| System | Description |
| :--- | :--- |
| **Analog FM & SW Tuning** | Drag a knurled rotary tuning dial with fine step controls and haptic detents across FM and Shortwave bands. |
| **Live Phosphor Oscilloscope** | Track signal strength, carrier lock harmonics, and discovered station ticks on an animated CRT waveform display. |
| **Procedural Radio Audio** | Real-time synthesized static hiss, heterodyne carrier whistles, Morse beacon pulses, crank hum, relay clicks, and tension beats—no internet or external audio files needed. |
| **Dying 3.00% Phone Battery** | Real-time battery drain down to `0.00%`. Use your **Torch** to reveal hidden details at a steep power cost, or engage **Ultra Save** to stretch every last fraction of a percent. |
| **Hand-Crank Capacitor** | Recharge your radio's separate dynamo capacitor by cranking—but beware the noise echoing down the concrete tunnels. |
| **Acoustic Stealth Sweeps** | Monitor your live noise level. When an acoustic sweep crosses overhead, cut the **Mute** switch and stay quiet until it passes. |
| **Hunger & Survival Pack** | Manage a real-time hunger meter and scavenge the station for food supplies, silent capacitor cells, and **Backup Batteries** (`+0.50%` phone battery). |
| **Interactive Station Map** | Navigate five connected sectors on a schematic blueprint, inspect dark props, operate physical electrical breakers, and unlock sealed doors. |
| **Randomized Floodgate Code** | Floodgate 07 generates a fresh 4-digit access code on every new playthrough—always discoverable through in-game clues. |
| **12 Distinct Endings** | Branching transmissions, stealth failures, resource depletion, and hidden discoveries lead to 12 separate endings tracked offline in your Endings Archive. |
| **Unlockable Free Roam** | Complete all 12 endings to unlock **Free Roam** from the main menu—featuring custom artwork and peaceful exploration across the entire station with no drain or threats. |
| **Offline Emergency Log** | Store collected field notes and codes, jump back to discovered frequencies, consult the built-in Morse digit decoder, and customize audio/haptic settings. |
| **Responsive Display Support** | Adapts automatically across compact phones, tall/short screens, foldables, and tablets with two-pane layouts on larger displays. |

---

## How to Play

1. **Tune the dial** across FM and SW bands until the waveform sharpens and signal strength climbs.
2. **Lock onto a transmission** to read live transcripts and make branching decisions.
3. **Crank the dynamo** when radio charge runs low—and **Mute** quickly if something hears you.
4. **Explore Station 04** to gather supplies, clues, and power.
5. **Conserve battery and hunger** long enough to reach an outcome—there are **12 endings** waiting in the dark.

> *Not every signal is meant to be found.*

---

## Download & Install (Android)

1. Open the **[Releases](../../releases)** page of this repository.
2. Download **`DeadSignal.apk`** directly to your Android device.
3. Open the file to install *(enable "Install unknown apps" for your browser or file manager if prompted)*.
4. Put on headphones, turn up haptics, and dim the lights.

### Building from Source

```bash
git clone https://github.com/TearDropStudios/Dead-Signal
cd <put your destination folder here big dawg>
./gradlew assembleDebug
```

The project also includes a GitHub Actions workflow (`.github/workflows/build-apk.yml`) that builds `DeadSignal.apk` automatically and publishes it to **Releases** on every push to `main` or `master`.

---

## Privacy & Offline Play

- **100% Offline** — No internet connection, account, login, or backend required.
- **Local Progress** — Unlocked endings, best remaining battery record, and audio/haptic settings are saved privately on your device using DataStore.

---

## Studio

**Teardrop Studios**  
An independent game development studio focused on creative, atmospheric gameplay experiences.

---

*Somewhere between the frequencies, something is listening.*

© 2026 Teardrop Studios. All rights reserved.

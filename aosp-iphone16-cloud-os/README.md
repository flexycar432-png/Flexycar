# iPhone 16 Cloud OS — AOSP Custom ROM & Free Open-Source Cloud Architecture

This directory contains the **AOSP Custom ROM build configuration**, **SystemUI overlays**, **host compatibility checker**, and **cloud container deployment architecture** for **iPhone 16 Cloud OS** — an independent, Android-based Cloud Phone OS inspired by the iPhone 16 / iOS 18–19 experience.

> **Important Distinction:** This system runs **Android Open Source Project (AOSP)** with custom SystemUI/Launcher overlays and Android companion applications. It does **not** run or claim to run proprietary Apple iOS binaries or `.ipa` packages.

---

## 1. Architecture Overview (100% Free & Open-Source Stack)

| Layer | Open-Source Component | Role |
|---|---|---|
| **Client & Launcher UI** | Jetpack Compose Android App (`com.example.ui.cloudos`) | Lock screen, Dynamic Island, Control Center, Notification Center, App Folders, Settings, CameraX, Photo Editor, System Apps |
| **Cloud Android OS Runtime** | **Redroid** (`redroid/redroid:15.0.0-latest`) or **AOSP Cuttlefish** | Hardware-accelerated multi-tenant Android OS containers with isolated `/data` volumes |
| **Display & Audio Streaming** | **ws-scrcpy** / **scrcpy + WebRTC** | Low-latency H.264 video, AAC/Opus audio, multi-touch, keyboard & mouse forwarding |
| **Control Plane** | Node.js + Express (`/backend/iphone16-cloud-os/server.js`) | User session isolation, Start / Stop / Restart, CPU/RAM quotas, persistent user storage |

---

## 2. AOSP Custom ROM Build Instructions

1. **Prerequisites (Ubuntu 22.04/24.04 x86_64, 16+ GB RAM, 250+ GB SSD):**
   ```bash
   sudo apt update && sudo apt install -y git-core gnupg flex bison build-essential \
     zip curl zlib1g-dev libc6-dev-i386 x11proto-core-dev libx11-dev lib32z1-dev \
     libgl1-mesa-dev libxml2-utils xsltproc unzip fontconfig python3 repo
   ```
2. **Initialize AOSP Source Tree:**
   ```bash
   mkdir -p ~/aosp-cloudos && cd ~/aosp-cloudos
   repo init -u https://android.googlesource.com/platform/manifest -b android-15.0.0_r1
   repo sync -c -j$(nproc)
   ```
3. **Overlay This Product Configuration:**
   Copy `device/playverse/iphone16_cloud_os` and `overlay/` into your AOSP tree:
   ```bash
   cp -r device/playverse ~/aosp-cloudos/device/
   cp -r overlay ~/aosp-cloudos/device/playverse/iphone16_cloud_os/
   ```
4. **Build the System Image:**
   ```bash
   cd ~/aosp-cloudos
   source build/envsetup.sh
   lunch iphone16_cloud_os_x86_64-trunk_staging-userdebug
   m -j$(nproc)
   ```

---

## 3. Cloud Deployment (Free Software + Hosting Cost Notes)

### Software Cost: **$0 (Free & Open Source)**
- AOSP, Redroid, `scrcpy`, `ws-scrcpy`, Docker Engine, Node.js, Express, CameraX, and Open-Meteo weather API are all free and open-source with **zero mandatory paid APIs or license fees**.

### Infrastructure Cost (Cannot Be Eliminated for 24/7 Public Cloud Hosting):
- **Self-Hosted (Free if you own a Linux PC/VPS):** Any Ubuntu 22.04/24.04 x86_64 or ARM64 machine with `binder_linux` & `ashmem_linux` (or KVM for Cuttlefish).
- **Cloud VPS (If renting from a provider):**
  - Minimum 4 vCPU / 8 GB RAM / 80 GB NVMe VPS for 2–4 concurrent cloud phone sessions (~$12–$24/month on Hetzner/Contabo/Oracle/AWS).
  - Optional TURN relay for strict symmetric NAT networks.

---

## 4. Compatibility Verification

Run before deploying containers:
```bash
bash scripts/check_host_compatibility.sh
```

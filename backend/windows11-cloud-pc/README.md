# Windows 11 Cloud PC — Workflow Review & Secure Setup Guide

## Important Review of GitHub Actions + Windows Runner + Tailscale + RDP

Many online scripts try to launch an interactive Remote Desktop session on a **GitHub-hosted `windows-latest` runner** using downloaded batch files and hardcoded passwords. **Do not do that:**

1. **Not Persistent:** GitHub-hosted runners are ephemeral virtual machines wiped after every job ends (and capped at a maximum runtime). Your VS Code projects, Python environments, and files are permanently deleted when the job stops.
2. **Terms & Abuse Risk:** Using free CI runners as general-purpose interactive Cloud PCs or remote gaming machines violates GitHub Actions Acceptable Use policies and risks account suspension.
3. **Security Risk:** Hardcoded passwords, unverified downloaded `.bat` scripts, disabling Network Level Authentication (NLA), or exposing TCP `3389` publicly expose the machine to immediate takeover.

## Recommended Architecture (Authorized & Persistent)

Use a real, licensed, persistent **Windows 10/11 VM** (your own Windows PC, Azure/AWS/GCP Windows VM, or Windows 365 Cloud PC) connected privately over **Tailscale**:

1. **Persistent Windows VM**
   - Install official **Tailscale for Windows** from `https://tailscale.com/download/windows`.
   - Run `scripts/tailscale-win11-setup.ps1` as Administrator to:
     - Keep **NLA enabled** (`UserAuthentication=1`, `SecurityLayer=2`).
     - Disable public Remote Desktop firewall rules.
     - Allow TCP `3389` **strictly** from Tailscale subnet `100.64.0.0/10`.
2. **Tailscale ACLs (Device Restriction)**
   - In your Tailscale Admin Console, tag the VM `tag:win11-cloudpc` and allow TCP `3389` only from your personal Android phone / admin devices.
3. **GitHub Actions (Self-Hosted Runner Only)**
   - See `.github/workflows/windows11-tailscale-rdp.yml`.
   - Register your **persistent Windows VM** as a **self-hosted runner** (`[self-hosted, windows, x64]`).
   - Store `TAILSCALE_AUTHKEY` (ephemeral/tagged, reusable=false when rotating) strictly in **GitHub Secrets**.
4. **In-App Remote Desktop Streaming (Optional HTML5 Gateway)**
   - Deploy **Apache Guacamole** (or noVNC / RustDesk Web) behind HTTPS on your private Tailscale host pointing to `WIN11_TAILSCALE_HOST:3389` with NLA.
   - Set `WIN11_STREAM_URL` in `.env` so the Play Verse Android app renders the live desktop right inside the **Windows 11 Cloud PC** screen.
   - Or leave `WIN11_STREAM_URL` blank and connect directly using the official **Microsoft Windows App** (`com.microsoft.rdc.androidx`) over Tailscale.
5. **Run the Gateway Backend**
   ```bash
   cd backend/windows11-cloud-pc
   cp .env.example .env
   # Fill WIN11_API_TOKEN, WIN11_AGENT_TOKEN, WIN11_TAILSCALE_HOST
   npm install
   npm start
   ```
   Never commit `.env` or any real tokens/passwords to Git.

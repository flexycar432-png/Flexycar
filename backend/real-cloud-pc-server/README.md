# Play Verse — REAL CLOUD PC Backend Setup

This Node.js/Express service connects the **REAL CLOUD PC** tab in Play Verse to **genuine Windows 10/11 computers**. It lives outside the Android `app/` module so it never bloats the APK.

No fake Windows desktops or fabricated hardware telemetry are ever returned. If credentials, licensed Windows AMIs, or registered hosts are missing, endpoints return an honest `HTTP 503` explaining what is required.

## What You Need Before Going Live
1. **A Linux control server** (Ubuntu 22.04/24.04 VPS — e.g. Oracle Cloud Always Free, AWS EC2, Google Cloud, or Azure) with a domain name + HTTPS (Nginx + Certbot).
2. **Licensed Windows 10/11 hosts**:
   - **Option A (`registered_hosts`)**: Your own licensed Windows 10/11 gaming PC or dedicated server reachable via **Tailscale**, WireGuard, or static IP, running **Microsoft RDP**, **Sunshine** (for Moonlight), **Parsec**, or **NICE DCV**, with **Steam** installed.
   - **Option B (`aws`)**: An AWS account with GPU EC2 quota (e.g. `g4dn.xlarge`), properly licensed Windows 10/11 AMI IDs (AWS Marketplace / License-Included Windows Server or your own BYOL Windows client AMI via VM Import/Export), VPC Subnet, Security Group, Key Pair, and IAM role permissions for `ec2:DescribeInstances`, `ec2:RunInstances`, `ec2:StartInstances`, `ec2:StopInstances`, `ec2:RebootInstances`.

## 1. Install & Configure on Ubuntu
```bash
sudo apt update && sudo apt install -y nodejs npm nginx certbot python3-certbot-nginx
cd real-cloud-pc-server
cp .env.example .env
npm install
# Only if using CLOUD_PROVIDER=aws:
# npm install @aws-sdk/client-ec2
```

Generate a strong API token and edit `.env`:
```bash
openssl rand -hex 32
nano .env
```

Set at least:
- `BACKEND_API_TOKEN=<your-generated-token>`
- `CLOUD_PROVIDER=registered_hosts` or `aws`

### Option A: Register Your Real Windows PC (`hosts.json`)
Create `hosts.json` in this directory (replace with your real Tailscale/VPS host details):
```json
[
  {
    "id": "home-win11-rtx",
    "name": "My Windows 11 Gaming PC",
    "windowsVersion": "windows_11",
    "region": "Tailscale",
    "hostAddress": "100.x.y.z",
    "rdpPort": 3389,
    "sunshinePort": 47989,
    "username": "YourWindowsUser",
    "protocol": "moonlight",
    "moonlightUuid": "",
    "steamInstalled": true,
    "hardware": {
      "cpuCores": 8,
      "ramTotalGb": 32,
      "gpuModel": "NVIDIA GeForce RTX",
      "gpuVramGb": 12,
      "storageTotalGb": 1000,
      "persistentStorage": true,
      "bandwidthMbps": 100
    }
  }
]
```
`server.js` actively TCP-probes the host's port (`47989` for Moonlight/Sunshine, `3389` for RDP, `8443` for NICE DCV) to report real `running` / `stopped` status. Live CPU/RAM/storage utilization and streaming telemetry (`internetSpeedMbps`, `streamFps`, `streamResolution`, `latencyMs`) stay `null` unless your host reports real readings.

For gaming, coding, and media software on your licensed Windows 10/11 PC, install Steam, Chrome, VS Code, Visual Studio, Office, DaVinci Resolve, VLC, or FFmpeg directly on the Windows machine (e.g., via `winget`). Play Verse's **CLOUD PC** workspace launches your real remote session and copies commands cleanly.

## 2. Run as a Service & Enable HTTPS
Create `/etc/systemd/system/playverse-cloudpc.service`:
```ini
[Unit]
Description=Play Verse Real Cloud PC Backend
After=network.target

[Service]
WorkingDirectory=/opt/real-cloud-pc-server
ExecStart=/usr/bin/node server.js
Restart=always
User=www-data
Environment=NODE_ENV=production

[Install]
WantedBy=multi-user.target
```
Start it:
```bash
sudo systemctl daemon-reload
sudo systemctl enable --now playverse-cloudpc
curl http://127.0.0.1:8443/health
```

Put Nginx in front with TLS (recommended — never expose Bearer tokens over plain HTTP):
```nginx
server {
    server_name cloudpc.yourdomain.com;
    location / {
        proxy_pass http://127.0.0.1:8443;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```
```bash
sudo certbot --nginx -d cloudpc.yourdomain.com
```

## 3. Security Checklist
- Keep `server.js` bound to `127.0.0.1` behind HTTPS Nginx.
- Never open TCP `3389` (RDP) directly to the entire internet (`0.0.0.0/0`); use **Tailscale** or a VPN, and enable Windows NLA + strong password.
- Keep `BACKEND_API_TOKEN` private; rotate it if compromised.
- For multi-user cloud hosting, add per-user JWT/OAuth identity checks and AWS security-group isolation per session.

## 4. Real Windows Telemetry & Safe Installer Agent
On your licensed Windows 10/11 PC (or AWS GPU Windows VM), run `windows-host-agent.ps1` to push **real** CPU, RAM, GPU/VRAM (`nvidia-smi`), SSD usage, and installed app detection every 20s, and to process allow-listed `winget` install requests:
```powershell
$env:CLOUDPC_BACKEND_URL = "https://cloudpc.yourdomain.com"
$env:CLOUDPC_INSTANCE_ID = "home-win11-rtx"
$env:AGENT_API_TOKEN     = "<same AGENT_API_TOKEN from backend .env>"
.\windows-host-agent.ps1
```

## 5. Docker Compose & Hardened Nginx TLS
```bash
docker compose -f deploy/docker-compose.yml up -d --build
sudo cp deploy/nginx-cloudpc.conf /etc/nginx/sites-available/cloudpc.yourdomain.com
sudo ln -s /etc/nginx/sites-available/cloudpc.yourdomain.com /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl reload nginx
sudo certbot --nginx -d cloudpc.yourdomain.com
```

## 6. Terraform AWS GPU Windows Infrastructure (Optional)
Edit `infra/terraform-aws/` variables (never set `allowed_client_cidr` to `0.0.0.0/0`), supply your licensed Windows AMI ID (`windows_ami_id`), then run:
```bash
cd infra/terraform-aws
terraform init
terraform plan -var="vpc_id=vpc-..." -var="subnet_id=subnet-..." -var="availability_zone=ap-south-1a" -var="allowed_client_cidr=YOUR_IP/32" -var="key_pair_name=YOUR_KEY"
```

## 7. Connect Play Verse Android App
1. Open **Play Verse → Cloud PC** tab (or the **CLOUD PC** card on Home).
2. Tap **Configure Backend**.
3. Enter `https://cloudpc.yourdomain.com` and your `BACKEND_API_TOKEN`.
4. Tap **Save & Connect** — your real Windows 10/11 PCs load with live telemetry, installed software status, safe remote installs, protocol launchers (**Microsoft RDP**, **Moonlight/Sunshine**, **NICE DCV**, **Parsec**), and **Steam** support.

## Costs Note
- **Oracle Cloud Always Free / your own PC + Tailscale**: $0/month (electricity & ISP only).
- **AWS GPU Windows (`g4dn.xlarge`)**: typically ~$0.53–$0.71/hr on-demand plus EBS persistent storage (~$0.08/GB-month) and Windows license cost — **stop instances when not gaming** to avoid continuous charges.

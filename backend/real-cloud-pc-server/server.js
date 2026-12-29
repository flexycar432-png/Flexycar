'use strict';

/**
 * Play Verse — REAL CLOUD PC Control Backend
 *
 * Connects the Android app to genuine Windows 10/11 machines via either:
 *   1. registered_hosts — real Windows PCs/VMs you own (Tailscale, LAN, Proxmox, VPS),
 *      with real TCP reachability probes (never fabricates telemetry or fake running VMs).
 *   2. aws              — real AWS EC2 Windows instances using @aws-sdk/client-ec2,
 *      with your own licensed Windows AMI IDs and IAM credentials.
 *   3. none (default)   — returns honest HTTP 503 errors explaining what must be configured.
 */

const crypto = require('crypto');
const fs = require('fs');
const net = require('net');
const path = require('path');
const express = require('express');

loadDotEnv(path.join(__dirname, '.env'));

const app = express();
app.disable('x-powered-by');
app.use(express.json({ limit: '64kb' }));

const PORT = clampInt(process.env.PORT, 8443, 1, 65535);
const BACKEND_API_TOKEN = (process.env.BACKEND_API_TOKEN || '').trim();
const AGENT_API_TOKEN = (process.env.AGENT_API_TOKEN || '').trim();
const CLOUD_PROVIDER = (process.env.CLOUD_PROVIDER || 'none').trim().toLowerCase();
const REGISTERED_HOSTS_FILE = path.resolve(
  __dirname,
  (process.env.REGISTERED_HOSTS_FILE || './hosts.json').trim()
);

const AGENT_TTL_MS = 2 * 60 * 1000;
const agentSnapshots = new Map();
const pendingInstalls = new Map();
const rateBuckets = new Map();

// Strict allow-list for remote software installation (prevents arbitrary command injection)
const ALLOWLISTED_APPS = {
  chrome: { label: 'Google Chrome', wingetId: 'Google.Chrome' },
  edge: { label: 'Microsoft Edge', wingetId: 'Microsoft.Edge' },
  vscode: { label: 'VS Code', wingetId: 'Microsoft.VisualStudioCode' },
  visual_studio: { label: 'Visual Studio Community', wingetId: 'Microsoft.VisualStudio.2022.Community' },
  steam: { label: 'Steam', wingetId: 'Valve.Steam' },
  vlc: { label: 'VLC Media Player', wingetId: 'VideoLAN.VLC' },
  git: { label: 'Git', wingetId: 'Git.Git' },
  nodejs: { label: 'Node.js LTS', wingetId: 'OpenJS.NodeJS.LTS' },
  python: { label: 'Python 3.12', wingetId: 'Python.Python.3.12' },
  ffmpeg: { label: 'FFmpeg', wingetId: 'Gyan.FFmpeg' },
  gimp: { label: 'GIMP Image Editor', wingetId: 'GIMP.GIMP' },
  audacity: { label: 'Audacity Audio Editor', wingetId: 'Audacity.Audacity' },
  davinci_resolve: { label: 'DaVinci Resolve', wingetId: 'BlackmagicDesign.DaVinciResolve' }
};

app.use((req, res, next) => {
  res.setHeader('X-Content-Type-Options', 'nosniff');
  res.setHeader('X-Frame-Options', 'DENY');
  res.setHeader('Referrer-Policy', 'no-referrer');
  const now = Date.now();
  const key = req.ip || 'local';
  const bucket = rateBuckets.get(key) || { count: 0, resetAt: now + 60_000 };
  if (now > bucket.resetAt) {
    bucket.count = 0;
    bucket.resetAt = now + 60_000;
  }
  bucket.count += 1;
  rateBuckets.set(key, bucket);
  if (bucket.count > 120) {
    return res.status(429).json({ error: 'Rate limit exceeded. Try again shortly.' });
  }
  return next();
});

const VALID_PROTOCOLS = new Set(['rdp', 'moonlight', 'nice_dcv', 'parsec']);
const VALID_WINDOWS = new Set(['windows_10', 'windows_11']);
const INSTANCE_ID_RE = /^[a-zA-Z0-9._:-]{1,64}$/;
const HOSTNAME_RE = /^[a-zA-Z0-9._-]{1,253}$/;

// --- Utility helpers ---

function loadDotEnv(filePath) {
  if (!fs.existsSync(filePath)) return;
  const lines = fs.readFileSync(filePath, 'utf8').split(/\r?\n/);
  for (const rawLine of lines) {
    const line = rawLine.trim();
    if (!line || line.startsWith('#')) continue;
    const eq = line.indexOf('=');
    if (eq <= 0) continue;
    const key = line.slice(0, eq).trim();
    let value = line.slice(eq + 1).trim();
    if (
      (value.startsWith('"') && value.endsWith('"')) ||
      (value.startsWith("'") && value.endsWith("'"))
    ) {
      value = value.slice(1, -1);
    }
    if (process.env[key] === undefined) {
      process.env[key] = value;
    }
  }
}

function clampInt(val, fallback, min, max) {
  const n = Number.parseInt(String(val ?? ''), 10);
  if (!Number.isFinite(n)) return fallback;
  return Math.min(max, Math.max(min, n));
}

function sanitizeText(value, maxLen = 80) {
  return String(value ?? '').replace(/[\r\n\t]/g, ' ').trim().slice(0, maxLen);
}

function isValidHost(host) {
  if (!host || typeof host !== 'string') return false;
  const trimmed = host.trim();
  if (net.isIP(trimmed) !== 0) return true;
  return HOSTNAME_RE.test(trimmed) && !trimmed.includes('..');
}

function safeTokenEquals(provided, expected) {
  const a = Buffer.from(provided, 'utf8');
  const b = Buffer.from(expected, 'utf8');
  if (a.length !== b.length) return false;
  return crypto.timingSafeEqual(a, b);
}

function requireBearerAuth(req, res, next) {
  if (!BACKEND_API_TOKEN) {
    return res.status(503).json({
      error:
        'Backend BACKEND_API_TOKEN is not configured. Set a strong token in .env before connecting Play Verse.'
    });
  }
  const auth = req.header('Authorization') || '';
  if (!auth.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Missing Authorization: Bearer token.' });
  }
  const token = auth.slice('Bearer '.length).trim();
  if (!token || !safeTokenEquals(token, BACKEND_API_TOKEN)) {
    return res.status(401).json({ error: 'Invalid API token.' });
  }
  return next();
}

function requireAgentAuth(req, res, next) {
  if (!AGENT_API_TOKEN) {
    return res.status(503).json({
      error: 'AGENT_API_TOKEN is not configured on the backend.'
    });
  }
  const auth = req.header('Authorization') || '';
  if (!auth.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Missing Authorization: Bearer agent token.' });
  }
  const token = auth.slice('Bearer '.length).trim();
  if (!token || !safeTokenEquals(token, AGENT_API_TOKEN)) {
    return res.status(401).json({ error: 'Invalid agent token.' });
  }
  return next();
}

function getFreshAgentSnapshot(instanceId) {
  const snap = agentSnapshots.get(instanceId);
  if (!snap) return null;
  if (Date.now() - snap.receivedAtMs > AGENT_TTL_MS) {
    agentSnapshots.delete(instanceId);
    return null;
  }
  return snap;
}

function probeTcpPort(host, port, timeoutMs = 1500) {
  return new Promise((resolve) => {
    if (!isValidHost(host) || port < 1 || port > 65535) {
      resolve(false);
      return;
    }
    const socket = new net.Socket();
    let settled = false;
    const done = (ok) => {
      if (settled) return;
      settled = true;
      socket.destroy();
      resolve(ok);
    };
    socket.setTimeout(timeoutMs);
    socket.once('connect', () => done(true));
    socket.once('timeout', () => done(false));
    socket.once('error', () => done(false));
    socket.connect(port, host);
  });
}

function protocolDefaultPort(protocol) {
  switch (protocol) {
    case 'moonlight':
      return 47989;
    case 'nice_dcv':
      return 8443;
    case 'parsec':
      return 443;
    case 'rdp':
    default:
      return 3389;
  }
}

function buildSessionUrl(instance, protocol, hostAddress, port) {
  if (instance.sessionUrl) return instance.sessionUrl;
  if (!hostAddress) return '';
  switch (protocol) {
    case 'nice_dcv':
      return `https://${hostAddress}:${port}`;
    case 'moonlight':
      return `http://${hostAddress}:${instance.sunshinePort || 47989}`;
    case 'rdp':
      return `rdp://${hostAddress}:${port}`;
    case 'parsec':
      return 'https://parsec.app/downloads';
    default:
      return '';
  }
}

// --- registered_hosts storage ---

function readRegisteredHosts() {
  if (!fs.existsSync(REGISTERED_HOSTS_FILE)) return [];
  const raw = fs.readFileSync(REGISTERED_HOSTS_FILE, 'utf8').trim();
  if (!raw) return [];
  const parsed = JSON.parse(raw);
  return Array.isArray(parsed) ? parsed : [];
}

function writeRegisteredHosts(hosts) {
  const dir = path.dirname(REGISTERED_HOSTS_FILE);
  if (!fs.existsSync(dir)) fs.mkdirSync(dir, { recursive: true });
  fs.writeFileSync(REGISTERED_HOSTS_FILE, JSON.stringify(hosts, null, 2), 'utf8');
}

async function formatRegisteredHost(host) {
  const protocol = VALID_PROTOCOLS.has(host.protocol) ? host.protocol : 'rdp';
  const rdpPort = clampInt(host.rdpPort, 3389, 1, 65535);
  const sunshinePort = clampInt(host.sunshinePort, 47989, 1, 65535);
  const probePort =
    protocol === 'moonlight' ? sunshinePort : protocol === 'nice_dcv' ? 8443 : rdpPort;

  const isReachable = host.hostAddress
    ? await probeTcpPort(host.hostAddress, probePort)
    : false;

  // Never fabricate live CPU/RAM/disk usage; merge only fresh real telemetry from windows-host-agent.ps1.
  const hw = host.hardware || {};
  const snap = getFreshAgentSnapshot(host.id);
  const agentHw = snap?.hardware || {};
  return {
    id: host.id,
    name: sanitizeText(host.name || 'Windows Cloud PC', 64),
    windowsVersion: VALID_WINDOWS.has(host.windowsVersion) ? host.windowsVersion : 'windows_11',
    state: isReachable || snap ? 'running' : 'stopped',
    region: sanitizeText(host.region || 'Registered Host', 48),
    hostAddress: host.hostAddress || '',
    rdpPort,
    sunshinePort,
    username: sanitizeText(host.username || '', 64),
    protocol,
    sessionUrl: host.sessionUrl || '',
    moonlightUuid: sanitizeText(host.moonlightUuid || '', 80),
    steamInstalled: snap ? snap.installedApps.includes('steam') : Boolean(host.steamInstalled),
    agentOnline: Boolean(snap),
    installedApps: snap ? snap.installedApps : [],
    hardware: {
      cpuCores: clampInt(agentHw.cpuCores ?? hw.cpuCores, 0, 0, 512),
      cpuUsagePercent:
        typeof agentHw.cpuUsagePercent === 'number'
          ? Math.round(agentHw.cpuUsagePercent)
          : typeof hw.cpuUsagePercent === 'number'
            ? Math.round(hw.cpuUsagePercent)
            : null,
      ramTotalGb: clampInt(agentHw.ramTotalGb ?? hw.ramTotalGb, 0, 0, 2048),
      ramUsedGb:
        typeof agentHw.ramUsedGb === 'number'
          ? Number(agentHw.ramUsedGb.toFixed(1))
          : typeof hw.ramUsedGb === 'number'
            ? Number(hw.ramUsedGb.toFixed(1))
            : null,
      gpuModel: sanitizeText(agentHw.gpuModel || hw.gpuModel || 'Not reported', 80),
      gpuVramGb:
        typeof agentHw.gpuVramGb === 'number'
          ? Math.round(agentHw.gpuVramGb)
          : typeof hw.gpuVramGb === 'number'
            ? Math.round(hw.gpuVramGb)
            : null,
      storageTotalGb: clampInt(agentHw.storageTotalGb ?? hw.storageTotalGb, 0, 0, 65536),
      storageUsedGb:
        typeof agentHw.storageUsedGb === 'number'
          ? Number(agentHw.storageUsedGb.toFixed(1))
          : typeof hw.storageUsedGb === 'number'
            ? Number(hw.storageUsedGb.toFixed(1))
            : null,
      persistentStorage: hw.persistentStorage !== false,
      bandwidthMbps: clampInt(hw.bandwidthMbps, 0, 0, 10000),
      internetSpeedMbps:
        typeof agentHw.internetSpeedMbps === 'number'
          ? Number(agentHw.internetSpeedMbps.toFixed(1))
          : null,
      streamFps: typeof agentHw.streamFps === 'number' ? Math.round(agentHw.streamFps) : null,
      streamResolution: agentHw.streamResolution ? sanitizeText(agentHw.streamResolution, 32) : null,
      latencyMs: typeof agentHw.latencyMs === 'number' ? Math.round(agentHw.latencyMs) : null
    },
    supportsClipboard: protocol === 'rdp' || protocol === 'nice_dcv',
    supportsFileTransfer: protocol === 'rdp' || protocol === 'nice_dcv',
    supportsAudio: true,
    updatedAt: snap ? new Date(snap.receivedAtMs).toISOString() : new Date().toISOString()
  };
}

// --- AWS EC2 adapter (optional, only active when CLOUD_PROVIDER=aws) ---

function loadAwsEc2() {
  let ec2;
  try {
    ec2 = require('@aws-sdk/client-ec2');
  } catch {
    const err = new Error(
      'CLOUD_PROVIDER=aws requires @aws-sdk/client-ec2. Run "npm install @aws-sdk/client-ec2" in /backend/real-cloud-pc-server.'
    );
    err.status = 503;
    throw err;
  }
  const region = (process.env.AWS_REGION || '').trim();
  if (!region) {
    const err = new Error('Missing AWS_REGION in .env.');
    err.status = 503;
    throw err;
  }
  return { ec2, client: new ec2.EC2Client({ region }) };
}

function mapEc2State(name) {
  switch (String(name || '').toLowerCase()) {
    case 'running':
      return 'running';
    case 'stopped':
      return 'stopped';
    case 'pending':
      return 'starting';
    case 'stopping':
    case 'shutting-down':
      return 'stopping';
    default:
      return 'unknown';
  }
}

function tagValue(instance, key) {
  const match = (instance.Tags || []).find((t) => t.Key === key);
  return match ? match.Value : '';
}

function formatEc2Instance(inst) {
  const protocolRaw = tagValue(inst, 'PlayVerseProtocol') || process.env.AWS_DEFAULT_PROTOCOL || 'rdp';
  const protocol = VALID_PROTOCOLS.has(protocolRaw) ? protocolRaw : 'rdp';
  const winRaw = tagValue(inst, 'PlayVerseWindows') || 'windows_11';
  const cpuCores = inst.CpuOptions?.CoreCount || 0;
  const ramGb = clampInt(tagValue(inst, 'PlayVerseRamGb'), 0, 0, 2048);
  const storageGb = clampInt(tagValue(inst, 'PlayVerseStorageGb'), 0, 0, 65536);

  const snap = getFreshAgentSnapshot(inst.InstanceId);
  const agentHw = snap?.hardware || {};

  return {
    id: inst.InstanceId,
    name: tagValue(inst, 'Name') || inst.InstanceId,
    windowsVersion: VALID_WINDOWS.has(winRaw) ? winRaw : 'windows_11',
    state: mapEc2State(inst.State?.Name),
    region: process.env.AWS_REGION || 'aws',
    hostAddress: inst.PublicIpAddress || inst.PrivateIpAddress || '',
    rdpPort: 3389,
    sunshinePort: 47989,
    username: tagValue(inst, 'PlayVerseUser') || 'Administrator',
    protocol,
    sessionUrl: tagValue(inst, 'PlayVerseSessionUrl') || '',
    moonlightUuid: tagValue(inst, 'PlayVerseMoonlightUuid') || '',
    steamInstalled: snap ? snap.installedApps.includes('steam') : tagValue(inst, 'PlayVerseSteam') !== 'false',
    agentOnline: Boolean(snap),
    installedApps: snap ? snap.installedApps : [],
    hardware: {
      cpuCores: clampInt(agentHw.cpuCores ?? cpuCores, 0, 0, 512),
      cpuUsagePercent: typeof agentHw.cpuUsagePercent === 'number' ? Math.round(agentHw.cpuUsagePercent) : null,
      ramTotalGb: clampInt(agentHw.ramTotalGb ?? ramGb, 0, 0, 2048),
      ramUsedGb: typeof agentHw.ramUsedGb === 'number' ? Number(agentHw.ramUsedGb.toFixed(1)) : null,
      gpuModel: sanitizeText(agentHw.gpuModel || tagValue(inst, 'PlayVerseGpu') || inst.InstanceType || 'AWS EC2 Instance', 80),
      gpuVramGb: typeof agentHw.gpuVramGb === 'number' ? Math.round(agentHw.gpuVramGb) : null,
      storageTotalGb: clampInt(agentHw.storageTotalGb ?? storageGb, 0, 0, 65536),
      storageUsedGb: typeof agentHw.storageUsedGb === 'number' ? Number(agentHw.storageUsedGb.toFixed(1)) : null,
      persistentStorage: true,
      bandwidthMbps: clampInt(tagValue(inst, 'PlayVerseBandwidthMbps'), 0, 0, 10000),
      internetSpeedMbps: typeof agentHw.internetSpeedMbps === 'number' ? Number(agentHw.internetSpeedMbps.toFixed(1)) : null,
      streamFps: typeof agentHw.streamFps === 'number' ? Math.round(agentHw.streamFps) : null,
      streamResolution: agentHw.streamResolution ? sanitizeText(agentHw.streamResolution, 32) : null,
      latencyMs: typeof agentHw.latencyMs === 'number' ? Math.round(agentHw.latencyMs) : null
    },
    supportsClipboard: protocol === 'rdp' || protocol === 'nice_dcv',
    supportsFileTransfer: protocol === 'rdp' || protocol === 'nice_dcv',
    supportsAudio: true,
    updatedAt: snap ? new Date(snap.receivedAtMs).toISOString() : new Date().toISOString()
  };
}

// --- Provider dispatch ---

function ensureConfigured(res) {
  if (CLOUD_PROVIDER === 'registered_hosts' || CLOUD_PROVIDER === 'aws') return true;
  res.status(503).json({
    error:
      'No real cloud PC provider is configured. Set CLOUD_PROVIDER=registered_hosts (for your own Windows PCs) or CLOUD_PROVIDER=aws (with licensed Windows AMI IDs & IAM credentials) in .env.'
  });
  return false;
}

// --- Public health endpoint (no secrets exposed) ---

app.get('/health', (_req, res) => {
  res.json({
    ok: true,
    provider: CLOUD_PROVIDER,
    configured: CLOUD_PROVIDER === 'registered_hosts' || CLOUD_PROVIDER === 'aws',
    authConfigured: Boolean(BACKEND_API_TOKEN),
    agentAuthConfigured: Boolean(AGENT_API_TOKEN),
    timestamp: new Date().toISOString()
  });
});

// --- Real Windows Host Telemetry Agent heartbeat (separate AGENT_API_TOKEN) ---
app.post('/api/cloudpc/agent/heartbeat', requireAgentAuth, (req, res) => {
  const body = req.body || {};
  const instanceId = sanitizeText(body.instanceId || '', 64);
  if (!INSTANCE_ID_RE.test(instanceId)) {
    return res.status(400).json({ error: 'Invalid or missing instanceId.' });
  }
  const hw = body.hardware || {};
  const installedApps = Array.isArray(body.installedApps)
    ? body.installedApps
        .map((id) => sanitizeText(id, 40).toLowerCase())
        .filter((id) => Boolean(ALLOWLISTED_APPS[id]) || id === 'office' || id === 'photoshop' || id === 'minecraft' || id === 'gta_v' || id === 'forza_horizon')
    : [];

  agentSnapshots.set(instanceId, {
    receivedAtMs: Date.now(),
    installedApps: Array.from(new Set(installedApps)),
    hardware: {
      cpuCores: typeof hw.cpuCores === 'number' ? clampInt(hw.cpuCores, 0, 0, 512) : undefined,
      cpuUsagePercent: typeof hw.cpuUsagePercent === 'number' ? Math.min(100, Math.max(0, hw.cpuUsagePercent)) : null,
      ramTotalGb: typeof hw.ramTotalGb === 'number' ? clampInt(hw.ramTotalGb, 0, 0, 2048) : undefined,
      ramUsedGb: typeof hw.ramUsedGb === 'number' ? Math.max(0, hw.ramUsedGb) : null,
      gpuModel: hw.gpuModel ? sanitizeText(hw.gpuModel, 80) : undefined,
      gpuVramGb: typeof hw.gpuVramGb === 'number' ? Math.max(0, hw.gpuVramGb) : null,
      storageTotalGb: typeof hw.storageTotalGb === 'number' ? clampInt(hw.storageTotalGb, 0, 0, 65536) : undefined,
      storageUsedGb: typeof hw.storageUsedGb === 'number' ? Math.max(0, hw.storageUsedGb) : null,
      internetSpeedMbps: typeof hw.internetSpeedMbps === 'number' ? Math.max(0, hw.internetSpeedMbps) : null,
      streamFps: typeof hw.streamFps === 'number' ? Math.max(0, hw.streamFps) : null,
      streamResolution: hw.streamResolution ? sanitizeText(hw.streamResolution, 32) : null,
      latencyMs: typeof hw.latencyMs === 'number' ? Math.max(0, hw.latencyMs) : null
    }
  });

  const queued = pendingInstalls.get(instanceId) || [];
  pendingInstalls.set(instanceId, []);
  return res.json({
    ok: true,
    installTasks: queued.map((appId) => ({
      appId,
      wingetId: ALLOWLISTED_APPS[appId].wingetId,
      label: ALLOWLISTED_APPS[appId].label
    }))
  });
});

// --- Allow-listed remote software install queue ---
app.post('/api/cloudpc/instances/:id/install', requireBearerAuth, (req, res) => {
  if (!ensureConfigured(res)) return;
  const { id } = req.params;
  if (!INSTANCE_ID_RE.test(id)) {
    return res.status(400).json({ error: 'Invalid instance ID.' });
  }
  const appId = sanitizeText(req.body?.appId || '', 40).toLowerCase();
  const spec = ALLOWLISTED_APPS[appId];
  if (!spec) {
    return res.status(400).json({
      error: `App "${appId}" is not in the safe winget allow-list. Supported: ${Object.keys(ALLOWLISTED_APPS).join(', ')}.`
    });
  }
  const snap = getFreshAgentSnapshot(id);
  if (!snap) {
    return res.status(409).json({
      error: `Windows host agent is not reporting for "${id}". Run windows-host-agent.ps1 on your PC, or run: winget install ${spec.wingetId}`
    });
  }
  const list = pendingInstalls.get(id) || [];
  if (!list.includes(appId)) list.push(appId);
  pendingInstalls.set(id, list);
  return res.status(202).json({
    queued: true,
    appId,
    wingetId: spec.wingetId,
    label: spec.label,
    message: `Queued ${spec.label} installation on ${id}. The Windows agent will install it on the next heartbeat.`
  });
});

// --- Authenticated Cloud PC routes ---

app.get('/api/cloudpc/instances', requireBearerAuth, async (_req, res) => {
  if (!ensureConfigured(res)) return;
  try {
    if (CLOUD_PROVIDER === 'registered_hosts') {
      const hosts = readRegisteredHosts();
      const instances = await Promise.all(hosts.map(formatRegisteredHost));
      return res.json({ instances });
    }

    if (CLOUD_PROVIDER === 'aws') {
      const { ec2, client } = loadAwsEc2();
      const data = await client.send(
        new ec2.DescribeInstancesCommand({
          Filters: [
            { Name: 'tag:PlayVerseManaged', Values: ['true'] },
            {
              Name: 'instance-state-name',
              Values: ['pending', 'running', 'stopping', 'stopped']
            }
          ]
        })
      );
      const instances = [];
      for (const reservation of data.Reservations || []) {
        for (const inst of reservation.Instances || []) {
          instances.push(formatEc2Instance(inst));
        }
      }
      return res.json({ instances });
    }
  } catch (err) {
    return res.status(err.status || 500).json({ error: err.message || 'Failed to list Cloud PCs.' });
  }
});

app.post('/api/cloudpc/instances', requireBearerAuth, async (req, res) => {
  if (!ensureConfigured(res)) return;
  try {
    const body = req.body || {};
    const name = sanitizeText(body.name || 'Windows Cloud PC', 64);
    const windowsVersion = VALID_WINDOWS.has(body.windowsVersion)
      ? body.windowsVersion
      : 'windows_11';
    const protocol = VALID_PROTOCOLS.has(body.protocol) ? body.protocol : 'rdp';
    const cpuCores = clampInt(body.cpuCores, 4, 2, 128);
    const ramGb = clampInt(body.ramGb, 16, 4, 512);
    const storageGb = clampInt(body.storageGb, 120, 40, 4096);
    const bandwidthMbps = clampInt(body.bandwidthMbps, 50, 5, 1000);
    const gpuTier = sanitizeText(body.gpuTier || 'Standard GPU', 64);
    const ownerTag = sanitizeText(body.ownerTag || '', 64);

    if (CLOUD_PROVIDER === 'registered_hosts') {
      const hostAddress = sanitizeText(body.hostAddress || '', 253);
      if (!hostAddress || !isValidHost(hostAddress)) {
        return res.status(400).json({
          error:
            'In registered_hosts mode, creating an entry requires a real hostAddress (IP or DNS hostname) of your licensed Windows 10/11 PC. Cloud VM auto-provisioning requires CLOUD_PROVIDER=aws with valid AMI IDs and IAM credentials.'
        });
      }
      const hosts = readRegisteredHosts();
      const newHost = {
        id: `pc-${crypto.randomBytes(6).toString('hex')}`,
        name,
        windowsVersion,
        region: sanitizeText(body.region || 'Registered Host', 48),
        hostAddress,
        rdpPort: clampInt(body.rdpPort, 3389, 1, 65535),
        sunshinePort: clampInt(body.sunshinePort, 47989, 1, 65535),
        username: sanitizeText(body.username || '', 64),
        protocol,
        sessionUrl: sanitizeText(body.sessionUrl || '', 256),
        moonlightUuid: sanitizeText(body.moonlightUuid || '', 80),
        steamInstalled: body.steamInstalled !== false,
        ownerTag,
        hardware: {
          cpuCores,
          ramTotalGb: ramGb,
          gpuModel: gpuTier,
          storageTotalGb: storageGb,
          persistentStorage: true,
          bandwidthMbps
        }
      };
      hosts.push(newHost);
      writeRegisteredHosts(hosts);
      return res.status(201).json({ instance: await formatRegisteredHost(newHost) });
    }

    if (CLOUD_PROVIDER === 'aws') {
      const amiId =
        windowsVersion === 'windows_10'
          ? (process.env.AWS_WIN10_AMI_ID || '').trim()
          : (process.env.AWS_WIN11_AMI_ID || '').trim();
      const subnetId = (process.env.AWS_SUBNET_ID || '').trim();
      const securityGroupId = (process.env.AWS_SECURITY_GROUP_ID || '').trim();
      const keyPairName = (process.env.AWS_KEY_PAIR_NAME || '').trim();
      const instanceType = (process.env.AWS_INSTANCE_TYPE || 'g4dn.xlarge').trim();

      if (!amiId || !subnetId || !securityGroupId || !keyPairName) {
        return res.status(503).json({
          error:
            `Missing AWS launch configuration for ${windowsVersion}. Set AWS_WIN10_AMI_ID/AWS_WIN11_AMI_ID, AWS_SUBNET_ID, AWS_SECURITY_GROUP_ID, and AWS_KEY_PAIR_NAME in .env.`
        });
      }

      const { ec2, client } = loadAwsEc2();
      const result = await client.send(
        new ec2.RunInstancesCommand({
          ImageId: amiId,
          InstanceType: instanceType,
          MinCount: 1,
          MaxCount: 1,
          KeyName: keyPairName,
          SubnetId: subnetId,
          SecurityGroupIds: [securityGroupId],
          BlockDeviceMappings: [
            {
              DeviceName: '/dev/sda1',
              Ebs: {
                VolumeSize: Math.max(storageGb, clampInt(process.env.AWS_EBS_VOLUME_GB, 120, 40, 4096)),
                VolumeType: 'gp3',
                Encrypted: true,
                DeleteOnTermination: false
              }
            }
          ],
          TagSpecifications: [
            {
              ResourceType: 'instance',
              Tags: [
                { Key: 'Name', Value: name },
                { Key: 'PlayVerseManaged', Value: 'true' },
                { Key: 'PlayVerseWindows', Value: windowsVersion },
                { Key: 'PlayVerseProtocol', Value: protocol },
                { Key: 'PlayVerseGpu', Value: gpuTier },
                { Key: 'PlayVerseRamGb', Value: String(ramGb) },
                { Key: 'PlayVerseStorageGb', Value: String(storageGb) },
                { Key: 'PlayVerseBandwidthMbps', Value: String(bandwidthMbps) },
                { Key: 'PlayVerseOwner', Value: ownerTag }
              ]
            }
          ]
        })
      );
      const created = result.Instances?.[0];
      if (!created) {
        return res.status(500).json({ error: 'AWS did not return a created instance.' });
      }
      return res.status(201).json({ instance: formatEc2Instance(created) });
    }
  } catch (err) {
    return res.status(err.status || 500).json({ error: err.message || 'Failed to create Cloud PC.' });
  }
});

app.post('/api/cloudpc/instances/:id/:action', requireBearerAuth, async (req, res) => {
  if (!ensureConfigured(res)) return;
  const { id, action } = req.params;
  if (!INSTANCE_ID_RE.test(id)) {
    return res.status(400).json({ error: 'Invalid instance ID.' });
  }
  if (!['start', 'stop', 'restart', 'session'].includes(action)) {
    return res.status(404).json({ error: 'Unsupported action.' });
  }

  try {
    if (action === 'session') {
      return await handleCreateSession(id, res);
    }

    if (CLOUD_PROVIDER === 'registered_hosts') {
      const hosts = readRegisteredHosts();
      const target = hosts.find((h) => h.id === id);
      if (!target) return res.status(404).json({ error: `Cloud PC "${id}" not found.` });

      return res.status(501).json({
        error: `Remote power control (${action}) requires a cloud hypervisor (CLOUD_PROVIDER=aws) or Wake-on-LAN/IPMI agent. Power on "${target.name}" directly, or deploy AWS mode.`
      });
    }

    if (CLOUD_PROVIDER === 'aws') {
      const { ec2, client } = loadAwsEc2();
      if (action === 'start') {
        await client.send(new ec2.StartInstancesCommand({ InstanceIds: [id] }));
      } else if (action === 'stop') {
        await client.send(new ec2.StopInstancesCommand({ InstanceIds: [id] }));
      } else if (action === 'restart') {
        await client.send(new ec2.RebootInstancesCommand({ InstanceIds: [id] }));
      }
      const desc = await client.send(new ec2.DescribeInstancesCommand({ InstanceIds: [id] }));
      const inst = desc.Reservations?.[0]?.Instances?.[0];
      if (!inst) return res.status(404).json({ error: `AWS instance "${id}" not found.` });
      return res.json({ instance: formatEc2Instance(inst) });
    }
  } catch (err) {
    return res.status(err.status || 500).json({ error: err.message || `Action "${action}" failed.` });
  }
});

async function handleCreateSession(id, res) {
  let instance = null;
  if (CLOUD_PROVIDER === 'registered_hosts') {
    const hosts = readRegisteredHosts();
    const target = hosts.find((h) => h.id === id);
    if (!target) return res.status(404).json({ error: `Cloud PC "${id}" not found.` });
    instance = await formatRegisteredHost(target);
  } else if (CLOUD_PROVIDER === 'aws') {
    const { ec2, client } = loadAwsEc2();
    const desc = await client.send(new ec2.DescribeInstancesCommand({ InstanceIds: [id] }));
    const inst = desc.Reservations?.[0]?.Instances?.[0];
    if (!inst) return res.status(404).json({ error: `AWS instance "${id}" not found.` });
    instance = formatEc2Instance(inst);
  }

  if (!instance.hostAddress) {
    return res.status(409).json({
      error: `Cloud PC "${instance.name}" has no reachable hostAddress yet (state: ${instance.state}). Start the PC and wait for an IP address.`
    });
  }

  const protocol = VALID_PROTOCOLS.has(instance.protocol) ? instance.protocol : 'rdp';
  const port =
    protocol === 'moonlight'
      ? instance.sunshinePort || 47989
      : protocol === 'rdp'
        ? instance.rdpPort || 3389
        : protocolDefaultPort(protocol);

  const expiresAt = new Date(Date.now() + 30 * 60 * 1000).toISOString();
  return res.json({
    session: {
      instanceId: instance.id,
      protocol,
      hostAddress: instance.hostAddress,
      port,
      username: instance.username || '',
      sessionUrl: buildSessionUrl(instance, protocol, instance.hostAddress, port),
      moonlightUuid: instance.moonlightUuid || '',
      expiresAt
    }
  });
}

app.use((err, _req, res, _next) => {
  if (err && err.type === 'entity.parse.failed') {
    return res.status(400).json({ error: 'Invalid JSON request body.' });
  }
  return res.status(500).json({ error: 'Internal server error.' });
});

app.listen(PORT, '127.0.0.1', () => {
  console.log(
    `Play Verse Real Cloud PC backend listening on http://127.0.0.1:${PORT} (provider=${CLOUD_PROVIDER}, auth=${BACKEND_API_TOKEN ? 'enabled' : 'missing'})`
  );
});

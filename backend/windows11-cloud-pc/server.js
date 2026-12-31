'use strict';

const crypto = require('crypto');
const express = require('express');
const fs = require('fs');
const net = require('net');
const path = require('path');

const app = express();

const PORT = Number(process.env.PORT || 8787);
const API_TOKEN = (process.env.WIN11_API_TOKEN || '').trim();
const AGENT_TOKEN = (process.env.WIN11_AGENT_TOKEN || '').trim();
const TAILSCALE_HOST = (process.env.WIN11_TAILSCALE_HOST || '').trim();
const RDP_PORT = Number(process.env.WIN11_RDP_PORT || 3389);
const STREAM_URL = (process.env.WIN11_STREAM_URL || '').trim();
const ALLOWED_ORIGIN = (process.env.ALLOWED_ORIGIN || '').trim();
const FILES_DIR = path.resolve(process.env.WIN11_FILES_DIR || path.join(__dirname, 'shared_files'));
const MAX_UPLOAD_BYTES = 50 * 1024 * 1024;
const MAX_CLIPBOARD_CHARS = 16000;

fs.mkdirSync(FILES_DIR, { recursive: true });

let activeSession = null;
let clipboardState = { text: '', updatedAt: null };
let latestTelemetry = null;

function constantTimeTokenMatch(provided, expected) {
  if (!provided || !expected) return false;
  const a = crypto.createHash('sha256').update(String(provided)).digest();
  const b = crypto.createHash('sha256').update(String(expected)).digest();
  return crypto.timingSafeEqual(a, b);
}

function extractBearer(req) {
  const header = req.get('authorization') || '';
  if (!header.toLowerCase().startsWith('bearer ')) return '';
  return header.slice(7).trim();
}

function isValidStreamUrl(raw) {
  if (!raw) return false;
  try {
    const parsed = new URL(raw);
    return parsed.protocol === 'https:' || parsed.protocol === 'http:';
  } catch {
    return false;
  }
}

function isSafeFilename(name) {
  if (!name || typeof name !== 'string') return false;
  if (name !== path.basename(name)) return false;
  if (name.includes('\0') || name === '.' || name === '..') return false;
  return /^[a-zA-Z0-9._\- ()]+$/.test(name) && name.length <= 160;
}

function resolveSafeFile(name) {
  if (!isSafeFilename(name)) return null;
  const resolved = path.resolve(FILES_DIR, name);
  if (!resolved.startsWith(FILES_DIR + path.sep)) return null;
  return resolved;
}

function probeTcpPort(host, port, timeoutMs = 2500) {
  return new Promise((resolve) => {
    const started = Date.now();
    const socket = new net.Socket();
    let settled = false;
    const finish = (reachable, error) => {
      if (settled) return;
      settled = true;
      socket.destroy();
      resolve({
        reachable,
        latencyMs: reachable ? Date.now() - started : null,
        error: error || null
      });
    };
    socket.setTimeout(timeoutMs);
    socket.once('connect', () => finish(true, null));
    socket.once('timeout', () => finish(false, 'TCP probe timed out'));
    socket.once('error', (err) => finish(false, err.message));
    socket.connect(port, host);
  });
}

// Strict CORS — never wildcard on authenticated endpoints
app.use((req, res, next) => {
  if (ALLOWED_ORIGIN && req.get('origin') === ALLOWED_ORIGIN) {
    res.setHeader('Access-Control-Allow-Origin', ALLOWED_ORIGIN);
    res.setHeader('Vary', 'Origin');
    res.setHeader('Access-Control-Allow-Headers', 'Authorization, Content-Type, X-File-Name');
    res.setHeader('Access-Control-Allow-Methods', 'GET, POST, OPTIONS');
  }
  res.setHeader('X-Content-Type-Options', 'nosniff');
  if (req.method === 'OPTIONS') return res.sendStatus(204);
  next();
});

app.use(express.json({ limit: '64kb' }));

function requireApiAuth(req, res, next) {
  if (!API_TOKEN) {
    return res.status(503).json({
      status: 'setup_required',
      message: 'WIN11_API_TOKEN is not configured on the gateway server.'
    });
  }
  if (!constantTimeTokenMatch(extractBearer(req), API_TOKEN)) {
    return res.status(401).json({ error: 'Unauthorized' });
  }
  next();
}

function requireAgentAuth(req, res, next) {
  if (!AGENT_TOKEN) {
    return res.status(503).json({
      status: 'setup_required',
      message: 'WIN11_AGENT_TOKEN is not configured on the gateway server.'
    });
  }
  if (!constantTimeTokenMatch(extractBearer(req), AGENT_TOKEN)) {
    return res.status(401).json({ error: 'Unauthorized' });
  }
  next();
}

app.get('/api/win11/health', requireApiAuth, async (req, res) => {
  if (!TAILSCALE_HOST) {
    return res.status(503).json({
      status: 'setup_required',
      configured: false,
      message: 'Set WIN11_TAILSCALE_HOST to your authorized persistent Windows 10/11 VM Tailscale IP or MagicDNS name.'
    });
  }

  const probe = await probeTcpPort(TAILSCALE_HOST, RDP_PORT);
  const validStream = isValidStreamUrl(STREAM_URL);

  return res.json({
    status: probe.reachable ? 'online' : 'offline',
    configured: true,
    tailscaleHost: TAILSCALE_HOST,
    rdpPort: RDP_PORT,
    latencyMs: probe.latencyMs,
    streamConfigured: validStream,
    streamUrl: validStream ? STREAM_URL : null,
    activeSessionId: activeSession ? activeSession.sessionId : null,
    telemetry: latestTelemetry,
    message: probe.reachable
      ? `Windows VM reachable over Tailscale (${probe.latencyMs}ms).`
      : `Windows VM unreachable at ${TAILSCALE_HOST}:${RDP_PORT} (${probe.error}). Verify Tailscale and NLA RDP are running.`
  });
});

app.post('/api/win11/session/connect', requireApiAuth, async (req, res) => {
  if (!TAILSCALE_HOST) {
    return res.status(503).json({
      status: 'setup_required',
      message: 'Configure WIN11_TAILSCALE_HOST on the gateway before connecting.'
    });
  }

  const probe = await probeTcpPort(TAILSCALE_HOST, RDP_PORT);
  if (!probe.reachable) {
    return res.status(502).json({
      status: 'offline',
      message: `Cannot reach persistent Windows VM at ${TAILSCALE_HOST}:${RDP_PORT} (${probe.error}).`
    });
  }

  const validStream = isValidStreamUrl(STREAM_URL);
  activeSession = {
    sessionId: crypto.randomUUID(),
    startedAt: new Date().toISOString(),
    tailscaleHost: TAILSCALE_HOST,
    rdpPort: RDP_PORT,
    latencyMs: probe.latencyMs
  };

  return res.json({
    status: 'online',
    sessionId: activeSession.sessionId,
    tailscaleHost: TAILSCALE_HOST,
    rdpPort: RDP_PORT,
    latencyMs: probe.latencyMs,
    streamUrl: validStream ? STREAM_URL : null,
    telemetry: latestTelemetry,
    message: validStream
      ? 'Connected to persistent Windows VM stream gateway.'
      : 'Windows VM is online over Tailscale. Set WIN11_STREAM_URL (e.g. Apache Guacamole HTTPS) for in-app viewing, or launch via native Windows App (RDP with NLA).'
  });
});

app.post('/api/win11/session/disconnect', requireApiAuth, (req, res) => {
  activeSession = null;
  return res.json({
    status: 'offline',
    message: 'Session closed.'
  });
});

app.get('/api/win11/files', requireApiAuth, (req, res) => {
  const entries = fs.readdirSync(FILES_DIR, { withFileTypes: true })
    .filter((d) => d.isFile() && isSafeFilename(d.name))
    .map((d) => {
      const stat = fs.statSync(path.join(FILES_DIR, d.name));
      return {
        name: d.name,
        sizeBytes: stat.size,
        modifiedAt: stat.mtime.toISOString()
      };
    })
    .sort((a, b) => (a.modifiedAt < b.modifiedAt ? 1 : -1));

  res.json({ files: entries });
});

app.post('/api/win11/files/upload', requireApiAuth, (req, res) => {
  const rawName = String(req.get('x-file-name') || '').trim();
  const safeBase = rawName.replace(/[^a-zA-Z0-9._\- ()]/g, '_').slice(0, 140);
  if (!safeBase || safeBase === '.' || safeBase === '..') {
    return res.status(400).json({ error: 'Provide a valid X-File-Name header.' });
  }
  const dest = resolveSafeFile(safeBase);
  if (!dest) {
    return res.status(400).json({ error: 'Invalid file name.' });
  }

  let received = 0;
  let aborted = false;
  const out = fs.createWriteStream(dest);

  req.on('data', (chunk) => {
    received += chunk.length;
    if (received > MAX_UPLOAD_BYTES && !aborted) {
      aborted = true;
      out.destroy();
      fs.unlink(dest, () => {});
      if (!res.headersSent) {
        res.status(413).json({ error: 'File exceeds 50 MB limit.' });
      }
      req.destroy();
    }
  });

  req.pipe(out);
  out.on('finish', () => {
    if (!aborted && !res.headersSent) {
      res.status(201).json({ name: safeBase, sizeBytes: received });
    }
  });
  out.on('error', () => {
    if (!aborted && !res.headersSent) {
      res.status(500).json({ error: 'Failed to store uploaded file.' });
    }
  });
});

app.get('/api/win11/files/:name', requireApiAuth, (req, res) => {
  const resolved = resolveSafeFile(req.params.name);
  if (!resolved || !fs.existsSync(resolved)) {
    return res.status(404).json({ error: 'File not found.' });
  }
  res.setHeader('Content-Disposition', `attachment; filename="${path.basename(resolved)}"`);
  return res.sendFile(resolved);
});

app.get('/api/win11/clipboard', requireApiAuth, (req, res) => {
  res.json(clipboardState);
});

app.post('/api/win11/clipboard', requireApiAuth, (req, res) => {
  const text = typeof req.body?.text === 'string' ? req.body.text : '';
  if (text.length > MAX_CLIPBOARD_CHARS) {
    return res.status(413).json({ error: `Clipboard text exceeds ${MAX_CLIPBOARD_CHARS} characters.` });
  }
  clipboardState = { text, updatedAt: new Date().toISOString() };
  res.json(clipboardState);
});

app.post('/api/win11/agent/telemetry', requireAgentAuth, (req, res) => {
  const body = req.body || {};
  latestTelemetry = {
    osName: typeof body.osName === 'string' ? body.osName.slice(0, 80) : 'Windows 11',
    cpuCores: Number.isFinite(Number(body.cpuCores)) ? Number(body.cpuCores) : null,
    ramTotalGb: Number.isFinite(Number(body.ramTotalGb)) ? Number(body.ramTotalGb) : null,
    diskFreeGb: Number.isFinite(Number(body.diskFreeGb)) ? Number(body.diskFreeGb) : null,
    nlaEnabled: typeof body.nlaEnabled === 'boolean' ? body.nlaEnabled : null,
    tailscaleIp: typeof body.tailscaleIp === 'string' ? body.tailscaleIp.slice(0, 64) : null,
    tools: {
      python: Boolean(body.tools?.python),
      vscode: Boolean(body.tools?.vscode),
      node: Boolean(body.tools?.node),
      git: Boolean(body.tools?.git),
      ffmpeg: Boolean(body.tools?.ffmpeg)
    },
    reportedAt: new Date().toISOString()
  };
  res.json({ ok: true });
});

app.listen(PORT, '0.0.0.0', () => {
  console.log(`Windows 11 Cloud PC Gateway listening on port ${PORT}`);
  if (!API_TOKEN || !TAILSCALE_HOST) {
    console.log('Status: SETUP REQUIRED (set WIN11_API_TOKEN and WIN11_TAILSCALE_HOST in environment)');
  }
});

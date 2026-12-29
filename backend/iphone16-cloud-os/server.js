'use strict';

/**
 * iPhone 16 Cloud OS — Multi-Tenant Redroid (AOSP in Docker) Session Orchestrator
 *
 * Manages isolated cloud-hosted Android OS instances per user:
 *  - Dedicated persistent storage volume per (userId, sessionId)
 *  - CPU & RAM resource quotas
 *  - Start, Stop, Restart lifecycle controls
 *  - Honest HTTP 503 if Docker / binder_linux is unavailable on the host
 */

const crypto = require('crypto');
const { execFileSync } = require('child_process');
const fs = require('fs');
const path = require('path');
const express = require('express');

const PORT = Number(process.env.PORT || 8450);
const API_TOKEN = (process.env.CLOUD_OS_API_TOKEN || '').trim();
const REDROID_IMAGE = process.env.REDROID_IMAGE || 'redroid/redroid:15.0.0-latest';
const WS_SCRCPY_PUBLIC_BASE = (process.env.WS_SCRCPY_PUBLIC_BASE || '').replace(/\/$/, '');
const DATA_ROOT = path.resolve(process.env.DATA_ROOT || './data/sessions');
const DEFAULT_CPUS = Number(process.env.DEFAULT_CPUS || 4);
const DEFAULT_MEMORY_MB = Number(process.env.DEFAULT_MEMORY_MB || 4096);

const SAFE_ID_RE = /^[a-zA-Z0-9_-]{2,48}$/;

if (!API_TOKEN || API_TOKEN.length < 24) {
  console.error('FATAL: Configure CLOUD_OS_API_TOKEN (>= 24 chars) before starting.');
  process.exit(1);
}

const app = express();
app.use(express.json({ limit: '32kb' }));

function verifyBearer(req, res, next) {
  const header = req.headers.authorization || '';
  const token = header.startsWith('Bearer ') ? header.slice(7).trim() : '';
  const a = Buffer.from(token);
  const b = Buffer.from(API_TOKEN);
  if (a.length !== b.length || !crypto.timingSafeEqual(a, b)) {
    return res.status(401).json({ error: 'Unauthorized' });
  }
  return next();
}

function probeDockerAndBinder() {
  let dockerReady = false;
  let dockerError = null;
  try {
    execFileSync('docker', ['info', '--format', '{{.ServerVersion}}'], {
      encoding: 'utf8',
      timeout: 3000
    });
    dockerReady = true;
  } catch (err) {
    dockerError = err.message;
  }
  const binderReady = fs.existsSync('/dev/binder') || fs.existsSync('/dev/binderfs/binder');
  const kvmReady = fs.existsSync('/dev/kvm');
  return {
    supported: dockerReady && binderReady,
    dockerReady,
    binderReady,
    kvmReady,
    dockerError
  };
}

function containerName(userId, sessionId) {
  return `cloudos_${userId}_${sessionId}`;
}

function sessionDataDir(userId, sessionId) {
  return path.join(DATA_ROOT, userId, sessionId, 'data');
}

function adbPortFor(userId, sessionId) {
  const hash = crypto.createHash('sha256').update(`${userId}:${sessionId}`).digest();
  return 15555 + (hash.readUInt16BE(0) % 4000);
}

app.get('/api/cloud-os/health', verifyBearer, (_req, res) => {
  const host = probeDockerAndBinder();
  if (!host.supported) {
    return res.status(503).json({
      supported: false,
      message: 'Redroid container runtime or Linux binder driver is not available on this host.',
      host
    });
  }
  return res.json({ supported: true, image: REDROID_IMAGE, host });
});

app.post('/api/cloud-os/sessions', verifyBearer, (req, res) => {
  const host = probeDockerAndBinder();
  if (!host.supported) {
    return res.status(503).json({ error: 'Host cannot boot Redroid Android containers.', host });
  }

  const userId = String(req.body?.userId || '').trim();
  const sessionId = String(req.body?.sessionId || 'primary').trim();
  if (!SAFE_ID_RE.test(userId) || !SAFE_ID_RE.test(sessionId)) {
    return res.status(400).json({ error: 'Invalid userId or sessionId.' });
  }

  const name = containerName(userId, sessionId);
  const dataDir = sessionDataDir(userId, sessionId);
  const adbPort = adbPortFor(userId, sessionId);
  fs.mkdirSync(dataDir, { recursive: true });

  try {
    const existing = execFileSync(
      'docker',
      ['ps', '-a', '--filter', `name=^/${name}$`, '--format', '{{.State}}'],
      { encoding: 'utf8', timeout: 3000 }
    ).trim();

    if (!existing) {
      execFileSync(
        'docker',
        [
          'run', '-d',
          '--name', name,
          '--privileged',
          '--cpus', String(DEFAULT_CPUS),
          '--memory', `${DEFAULT_MEMORY_MB}m`,
          '-v', `${dataDir}:/data`,
          '-p', `127.0.0.1:${adbPort}:5555`,
          REDROID_IMAGE,
          'androidboot.redroid_width=1080',
          'androidboot.redroid_height=2400',
          'androidboot.redroid_dpi=440',
          'androidboot.redroid_fps=60'
        ],
        { encoding: 'utf8', timeout: 15000 }
      );
    } else if (existing !== 'running') {
      execFileSync('docker', ['start', name], { encoding: 'utf8', timeout: 10000 });
    }

    const streamUrl = WS_SCRCPY_PUBLIC_BASE
      ? `${WS_SCRCPY_PUBLIC_BASE}/#!action=stream&udid=127.0.0.1:${adbPort}&player=webcodecs`
      : null;

    return res.json({
      sessionId,
      userId,
      containerName: name,
      state: 'running',
      adbPort,
      persistentStoragePath: dataDir,
      streamUrl
    });
  } catch (err) {
    return res.status(500).json({ error: err.message });
  }
});

app.post('/api/cloud-os/sessions/:userId/:sessionId/:action', verifyBearer, (req, res) => {
  const host = probeDockerAndBinder();
  if (!host.supported) {
    return res.status(503).json({ error: 'Host cannot control Redroid containers.', host });
  }
  const { userId, sessionId, action } = req.params;
  if (!SAFE_ID_RE.test(userId) || !SAFE_ID_RE.test(sessionId)) {
    return res.status(400).json({ error: 'Invalid identifier.' });
  }
  if (!['start', 'stop', 'restart'].includes(action)) {
    return res.status(400).json({ error: 'Action must be start, stop, or restart.' });
  }
  const name = containerName(userId, sessionId);
  try {
    execFileSync('docker', [action, name], { encoding: 'utf8', timeout: 15000 });
    return res.json({ containerName: name, action, ok: true });
  } catch (err) {
    return res.status(500).json({ error: err.message });
  }
});

app.listen(PORT, () => {
  console.log(`iPhone 16 Cloud OS Orchestrator listening on :${PORT}`);
});

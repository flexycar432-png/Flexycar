#!/usr/bin/env bash
set -euo pipefail

echo "=== iPhone 16 Cloud OS — Host Compatibility Check ==="
echo "Kernel: $(uname -a)"

MISSING=0

if command -v docker >/dev/null 2>&1; then
  echo "[OK] Docker installed: $(docker --version)"
else
  echo "[FAIL] Docker is not installed (required for Redroid cloud Android containers)."
  MISSING=1
fi

if [ -e /dev/binder ] || [ -e /dev/binderfs/binder ] || lsmod 2>/dev/null | grep -q binder_linux; then
  echo "[OK] Android binder kernel driver detected."
else
  echo "[WARN] binder_linux not loaded. Run: sudo modprobe binder_linux devices=\"binder,hwbinder,vndbinder\""
  MISSING=1
fi

if [ -e /dev/kvm ]; then
  echo "[OK] /dev/kvm available (Cuttlefish / hardware virtualization ready)."
else
  echo "[INFO] /dev/kvm not present (Redroid software/GPU mode still works with binder_linux; Cuttlefish requires KVM)."
fi

MEM_MB=$(free -m | awk '/^Mem:/{print $2}')
echo "Total RAM: ${MEM_MB} MB"
if [ "${MEM_MB}" -lt 3500 ]; then
  echo "[WARN] At least 4096 MB RAM recommended per Cloud Phone instance."
fi

if [ "$MISSING" -eq 0 ]; then
  echo "RESULT: Host is compatible with Redroid Cloud Phone OS."
  exit 0
else
  echo "RESULT: Host missing required virtualization/kernel modules (see above)."
  exit 1
fi

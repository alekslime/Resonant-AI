#!/usr/bin/env bash
# One command: set everything up, then start Ollama + token server + agent.
# Ctrl-C stops everything it started.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

"$ROOT/scripts/setup-linux.sh"
exec "$ROOT/dev.sh"

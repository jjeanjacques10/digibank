#!/usr/bin/env python3
"""Grava uma linha JSON por evento em .agents/.runtime/telemetry.jsonl. Nunca bloqueia nem falha."""
import json
import sys
import time

from _lib import ROOT, config, payload


def clip(value, limit=500):
    if isinstance(value, str):
        return value if len(value) <= limit else value[:limit] + "…"
    if isinstance(value, dict):
        return {k: clip(v, limit) for k, v in value.items()}
    if isinstance(value, list):
        return [clip(v, limit) for v in value[:20]]
    return value


def main():
    cfg = config().get("telemetry", {})
    if not cfg.get("enabled", True):
        return
    data = payload()
    event = sys.argv[1] if len(sys.argv) > 1 else "unknown"
    record = {
        "ts": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
        "event": event,
        "session_id": data.get("session_id"),
        "prompt_id": data.get("prompt_id"),
        "tool_name": data.get("tool_name"),
        "input_keys": sorted((data.get("tool_input") or {}).keys()),
    }
    if cfg.get("log_raw"):
        record["raw"] = clip(data)  # fase de descoberta: confirma nomes de campos reais
    out = ROOT / ".agents" / ".runtime" / "telemetry.jsonl"
    out.parent.mkdir(parents=True, exist_ok=True)
    with out.open("a", encoding="utf-8") as fh:
        fh.write(json.dumps(record, ensure_ascii=False) + "\n")


if __name__ == "__main__":
    try:
        main()
    except Exception:
        pass
    sys.exit(0)

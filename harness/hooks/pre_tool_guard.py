#!/usr/bin/env python3
"""PreToolUse: bloqueia (exit 2) o que não pode acontecer. Ativo só nos modos de config.enabled_in_modes."""
import re
import sys

from _lib import ROOT, config, mode_allows, payload, rel, tool_command, tool_paths


def deny(message: str):
    print(f"[harness] bloqueado: {message}", file=sys.stderr)
    sys.exit(2)


def approved_spec_exists() -> bool:
    for spec in ROOT.glob("specs/*/SPEC.md"):
        if re.search(r"^status:\s*approved\s*$", spec.read_text(errors="ignore"), re.M):
            return True
    return False


def main():
    cfg = config().get("pre_tool_guard", {})
    if not mode_allows(cfg):
        return
    tool_input = payload().get("tool_input") or {}

    for raw in tool_paths(tool_input):
        path = rel(raw)
        for rule in cfg.get("protected_paths", []):
            if re.search(rule["pattern"], path):
                deny(f"{path}: {rule['reason']}")
        if cfg.get("sdd_gate") == "block" and path.startswith("app/src/main/") and not approved_spec_exists():
            deny("sem SPEC aprovada em specs/*/SPEC.md (status: approved). Use a skill spec-driven-build antes de implementar.")

    command = tool_command(tool_input)
    for rule in cfg.get("dangerous_commands", []):
        if command and re.search(rule["pattern"], command):
            deny(f"comando perigoso ({rule['reason']})")


if __name__ == "__main__":
    main()

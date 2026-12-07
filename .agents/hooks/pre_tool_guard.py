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


SPEC_PATH = re.compile(r"(^|/)specs/[^/]+/SPEC\.md$")
APPROVED = re.compile(r"status:\s*approved", re.I)


def text_values(tool_input: dict) -> str:
    """Todo texto que a chamada escreveria (conteúdo novo), exceto os caminhos."""
    skip = set(("file_path", "path", "filePath", "target_file", "file", "old_string", "old_text"))
    return "\n".join(v for k, v in tool_input.items() if k not in skip and isinstance(v, str))


def self_approval(tool_input: dict, command: str) -> bool:
    """O agente não pode aprovar a própria SPEC: quem escreve `status: approved` é o humano."""
    for raw in tool_paths(tool_input):
        if SPEC_PATH.search(rel(raw)) and APPROVED.search(text_values(tool_input)):
            return True
    return bool(command and re.search(r"specs/[^\s/]+/SPEC\.md", command) and APPROVED.search(command))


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
    if cfg.get("block_self_approval", True) and self_approval(tool_input, command):
        deny("o agente não aprova a SPEC. O desenvolvedor troca `status: draft` por `status: approved` no arquivo.")
    for rule in cfg.get("dangerous_commands", []):
        if command and re.search(rule["pattern"], command):
            deny(f"comando perigoso ({rule['reason']})")


if __name__ == "__main__":
    main()

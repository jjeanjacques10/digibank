"""Utilitários compartilhados pelos hooks do harness. Só biblioteca padrão."""
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]

# O nome exato dos campos de tool_input varia por ferramenta e não está na doc:
# aceitamos os candidatos comuns e confirmamos pela telemetria (log_raw).
PATH_KEYS = ("file_path", "path", "filePath", "target_file", "file")
CMD_KEYS = ("command", "cmd")


def payload() -> dict:
    try:
        data = json.load(sys.stdin)
        return data if isinstance(data, dict) else {}
    except Exception:
        return {}


def config() -> dict:
    try:
        return json.loads((ROOT / ".agents" / "config.json").read_text())
    except Exception:
        return {}


def mode_allows(section: dict) -> bool:
    return config().get("mode", "observe") in section.get("enabled_in_modes", [])


def tool_paths(tool_input: dict) -> list:
    return [tool_input[k] for k in PATH_KEYS if isinstance(tool_input.get(k), str)]


def tool_command(tool_input: dict) -> str:
    for k in CMD_KEYS:
        if isinstance(tool_input.get(k), str):
            return tool_input[k]
    return ""


def rel(path: str) -> str:
    """Caminho relativo à raiz do repositório, com barras normais."""
    p = pathlib.Path(path)
    if not p.is_absolute():
        p = pathlib.Path.cwd() / p
    try:
        return p.resolve().relative_to(ROOT).as_posix()
    except ValueError:
        return p.as_posix()


def emit_context(event: str, text: str) -> None:
    print(json.dumps({"hookSpecificOutput": {"hookEventName": event, "additionalContext": text}}))


def block_stop(reason: str) -> None:
    print(json.dumps({"decision": "block", "reason": reason}))

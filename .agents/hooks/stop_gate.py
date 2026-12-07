#!/usr/bin/env python3
"""Stop: não deixa o agente encerrar sem testes e sem build verde. Nunca entra em loop."""
import subprocess
import sys

from _lib import ROOT, block_stop, config, mode_allows, payload

INFRA_FAILURES = (
    "Non-resolvable parent POM", "Could not transfer artifact", "Unknown host", "Name or service not known",
    "UnknownHostException", "Unable to tunnel through proxy", "Connection refused", "Connection timed out",
    "Server returned HTTP response code: 403", "Server returned HTTP response code: 407",
)


def changed_files():
    # -uall lista arquivos novos um a um (sem -uall o git colapsa diretórios inteiros em uma linha)
    out = subprocess.run(["git", "status", "--porcelain", "-uall"], cwd=ROOT, capture_output=True, text=True).stdout
    return [line[3:].split(" -> ")[-1] for line in out.splitlines()]


def clean(output: str) -> str:
    return "\n".join(l for l in output.splitlines() if not l.startswith("Picked up")).strip()


def blocks_file(session_id):
    return ROOT / ".agents" / ".runtime" / f"stop-blocks-{session_id or 'nosession'}"


def main():
    cfg = config().get("stop_gate", {})
    if not mode_allows(cfg):
        return
    data = payload()
    if data.get("stop_hook_active"):
        return  # já fomos bloqueados neste ciclo: não gera loop

    counter = blocks_file(data.get("session_id"))
    used = int(counter.read_text()) if counter.exists() else 0
    if used >= cfg.get("max_blocks_per_session", 2):
        return  # teto duro: o humano decide

    changed = changed_files()
    main_changed = [f for f in changed if f.startswith("app/src/main/")]
    if not main_changed:
        return

    reasons = []
    domain_changed = [f for f in main_changed if "/domain/" in f]
    tests_changed = [f for f in changed
                     if f.startswith("app/src/test/java/") and f.endswith(".java") and "/architecture/" not in f]
    if cfg.get("require_tests_when_domain_changes") and domain_changed and not tests_changed:
        reasons.append("Houve mudança em domain/ sem criar ou atualizar nenhum teste em app/src/test. "
                       "Adicione cobertura para: " + ", ".join(domain_changed[:5]))

    if cfg.get("run_check"):
        try:
            result = subprocess.run(cfg["check_command"], shell=True, cwd=ROOT, capture_output=True, text=True,
                                    timeout=cfg.get("check_timeout_seconds", 110))
            output = clean(result.stdout + result.stderr)
            if result.returncode != 0 and not any(sig in output for sig in INFRA_FAILURES):
                tail = "\n".join(output.splitlines()[-40:])
                reasons.append("A validação falhou (" + cfg["check_command"] + "):\n" + tail)
        except subprocess.TimeoutExpired:
            pass  # não bloqueia por lentidão da infraestrutura

    if reasons:
        counter.parent.mkdir(parents=True, exist_ok=True)
        counter.write_text(str(used + 1))
        block_stop("\n\n".join(reasons))


if __name__ == "__main__":
    try:
        main()
    except Exception:
        sys.exit(0)

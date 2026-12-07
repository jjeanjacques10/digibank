#!/usr/bin/env python3
"""SessionStart: injeta o essencial do harness como additionalContext."""
import re
import subprocess

from _lib import ROOT, config, emit_context, payload


def git(*args):
    try:
        return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, timeout=5).stdout.strip()
    except Exception:
        return ""


def active_specs():
    found = []
    for spec in sorted(ROOT.glob("specs/*/SPEC.md")):
        approved = re.search(r"^status:\s*approved\s*$", spec.read_text(errors="ignore"), re.M)
        status = "approved" if approved else "draft"
        found.append(f"{spec.parent.name} ({status})")
    return found


def main():
    data = payload()
    cfg = config()
    changed = len(git("status", "--porcelain").splitlines())
    specs = active_specs()
    lines = [
        f"Harness Digibank ativo (modo: {cfg.get('mode', 'observe')}, sessão {data.get('source', 'startup')}).",
        "Leia AGENTS.md. Rules em .agents/rules/: architecture, code-style, security, observability, payments "
        "(cada uma traz o que é verificado automaticamente e a dívida conhecida).",
        f"Branch: {git('rev-parse', '--abbrev-ref', 'HEAD') or '?'} | arquivos alterados: {changed}.",
        "Specs: " + (", ".join(specs) if specs else "nenhuma em specs/"),
        "Validação final: sh app/mvnw -B -f app/pom.xml test (o hook de Stop roda o mesmo comando).",
    ]
    emit_context("SessionStart", "\n".join(lines))


if __name__ == "__main__":
    try:
        main()
    except Exception:
        pass

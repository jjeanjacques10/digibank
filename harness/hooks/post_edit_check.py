#!/usr/bin/env python3
"""PostToolUse: sensores rápidos (sem Maven) sobre o arquivo editado. Devolve achados como additionalContext.

Uso manual para ver o que o repositório tem hoje:  python3 harness/hooks/post_edit_check.py --sweep
"""
import re
import subprocess
import sys

from _lib import ROOT, emit_context, payload, rel, tool_paths

JAVA_RULES = [
    ("domain-purity", r"^import\s+(org\.springframework|jakarta\.|com\.jjeanjacques\.digibank\.(adapter|infrastructure))",
     "domain/ não pode depender de Spring, Jakarta, adapter ou infrastructure.", "/domain/"),
    ("money-float", r"\b(double|float|Double|Float)\b\s+\w*([Vv]alue|[Aa]mount|[Pp]rice|[Bb]alance)\w*",
     "valor monetário deve ser BigDecimal.", None),
    ("log-concat", r"\blog\.(trace|debug|info|warn|error)\(\s*\"[^\"]*\"\s*\+",
     "use placeholders ({}) no log; concatenar dado do request abre log injection.", None),
    ("log-pix-key", r"\blog\.\w+\(.*\b(pixKey|getPixKey|typePixKey)\b",
     "chave PIX é dado pessoal: não logar.", None),
    ("log-whole-payment", r"\blog\.\w+\(.*,\s*(payment|paymentEntity)\s*\)",
     "Payment tem @Data e o toString() expõe a chave PIX: logue só o id.", None),
    ("log-error-message-only", r"\blog\.error\(\s*[\w.]+\.(getMessage|toString)\(\)\s*\)",
     "perde o stacktrace e usa o nível errado para 4xx: 4xx = log.warn; 5xx = log.error(\"msg {}\", id, ex).", None),
    ("stdout", r"System\.(out|err)\.print|\.printStackTrace\(\)",
     "use o logger (@Slf4j) em vez de stdout/printStackTrace.", None),
    ("field-injection", r"@Autowired\b",
     "use injeção por construtor (@RequiredArgsConstructor), nunca @Autowired.", None),
    ("sql-concat", r"(@Query|createQuery|createNativeQuery)\s*\(.*\"\s*\+",
     "não concatene string em consulta: use parâmetro nomeado (:nome).", None),
    ("cors-wildcard", r"@CrossOrigin\b|allowedOrigins\(\s*\"\*\"",
     "CORS aberto: declare origens explícitas.", None),
    ("empty-catch", r"catch\s*\([^)]*\)\s*\{\s*\}",
     "catch vazio engole a exceção: trate, traduza ou relance com a causa.", None),
    ("generic-exception", r"throw\s+new\s+(RuntimeException|Exception)\s*\(",
     "lance uma exceção de negócio específica de domain/exceptions.", None),
    ("dto-imports-domain", r"^import\s+com\.jjeanjacques\.digibank\.domain\.model",
     "DTO não deve depender do modelo de domínio: o modelo não sai pela API.", "/adapter/input/rest/dto/"),
]

YAML_RULES = [
    ("ddl-auto", r"ddl[.-]auto:\s*(create|create-drop|update)\b",
     "ddl.auto recria/altera o schema a cada start; o schema é init.sql."),
    ("hardcoded-secret", r"^\s*password:\s*(?!\$\{)\S+",
     "senha literal no YAML: use variável de ambiente (${DB_PASSWORD})."),
    ("show-sql", r"show-sql:\s*true",
     "show-sql imprime SQL (e dados) no log: só no perfil local."),
    ("actuator-exposure", r"include:\s*[\"']?\*",
     "Actuator expondo todos os endpoints: liste só health/info."),
    ("actuator-details", r"show-details:\s*always",
     "health com detalhes abertos vaza informação de infraestrutura."),
]


def scan(path: str, text: str):
    findings = []
    lines = text.splitlines()
    if path.endswith(".java") and "/src/main/" in path:
        for name, pattern, msg, only_in in JAVA_RULES:
            if only_in and only_in not in "/" + path:
                continue
            for i, line in enumerate(lines, 1):
                if re.search(pattern, line):
                    findings.append(f"{path}:{i} [{name}] {msg}")
    elif re.search(r"application[^/]*\.ya?ml$", path) and "/src/main/" in path:
        for name, pattern, msg in YAML_RULES:
            for i, line in enumerate(lines, 1):
                if re.search(pattern, line):
                    findings.append(f"{path}:{i} [{name}] {msg}")
    return findings


def sweep():
    files = subprocess.run(["git", "ls-files"], cwd=ROOT, capture_output=True, text=True).stdout.split()
    total = 0
    for f in files:
        if f.endswith((".java", ".yml", ".yaml")):
            for finding in scan(f, (ROOT / f).read_text(errors="ignore")):
                print(finding)
                total += 1
    print(f"-- {total} achado(s)")


def main():
    if "--sweep" in sys.argv:
        return sweep()
    findings = []
    for raw in tool_paths(payload().get("tool_input") or {}):
        path = rel(raw)
        file = ROOT / path
        if file.is_file():
            findings += scan(path, file.read_text(errors="ignore"))
    if findings:
        emit_context("PostToolUse", "Sensores do harness encontraram:\n" + "\n".join(findings[:15]))


if __name__ == "__main__":
    try:
        main()
    except Exception:
        pass

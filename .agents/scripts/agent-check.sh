#!/usr/bin/env bash
# Fonte única de verdade da validação: o hook de Stop e o CI chamam o MESMO comando.
set -euo pipefail
cd "$(dirname "$0")/../.."
sh app/mvnw -B -q -f app/pom.xml test

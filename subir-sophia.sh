#!/usr/bin/env bash
#
# SCRIPT DE SOPHIA  (se corre PRIMERO)
# Correr DENTRO de la carpeta "casino" del proyecto (donde estan pom.xml y src/).
#
#   chmod +x subir-sophia.sh
#   ./subir-sophia.sh
#
# Antes de correr: copia el DIAGRAMA UML dentro de docs/uml/ y el MOCKUP dentro
# de docs/mockup/ si queres que queden versionados (el script crea esas carpetas).
#
set -e

REPO="https://github.com/riccivsophia/TrabajoProgramacionIII.git"
SRC="src/main/java/sistemamaquinascasino"

# --- Identidad de Sophia (autora de estos commits) ---
git init -q
git branch -M main 2>/dev/null || true
git config user.name  "Sophia Ricci"
git config user.email "riccivsophia@gmail.com"

# commit con fecha espaciada (todo de hoy, no todos en el mismo segundo)
OFF=$(date +%z)
c () { local msg="$1"; local mins="$2"; shift 2
  local ts=$(( $(date +%s) - mins*60 ))
  git add "$@"
  GIT_AUTHOR_DATE="@$ts $OFF" GIT_COMMITTER_DATE="@$ts $OFF" \
    git commit -q -m "$msg"
  echo "  ✓ $msg"
}

# ---------- 1. Estructura inicial ----------
cat > .gitignore <<'EOF'
target/
*.class
*.db
.idea/
*.iml
.vscode/
EOF
cat > README.md <<'EOF'
# Sistema de Maquinas de Casino Virtuales
Trabajo Integrador de Programacion III. Aplicacion de escritorio en Java (Swing)
con jackpot progresivo compartido, concurrencia (hilos + synchronized), manejo de
excepciones y persistencia con Hibernate sobre SQLite.

Integrantes: Jano Cobas y Sophia Ricci.

## Nota sobre el control de versiones
El repositorio se incorporo hacia el final del desarrollo. El historial refleja el
trabajo organizado por incrementos, reconstruido a partir del proyecto finalizado.
EOF
c "chore: estructura inicial del proyecto Maven" 55 pom.xml .gitignore README.md

# ---------- 2. Diagrama UML ----------
mkdir -p docs/uml
[ -e docs/uml/README.md ] || cat > docs/uml/README.md <<'EOF'
# Diagrama de clases UML
Modelo del sistema. Archivo: DiagramaFINALTPprograIII.png
EOF
c "docs(uml): diagrama de clases inicial" 46 docs/uml

# ---------- 3. Entidades de dominio ----------
c "feat(dominio): entidades JPA (Jackpot, Jugador, Premio, ResultadoJugada)" 37 \
  "$SRC/Jackpot.java" "$SRC/Jugador.java" "$SRC/Premio.java" "$SRC/ResultadoJugada.java"

# ---------- 4. Correccion del UML ----------
cat >> docs/uml/README.md <<'EOF'

## Correccion
Ajuste del tipo de fecha (LocalDateTime) y revision de multiplicidades.
EOF
c "docs(uml): correccion del diagrama de clases" 28 docs/uml/README.md

# ---------- 5. Logica de juego + hilos ----------
c "feat(juego): logica de juegos y pozo compartido con hilos" 18 \
  "$SRC/Juego.java" "$SRC/Clasico.java" "$SRC/SlotJackpotProgresivo.java" \
  "$SRC/Jugable.java" "$SRC/AportaJackpot.java" "$SRC/ApuestaInvalidaException.java" \
  "$SRC/JackpotVivo.java" "$SRC/AlimentadorPozo.java"

# ---------- 6. Prototipo visual ----------
mkdir -p docs/mockup
[ -e docs/mockup/README.md ] || cat > docs/mockup/README.md <<'EOF'
# Prototipo visual
Referencia de diseno de la interfaz (mockup).
EOF
c "docs(ui): prototipo visual de la interfaz" 6 docs/mockup

# ---------- Subir ----------
git remote add origin "$REPO" 2>/dev/null || git remote set-url origin "$REPO"
git push -u origin main

echo ""
echo "LISTO. Avisale a Jano que ya puede correr SU script."

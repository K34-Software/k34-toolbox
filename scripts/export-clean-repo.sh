#!/usr/bin/env bash
# Exporta el árbol versionado (HEAD) a un repositorio nuevo con un solo commit,
# sin el historial de desarrollo. No hace push ni crea remotos.
#
# Uso: scripts/export-clean-repo.sh <directorio-destino> "<Nombre Autor>" <correo>
# Ejemplo: scripts/export-clean-repo.sh ../k34-toolbox "K34 Software" hola@ejemplo.com
set -euo pipefail

if [ $# -ne 3 ]; then
  echo "Uso: $0 <directorio-destino> \"<Nombre Autor>\" <correo>" >&2
  exit 1
fi

DEST="$1"
AUTHOR_NAME="$2"
AUTHOR_EMAIL="$3"
SRC="$(git -C "$(dirname "$0")" rev-parse --show-toplevel)"

if [ -e "$DEST" ]; then
  echo "El destino '$DEST' ya existe; elige una carpeta nueva." >&2
  exit 1
fi
if [ -n "$(git -C "$SRC" status --porcelain --untracked-files=no)" ]; then
  echo "Hay cambios sin commitear en $SRC; se exporta solo HEAD." >&2
fi

mkdir -p "$DEST"
# Solo lo versionado en HEAD: sin .git, sin archivos ignorados ni locales.
git -C "$SRC" archive --format=tar HEAD | tar -x -C "$DEST"

cd "$DEST"
git init -q -b main
git add -A
GIT_AUTHOR_NAME="$AUTHOR_NAME" GIT_AUTHOR_EMAIL="$AUTHOR_EMAIL" \
GIT_COMMITTER_NAME="$AUTHOR_NAME" GIT_COMMITTER_EMAIL="$AUTHOR_EMAIL" \
  git commit -q -m "K34 Toolbox 1.0.0"

echo "Repositorio limpio creado en: $(pwd)"
echo "Archivos: $(git ls-files | wc -l | tr -d ' ')  Commit: $(git log --oneline -1)"
echo "No se ha configurado ningún remoto ni se ha hecho push."

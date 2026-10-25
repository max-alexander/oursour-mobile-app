#!/usr/bin/env bash
# Desafíos de programación en vivo sobre el código real de la app, revisados con tests.
#
#   ./estudio/retos.sh                  lista los desafíos
#   ./estudio/retos.sh empezar x8       muestra el enunciado y agrega el test del desafío
#   ./estudio/retos.sh revisar x8       corre el test y muestra lo que cambiaste
#   ./estudio/retos.sh reiniciar x8     deshace tus cambios y quita el test
#
# En Windows se usa desde Git Bash (o la terminal de Android Studio con Git Bash).

set -u

RAIZ="$(git -C "$(dirname "$0")" rev-parse --show-toplevel)"
RETOS="$RAIZ/estudio/retos"
CODIGO="mobile/app/src/main/java/cl/oursour/mobile"
DESTINO="$RAIZ/mobile/app/src/test/java/cl/oursour/mobile/retos"
# Copia de los archivos tal como estaban al empezar (dentro de .git, así no se sube ni se ve en git status)
RESPALDO="$(git -C "$RAIZ" rev-parse --absolute-git-dir)/retos-respaldo"

campo() { sed -n "s/^$2=//p" "$RETOS/$1/info.txt"; }
enunciado() { sed '1,/^---$/d' "$RETOS/$1/info.txt"; }
archivos() { for a in $(campo "$1" archivos); do echo "$CODIGO/$a"; done; }
clase() { echo "Reto$(echo "$1" | tr '[:lower:]' '[:upper:]')Test"; }
en_curso() { [ -f "$DESTINO/$(clase "$1").kt" ]; }

# Deja solo el test de este desafío: si quedara el de otro sin resolver, no compilaría ninguno
poner_test() {
    mkdir -p "$DESTINO"
    rm -f "$DESTINO"/Reto*Test.kt
    cp "$RETOS/$1/$(clase "$1").kt" "$DESTINO/"
}

validar_id() {
    if [ -z "${1:-}" ] || [ ! -f "$RETOS/$1/info.txt" ]; then
        echo "No existe el desafío '${1:-}'. Usa ./estudio/retos.sh para ver la lista."
        exit 1
    fi
}

lista() {
    echo "Desafíos para Android Studio:"
    echo
    for id in $(ls "$RETOS" | sort -t x -k 2 -n); do
        estado=""
        en_curso "$id" && estado="  ← en curso"
        printf "  %-4s %s (%s)%s\n" "$id" "$(campo "$id" titulo)" "$(campo "$id" nivel)" "$estado"
    done
    echo
    echo "Empieza uno con: ./estudio/retos.sh empezar <id>"
}

empezar() {
    validar_id "$1"
    # Si ya lo habías empezado, se conserva la copia original para que reiniciar vuelva al inicio
    if [ ! -d "$RESPALDO/$1" ]; then
        for f in $(archivos "$1"); do
            mkdir -p "$RESPALDO/$1/$(dirname "$f")"
            cp "$RAIZ/$f" "$RESPALDO/$1/$f"
        done
    fi
    poner_test "$1"

    echo "== $1 · $(campo "$1" titulo) ($(campo "$1" nivel))"
    echo
    enunciado "$1"
    echo
    echo "Archivos para abrir en Android Studio (Shift dos veces y escribe el nombre):"
    archivos "$1" | sed 's/^/  /'
    echo
    echo "Mientras no lo implementes, el test no compila: es normal."
    echo "Para revisar: ./estudio/retos.sh revisar $1"
    echo "(o en Android Studio: mobile/app/src/test/.../retos/$(clase "$1").kt → flecha verde)"
}

revisar() {
    validar_id "$1"
    poner_test "$1"

    echo "Corriendo $(clase "$1")… (la primera vez Gradle descarga dependencias y tarda)"
    echo
    # Se deja pasar el resultado de cada test y los errores de compilación, sin el ruido de Gradle
    (cd "$RAIZ/mobile" && ./gradlew :app:testDebugUnitTest --rerun --console=plain \
        --tests "cl.oursour.mobile.retos.$(clase "$1")" 2>&1) \
        | grep -v -E '^> Task|^> There were|^BUILD|actionable task|^FAILURE|^\* |^> Run with|^> Get more|^Execution failed|^w: |^\s+at |^\s*$'
    resultado=${PIPESTATUS[0]}

    echo
    echo "== Lo que cambiaste"
    git -C "$RAIZ" --no-pager diff --stat -- $(archivos "$1")
    git -C "$RAIZ" --no-pager diff -- $(archivos "$1")
    echo
    if [ $resultado -eq 0 ]; then
        echo "✓ Logrado. Ahora explícalo en voz alta como si estuviera el profe."
        echo "  Para volver a practicarlo: ./estudio/retos.sh reiniciar $1"
    else
        echo "✗ Todavía no. Lee arriba qué test falló (o el error de compilación) y vuelve a intentar."
        echo "  Para comparar con la solución modelo, está en el juego (Programar en vivo → $1)."
    fi
    return $resultado
}

reiniciar() {
    validar_id "$1"
    echo "Estos archivos van a volver a como estaban cuando empezaste $1:"
    archivos "$1" | sed 's/^/  /'
    printf "¿Seguro? (s/n) "
    read -r respuesta
    [ "$respuesta" = "s" ] || { echo "No se cambió nada."; exit 0; }
    if [ -d "$RESPALDO/$1" ]; then
        for f in $(archivos "$1"); do cp "$RESPALDO/$1/$f" "$RAIZ/$f"; done
        rm -rf "${RESPALDO:?}/$1"
    else
        git -C "$RAIZ" checkout -- $(archivos "$1")
    fi
    rm -f "$DESTINO/$(clase "$1").kt"
    rmdir "$DESTINO" 2>/dev/null
    echo "Listo, $1 quedó como al principio."
}

case "${1:-lista}" in
    lista) lista ;;
    empezar) empezar "${2:-}" ;;
    revisar) revisar "${2:-}" ;;
    reiniciar) reiniciar "${2:-}" ;;
    *) sed -n '2,9p' "$0" | sed 's/^# \{0,1\}//' ;;
esac

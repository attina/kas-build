#!/bin/sh
set -eu

cd "$(dirname "$0")"
export PATH="${PWD}:${PATH}"

LOADER="${LOADER:-loader.bin}"
FLASH_TOOL="${FLASH_TOOL:-upgrade_tool}"

if [ "${1:-}" != "" ]; then
    WIC_FILE="$1"
else
    WIC_FILE=""
    for pattern in "bsp-image-*.wic" "core-image-base-*.rootfs.wic" "*.wic"; do
        for f in $pattern; do
            if [ -f "$f" ]; then
                WIC_FILE="$f"
                break 2
            fi
        done
    done
fi

if [ ! -f "$LOADER" ]; then
    echo "Error: loader binary not found: $LOADER" >&2
    exit 1
fi

if [ -z "$WIC_FILE" ] || [ ! -f "$WIC_FILE" ]; then
    echo "Error: no .wic image found in ${PWD} (pass one as \$1)" >&2
    exit 1
fi

echo "Flashing $WIC_FILE with $LOADER using $FLASH_TOOL..."

case "$FLASH_TOOL" in
    upgrade_tool)
        upgrade_tool db "$LOADER"
        upgrade_tool wl 0x0 "$WIC_FILE"
        upgrade_tool rd
        ;;
    rkdeveloptool)
        rkdeveloptool db "$LOADER"
        rkdeveloptool wl 0x0 "$WIC_FILE"
        rkdeveloptool rd
        ;;
    *)
        echo "Error: unsupported FLASH_TOOL '$FLASH_TOOL' (use upgrade_tool or rkdeveloptool)" >&2
        exit 1
        ;;
esac

#!/bin/sh
set -eu

cd "$(dirname "$0")"
export PATH="${PWD}:${PATH}"

LOADER="${LOADER:-loader.bin}"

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

if [ -z "$WIC_FILE" ] || [ ! -f "$WIC_FILE" ]; then
    echo "Error: no .wic image found in ${PWD} (pass one as \$1)" >&2
    exit 1
fi

DEV_LIST="$(upgrade_tool ld 2>&1 || true)"
if ! printf '%s\n' "$DEV_LIST" | grep -q "DevNo="; then
    echo "Error: no Rockchip USB device found (connect board in Maskrom or Loader mode)" >&2
    printf '%s\n' "$DEV_LIST" >&2
    exit 1
fi

if printf '%s\n' "$DEV_LIST" | grep -qi "Mode=Maskrom"; then
    if [ ! -f "$LOADER" ]; then
        echo "Error: Maskrom mode requires loader binary, not found: $LOADER" >&2
        exit 1
    fi
    echo "Detected Maskrom mode. Downloading $LOADER and flashing $WIC_FILE..."
    upgrade_tool db "$LOADER"
elif printf '%s\n' "$DEV_LIST" | grep -qi "Mode=Loader"; then
    echo "Detected Loader mode. Skipping $LOADER and flashing $WIC_FILE..."
else
    echo "Warning: unknown device mode, attempting to flash $WIC_FILE directly:"
    printf '%s\n' "$DEV_LIST"
fi

upgrade_tool wl 0x0 "$WIC_FILE"
upgrade_tool rd

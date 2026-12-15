#!/usr/bin/env bash
# Export the board files from a single, offline Yocto rootfs to Debian's layout.
set -euo pipefail

if [[ $# != 2 ]]; then
    echo "Usage: $0 BOARD BSP_ROOTFS_DIR > BOARD-bsp.tar.gz" >&2
    exit 2
fi
board=$1
case "$board" in
    ok3576) dtb=rk3576-forlinx-ok3576 ;;
    rk3576acp) dtb=rk3576-picocom-rk3576acp ;;
    scb600|scb605) dtb=rk3399-picocom-$board ;;
    *) echo "Unknown Rockchip board: $board" >&2; exit 2 ;;
esac
cd -- "$2"
source_root=$PWD
fit=boot/fitImage
extlinux=boot/extlinux/extlinux.conf
config=$(fdtget -t s "$fit" /configurations default)
if [[ $(fdtget -t s "$fit" "/configurations/$config" fdt) != "fdt-$dtb.dtb" ]]; then
    echo "The default FIT configuration does not select $dtb.dtb" >&2
    exit 1
fi
if ! grep -Eiq '^[[:space:]]*(kernel|linux)[[:space:]]+/boot/fitImage[[:space:]]*$' "$extlinux"; then
    echo "Expected the BSP extlinux configuration to boot /boot/fitImage" >&2
    exit 1
fi

shopt -s nullglob
modules=(lib/modules/*/modules.dep)
if [[ ${#modules[@]} != 1 ]]; then
    echo "Expected one kernel release with a modules.dep index under lib/modules" >&2
    exit 1
fi
files=("${modules[0]%/modules.dep}")
if [[ -d lib/firmware ]]; then
    files+=(lib/firmware)
fi
if [[ -f etc/fw_env.config ]]; then
    files+=(etc/fw_env.config)
fi
if [[ $board == rk3576acp ]]; then
    files+=(etc/bcmdhd-ap6256-config.txt etc/modprobe.d/bcmdhd-ap6256.conf
            etc/modules-load.d/bcmdhd.conf etc/NetworkManager/conf.d/wifi-mac.conf)
    drivers=("${modules[0]%/modules.dep}"/extra/bcmdhd.ko*)
    if [[ ${#drivers[@]} == 0 ]]; then
        echo "Missing the RK3576ACP bcmdhd module" >&2
        exit 1
    fi
    for suffix in bin txt clm_blob; do
        file="lib/firmware/brcm/brcmfmac43456-sdio.picocom,rk3576acp.$suffix"
        if [[ ! -s $file ]]; then
            echo "Missing RK3576ACP firmware file: $file" >&2
            exit 1
        fi
    done
fi

# FIT and extlinux can be links to versioned names in a BSP release.
staging=$(mktemp -d)
trap 'rm -rf -- "$staging"' EXIT
mkdir -p "$staging/boot/extlinux"
cp -L --preserve=mode,timestamps "$fit" "$staging/$fit"
cp -L --preserve=mode,timestamps "$extlinux" "$staging/$extlinux"

# Transform archive member names while preserving relative symlink targets.
tar --owner=0 --group=0 --numeric-owner \
    --exclude='lib/firmware/regulatory.db*' \
    --transform='flags=rh;s,^lib/,usr/lib/,' -czf - -C "$staging" "$fit" "$extlinux" -C "$source_root" -- "${files[@]}"

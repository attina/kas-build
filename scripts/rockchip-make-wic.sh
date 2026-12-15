#!/usr/bin/env bash
# Assemble a bootable Rockchip .wic disk image from an Isar Debian rootfs
# tarball and Yocto BSP artifacts (idbloader.img, u-boot.itb, fitImage, modules).
set -euo pipefail

usage() {
    cat <<'EOF' >&2
Usage: rockchip-make-wic.sh [OPTIONS] BOARD

Options:
  -i, --isar-rootfs PATH    Isar rootfs tarball
                            (default: build-isar/tmp/deploy/images/<BOARD>/bsp-image-debian-trixie-<BOARD>.tar.gz)
  -d, --bsp-deploy DIR      Yocto deploy dir containing idbloader.img & u-boot.itb
                            (default: build/tmp/deploy/images/<BOARD>)
  -r, --bsp-rootfs DIR      Yocto assembled rootfs dir (used if --bsp-tar is not set)
                            (default: build/tmp/work/<BOARD>-poky-linux/core-image-base/1.0/rootfs)
  -b, --bsp-tar PATH        Pre-generated <BOARD>-bsp.tar.gz from rockchip-bsp-archive.sh
  -o, --output PATH         Output .wic path
                            (default: build-isar/tmp/deploy/images/<BOARD>/bsp-image-debian-trixie-<BOARD>.wic)
  -e, --extra-mb MB         Extra free space in MiB for rootfs ext4 (default: 128)
  -h, --help                Show this help
EOF
    exit 2
}

isar_tar=""
bsp_deploy=""
bsp_rootfs=""
bsp_tar=""
output_wic=""
extra_mb=128

while [[ $# -gt 0 ]]; do
    case "$1" in
        -i|--isar-rootfs) isar_tar=$2; shift 2 ;;
        -d|--bsp-deploy)  bsp_deploy=$2; shift 2 ;;
        -r|--bsp-rootfs)  bsp_rootfs=$2; shift 2 ;;
        -b|--bsp-tar)     bsp_tar=$2; shift 2 ;;
        -o|--output)      output_wic=$2; shift 2 ;;
        -e|--extra-mb)    extra_mb=$2; shift 2 ;;
        -h|--help)        usage ;;
        -*)               echo "Unknown option: $1" >&2; usage ;;
        *)                break ;;
    esac
done

if [[ $# -ne 1 ]]; then
    usage
fi
board=$1

repo_root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
isar_tar=${isar_tar:-"$repo_root/build-isar/tmp/deploy/images/$board/bsp-image-debian-trixie-$board.tar.gz"}
bsp_deploy=${bsp_deploy:-"$repo_root/build/tmp/deploy/images/$board"}
bsp_rootfs=${bsp_rootfs:-"$repo_root/build/tmp/work/$board-poky-linux/core-image-base/1.0/rootfs"}
output_wic=${output_wic:-"$repo_root/build-isar/tmp/deploy/images/$board/bsp-image-debian-trixie-$board.wic"}

idbloader="$bsp_deploy/idbloader.img"
uboot_itb="$bsp_deploy/u-boot.itb"

for req in "$isar_tar" "$idbloader" "$uboot_itb"; do
    if [[ ! -f "$req" ]]; then
        echo "Missing required file: $req" >&2
        exit 1
    fi
done

for cmd in fakeroot mkfs.ext4 sfdisk dd truncate bmaptool; do
    if ! command -v "$cmd" >/dev/null 2>&1; then
        echo "Missing required host tool: $cmd" >&2
        exit 1
    fi
done

workdir=$(mktemp -d)
trap 'rm -rf -- "$workdir"' EXIT

if [[ -z "$bsp_tar" ]]; then
    if [[ ! -d "$bsp_rootfs" ]]; then
        echo "Missing Yocto BSP rootfs directory: $bsp_rootfs" >&2
        exit 1
    fi
    bsp_tar="$workdir/$board-bsp.tar.gz"
    "$repo_root/scripts/rockchip-bsp-archive.sh" "$board" "$bsp_rootfs" > "$bsp_tar"
elif [[ ! -f "$bsp_tar" ]]; then
    echo "Missing BSP archive: $bsp_tar" >&2
    exit 1
fi

rootfs_dir="$workdir/rootfs"
rootfs_ext4="$workdir/rootfs.ext4"
mkdir -p "$rootfs_dir" "$(dirname "$output_wic")"

fakeroot -- bash -euo pipefail -c '
    tar --numeric-owner --xattrs -xpf "$1" -C "$2"
    tar --numeric-owner -xpf "$3" -C "$2"
    used_mb=$(du -sm "$2" | awk "{print \$1}")
    ext4_mb=$(( used_mb + used_mb / 5 + $4 ))
    truncate -s "${ext4_mb}M" "$5"
    mkfs.ext4 -q -F -L rootfsA -d "$2" "$5"
' _ "$isar_tar" "$rootfs_dir" "$bsp_tar" "$extra_mb" "$rootfs_ext4"

rootfs_bytes=$(stat -c '%s' "$rootfs_ext4")
rootfs_sectors=$(( (rootfs_bytes + 511) / 512 ))
rootfs_start=32768
# Leave 64 sectors at the end for the backup GPT header
total_sectors=$(( rootfs_start + rootfs_sectors + 64 ))

rm -f "$output_wic"
truncate -s "$(( total_sectors * 512 ))" "$output_wic"

sfdisk -q "$output_wic" <<EOF
label: gpt
unit: sectors
first-lba: 34

start=64,    size=7104,  type=0FC63DAF-8483-4772-8E79-3D69D8477DE4, name="loader1"
start=7168,  size=512,   type=0FC63DAF-8483-4772-8E79-3D69D8477DE4, name="v_storage"
start=7680,  size=384,   type=0FC63DAF-8483-4772-8E79-3D69D8477DE4, name="reserved"
start=8064,  size=64,    type=0FC63DAF-8483-4772-8E79-3D69D8477DE4, name="reserved1"
start=8128,  size=64,    type=0FC63DAF-8483-4772-8E79-3D69D8477DE4, name="uboot_env"
start=8192,  size=8192,  type=0FC63DAF-8483-4772-8E79-3D69D8477DE4, name="reserved2"
start=16384, size=8192,  type=0FC63DAF-8483-4772-8E79-3D69D8477DE4, name="loader2"
start=24576, size=8192,  type=0FC63DAF-8483-4772-8E79-3D69D8477DE4, name="atf"
start=32768, size=${rootfs_sectors}, type=B921B045-1DF0-41C3-AF44-4C6F280D3FAE, name="rootfsA", attrs="LegacyBIOSBootable"
EOF

dd if="$idbloader" of="$output_wic" bs=512 seek=64 conv=notrunc status=none
dd if="$uboot_itb" of="$output_wic" bs=512 seek=16384 conv=notrunc status=none
dd if="$rootfs_ext4" of="$output_wic" bs=512 seek=32768 conv=notrunc status=none

bmaptool create -o "${output_wic}.bmap" "$output_wic"
echo "Created $output_wic ($(du -h "$output_wic" | awk '{print $1}')) and ${output_wic}.bmap"

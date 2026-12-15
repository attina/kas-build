# RK3399 builds

This document covers RK3399 platform boards maintained in this repository:

- `scb600`
- `scb605`

## Isar and Debian Trixie

The Isar entry builds an arm64 root filesystem with packages from Debian.
Set `board` to `scb600` or `scb605`. The existing OpenWrt and Yocto
entries under `kas/rockchip/` retain their original build systems.

```sh
board=scb600
KAS_BUILD_DIR="$PWD/build-isar" kas-container --isar-privileged build "isar/rockchip/$board.yml"
isar_rootfs="$PWD/build-isar/tmp/deploy/images/$board/bsp-image-debian-trixie-$board.tar.gz"
```

### Current Yocto FIT/extlinux layout

```sh
bsp_root="$PWD/build/tmp/work/$board-poky-linux/core-image-base/1.0/rootfs"
scripts/rockchip-bsp-archive.sh "$board" "$bsp_root" > "$board-bsp.tar.gz"
```

Use the read-only mounted rootfs from the same board's BSP release as
`bsp_root` if the Yocto work directory is unavailable. The archive contains
the matching FIT with its SCB device tree, modules and firmware. Apply both
archives to the empty
`rootfsA` partition using the [Rockchip installation steps](RK3576-README.md#install-the-root-filesystem-with-the-rockchip-bsp).
### openEuler 5.10 BSP with a separate boot.img

Some SCB600/SCB605 releases have separate `uboot`, `trust`, `boot` and
`rootfs` GPT partitions. The loader takes the kernel and DTB from `boot.img`
and the kernel selects the root partition by PARTUUID. Check the actual
partition names and PARTUUID with `lsblk -o NAME,PARTLABEL,PARTUUID,MOUNTPOINTS`.
Keep the existing GPT identifiers and boot partitions. For this layout,
extract the Debian rootfs onto the mounted, empty `rootfs` partition and
copy the matching driver and firmware trees from the same board's offline
BSP rootfs. The loader continues to supply the original kernel arguments.

```sh
bsp_root=/mnt/rockchip-bsp       # read-only rootfs from the installed BSP release
root_mount=/mnt/rockchip-root    # empty destination root partition
mountpoint -q "$root_mount" &&
    sudo tar --numeric-owner --xattrs -xpf "$isar_rootfs" -C "$root_mount" &&
    sudo cp -a "$bsp_root/lib/modules" "$bsp_root/lib/firmware" "$root_mount/usr/lib/"
```

## Yocto BSP build and flashing

### Get the Source Code

```bash
git clone https://github.com/picocom-chips/kas-build.git
cd kas-build
```

### Build Images

Build the SCB600 image:

```bash
kas build kas/rockchip/scb600.yml
```

Build the SCB605 image:

```bash
kas build kas/rockchip/scb605.yml
```

### Checkout Layers Only

```bash
kas checkout kas/rockchip/scb600.yml
kas checkout kas/rockchip/scb605.yml
```

### Images Created by the Build System

The final images are available under `build/latest` after the build completes.

## Flash

SCB600 and SCB605 can boot from SD card. Create a bootable SD card with `SDDiskTool` from the RK3399 SDK package.

![SDDiskTool](https://github.com/picocom-chips/kas-build/assets/149779491/3fd1e1f3-b4c6-4151-8bba-f1eb7268960a)

## Customization

### Kernel Source

The local Linux kernel source can be found under the shared work directory after running the build. For example:

```text
build/tmp/work-shared/scb600/kernel-source
build/tmp/work-shared/scb605/kernel-source
```

### Build SDK

Build an SDK for SCB600:

```bash
kas shell kas/rockchip/scb600.yml -c "bitbake core-image-base -c populate_sdk"
```

Build an SDK for SCB605:

```bash
kas shell kas/rockchip/scb605.yml -c "bitbake core-image-base -c populate_sdk"
```

### Build Extra Packages

Example:

```bash
kas shell kas/rockchip/scb600.yml -c "bitbake vpp-core"
kas shell kas/rockchip/scb600.yml -c "bitbake package-index"
```

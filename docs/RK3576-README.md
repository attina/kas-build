# RK3576 builds

This document covers RK3576 platform boards maintained in this repository:

- `ok3576`
- `rk3576acp`

## Isar and Debian Trixie

Select `ok3576` or `rk3576acp`. Isar builds an arm64 root filesystem
with APT configured for the public Debian repositories.

```sh
board=rk3576acp
KAS_BUILD_DIR="$PWD/build-isar" kas-container --isar-privileged build "isar/rockchip/$board.yml"
isar_rootfs="$PWD/build-isar/tmp/deploy/images/$board/bsp-image-debian-trixie-$board.tar.gz"
```

### Build a bootable `.wic` disk image (optional)

When both the Isar rootfs (`build-isar/`) and the Yocto BSP (`build/`) are present locally, you can assemble a full bootable `.wic` (and `.wic.bmap`) directly without `sudo`:

```sh
scripts/rockchip-make-wic.sh "$board"
```

This outputs `build-isar/tmp/deploy/images/$board/bsp-image-debian-trixie-$board.wic` (with `idbloader.img`, `u-boot.itb`, and `rootfsA` containing `/boot/fitImage`, `/boot/extlinux/extlinux.conf`, kernel modules, and firmware), which can be flashed directly to eMMC/SD using `rkdeveloptool` or `upgrade_tool`.

### Install the root filesystem with the Rockchip BSP

Start with media provisioned with the board's working loader, U-Boot and
GPT layout. The existing U-Boot entry loads the FIT from
`/boot/fitImage` on the partition named `rootfsA`. The FIT contains the
board's kernel and DTB. Keep the U-Boot environment and loader partitions in
place during a root filesystem upgrade. Use the flashing commands in the Yocto section with the complete Yocto disk images.

Use a complete BSP release for this **same board**. Set `bsp_root` to the
read-only mount of its rootfs ext4 image. When a Yocto build is available
locally, its assembled `rootfs` directory also works. With GNU tar and
`fdtget` (Debian package `device-tree-compiler`) installed on the host,
export the boot configuration, FIT, matching modules, and board firmware.

```sh
bsp_root="$PWD/build/tmp/work/$board-poky-linux/core-image-base/1.0/rootfs"
scripts/rockchip-bsp-archive.sh "$board" "$bsp_root" > "$board-bsp.tar.gz"
```

Mount the destination's empty ext4 `rootfsA` partition at `root_mount`
on an offline system. Check the mounted device and its GPT partition name
before extracting the two archives.

```sh
root_mount=/mnt/rockchip-root
findmnt --mountpoint "$root_mount"
lsblk -o NAME,PARTLABEL,FSTYPE,MOUNTPOINTS
mountpoint -q "$root_mount" &&
    sudo tar --numeric-owner --xattrs -xpf "$isar_rootfs" -C "$root_mount" &&
    sudo tar --numeric-owner -xpf "$board-bsp.tar.gz" -C "$root_mount"
```

The BSP archive places modules and firmware under Debian's `/usr/lib` and
carries the original kernel command line in `/boot/extlinux/extlinux.conf`.
On first boot check the active release and device tree. Install Docker from
APT on boards that host containers. Keeping it optional reduces the base
image's storage requirement.

```sh
uname -r
test -d "/lib/modules/$(uname -r)"
tr -d '\0' </proc/device-tree/model
apt update
apt install docker.io
```

NetworkManager uses DHCP on an unconfigured Ethernet port. The legacy
RK3576ACP and SCB6xx Yocto configuration assigned `172.16.16.16/24` to
`eth0`. To retain that address, select the corresponding wired connection
from the serial console and apply the deployment's gateway.

```sh
nmcli connection show
nmcli connection modify "$connection" ipv4.method manual ipv4.addresses 172.16.16.16/24 ipv4.gateway 172.16.16.1
nmcli connection up "$connection"
```

### RK3576ACP peripherals

The BSP archive carries the RT kernel, matching PCIe/UIO modules, AP6256
`bcmdhd` module, board calibration, firmware and module-loading settings.
The Isar recipe for `rk-hciattach` builds the Rockchip UART utility from the
BSP source against Trixie's libc. Wireless tools, BlueZ, NetworkManager and
the board's networking and debugging packages come from Debian. The legacy
`phytool` utility has no Trixie arm64 package in the main archive.

Check `uname -r`, `modinfo bcmdhd`, `nmcli device` and `bluetoothctl list`
on the target. Applications that use the legacy `/mnt/huge32m` hugetlbfs
mount or performance governor should configure those for the deployed board.
The legacy startup script also resizes a hard-coded MMC partition.

## Yocto BSP build and flashing

The Yocto configuration produces the existing Rockchip BSP and complete
Yocto images with the original boot media layout.

### Get the Source Code

```bash
git clone https://github.com/picocom-chips/kas-build.git
cd kas-build
```

### Build Images

Build the Forlinx OK3576 image:

```bash
kas build kas/rockchip/ok3576.yml
```

Build the Picocom RK3576ACP image:

```bash
kas build kas/rockchip/rk3576acp.yml
```

### Checkout Layers Only

```bash
kas checkout kas/rockchip/ok3576.yml
kas checkout kas/rockchip/rk3576acp.yml
```

### Build SDK

Build an SDK for OK3576:

```bash
kas shell kas/rockchip/ok3576.yml -c "bitbake core-image-base -c populate_sdk"
```

Build an SDK for RK3576ACP:

```bash
kas shell kas/rockchip/rk3576acp.yml -c "bitbake core-image-base -c populate_sdk"
```

### Build Extra Packages

Example:

```bash
kas shell kas/rockchip/rk3576acp.yml -c "bitbake nodejs brotli c-ares"
kas shell kas/rockchip/rk3576acp.yml -c "bitbake package-index"
```

## Flash

1. Make the target board boot into rockusb mode.
2. Connect the target board to the host PC via USB.
3. Write the image to eMMC.

### rkdeveloptool

For OK3576:

```bash
rkdeveloptool db boot.bin
rkdeveloptool wl 0x0 core-image-base-ok3576.rootfs.wic
rkdeveloptool ul boot.bin
```

For RK3576ACP:

```bash
rkdeveloptool db boot.bin
rkdeveloptool wl 0x0 core-image-base-rk3576acp.rootfs.wic
rkdeveloptool ul boot.bin
```

### upgrade_tool

For OK3576:

```bash
upgrade_tool db loader.bin
upgrade_tool wl 0x0 core-image-base-ok3576.rootfs.wic
upgrade_tool rd
```

For RK3576ACP:

```bash
upgrade_tool db loader.bin
upgrade_tool wl 0x0 core-image-base-rk3576acp.rootfs.wic
upgrade_tool rd
```

## Useful U-Boot Commands

### Erase MMC

```bash
mmc erase 0 0x80000
```

### Switch Current MMC Device to eMMC

```bash
mmc dev 0
```

### Show Partitions

```bash
mmc part
```

### List Files

```bash
ext4ls mmc 0:9 /boot
```

### Load FIT Image to RAM

```bash
ext4load mmc 0:9 0x60000000 /boot/fitImage
```

### Boot FIT Image from RAM

```bash
bootm 0x60000000
```

### Manual Boot

For OK3576:

```bash
load mmc 0:9 0x80080000 /boot/Image
load mmc 0:9 0x88000000 /boot/rk3576-forlinx-ok3576.dtb
setenv bootargs "earlycon=uart8250,mmio32,0x2ad40000,1500000 console=ttyFIQ0,1500000,earlycon rw rootwait loglevel=7"
booti 0x80080000 - 0x88000000
```

For RK3576ACP:

```bash
load mmc 0:9 0x80080000 /boot/Image
load mmc 0:9 0x88000000 /boot/rk3576-picocom-rk3576acp.dtb
setenv bootargs "earlycon=uart8250,mmio32,0x2ad40000,1500000 console=ttyFIQ0,1500000,earlycon rw rootwait loglevel=7"
booti 0x80080000 - 0x88000000
```

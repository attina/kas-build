# LS1046A builds

## Debian root filesystem with the QorIQ BSP

Set `board` to `ls1046apscb`, `ls1046apscbc`, `ls1046apscbx5`,
`ls1046apxcp`, or `ls1046ardb`. Each Isar configuration builds a Debian
Trixie arm64 root filesystem. Debian provides the GPIO tools (`gpiod`
and its `libgpiod3` dependency), `lsb-release`, udev and NetworkManager.
The board package `ls1046a-net-rules` installs Freescale's DPAA and XFI2 udev
rules so network profiles can use names such as `fm1-mac6` with the QorIQ
kernel. Use `nmcli device status` to see the ports exposed by the selected DTB.

```sh
board=ls1046apscb
KAS_BUILD_DIR="$PWD/build-isar" kas-container --isar-privileged build "isar/nxp/$board.yml"
rootfs="$PWD/build-isar/tmp/deploy/images/$board/bsp-image-debian-trixie-$board.tar.gz"
```

Use the firmware and boot archive from a qualified BSP release for the same
board and boot medium. That release supplies the RCW, TF-A, U-Boot, FMan
firmware, kernel, DTBs and matching modules. Keep its kernel and DTB together
with any signed boot headers. Systems that enforce IMA appraisal also require a
root filesystem prepared for their signing policy.

On an already provisioned card, the root partition can be updated independently.
The default U-Boot scripts select partition 4 on the four Picocom boards and
partition 3 on the NXP RDB. Confirm `devpart_root` against the actual media
layout before writing. In the following example set `disk` to the destination
card and `boot_archive` to the boot tarball from the BSP release installed on
that card. The installer replaces the contents of the selected root partition.

```sh
rootpart=4                         # use 3 for the RDB default
sudo ./flex-installer -d "$disk" -R "$rootpart" -r "$rootfs"
```

Before the first boot, identify the root partition on the destination card. Set
`root_device` to the row whose `PARTN` matches `rootpart`.

```sh
lsblk -o PATH,PARTN,SIZE,LABEL,MOUNTPOINTS "$disk"
root_mount=$(mktemp -d)
sudo mount "$root_device" "$root_mount"
```

Copy the module tree from the **same boot archive as the kernel on the card**.

```sh
mountpoint -q "$root_mount" &&
    sudo tar -xzf "$boot_archive" -C "$root_mount/usr/lib" ./modules
```

Install any out-of-tree modules before generating the module index. For
applications that open `/dev/crypto`, the BSP supplies a kernel-release-specific
`kernel-module-cryptodev-*.deb`. Extract the module from that package on the
host (`driver_deb` is its path, `release` is the full kernel release directory
name from the boot archive). The PCIe PC802 driver, if used, also needs its
matching module and the BSP's `pc802.img` and `pc802.ssbl` files installed
under `/usr/lib/firmware/pico/`. Keep any additional board firmware requested
by the kernel under `/usr/lib/firmware/` at the path specified by the driver.

```sh
(
    set -e
    mountpoint -q "$root_mount"
    test -d "$root_mount/usr/lib/modules/$release/kernel"
    driver_stage=$(mktemp -d)
    dpkg-deb -x "$driver_deb" "$driver_stage"
    sudo install -Dm 0644 "$driver_stage/lib/modules/$release/updates/cryptodev.ko" \
        "$root_mount/usr/lib/modules/$release/updates/cryptodev.ko"
)
```

Index the modules and provision the root password for the serial console before
unmounting the card.

```sh
(
    set -e
    mountpoint -q "$root_mount"
    for modules in "$root_mount"/usr/lib/modules/*; do
        sudo depmod -b "$root_mount" "${modules##*/}"
    done
    sudo systemd-firstboot --root="$root_mount" --force --prompt-root-password
) && sudo umount "$root_mount"
```

After boot, load `cryptodev` with `modprobe cryptodev` if the application uses
`/dev/crypto`. Check the kernel ABI, device tree and APT.

```sh
uname -r
test -d "/lib/modules/$(uname -r)"
ip -brief link
tr -d '\0' </proc/device-tree/model
dpkg --print-architecture
apt update
```

## Yocto BSP build and legacy image

The existing `kas/nxp/*.yml` entries and commands below describe the Yocto
workflow. Boot artifacts built there can be paired with the Isar root filesystem.
The package feed examples in this section apply to the legacy Yocto image.

### Build Rootfs
```
kas build kas/nxp/ls1046apscb.yml
```
### Build Command for ls1046apscb
```
kas shell kas/nxp/ls1046apscb.yml -c "bitbake secure-boot-qoriq "
kas shell kas/nxp/ls1046apscb.yml -c "bitbake qoriq-composite-firmware"
kas shell kas/nxp/ls1046apscb.yml -c "bitbake generate-boottgz"
kas build kas/nxp/ls1046apscb.yml
clear && kas shell kas/nxp/ls1046apscb.yml -c "bitbake secure-boot-qoriq" && kas shell kas/nxp/ls1046apscb.yml -c "bitbake qoriq-composite-firmware" && kas shell kas/nxp/ls1046apscb.yml -c "bitbake generate-boottgz" && kas build kas/nxp/ls1046apscb.yml
```
### Build Command for ls1046apscbc
```
kas shell kas/nxp/ls1046apscbc.yml -c "bitbake secure-boot-qoriq"
kas shell kas/nxp/ls1046apscbc.yml -c "bitbake qoriq-composite-firmware"
kas shell kas/nxp/ls1046apscbc.yml -c "bitbake generate-boottgz"
kas build kas/nxp/ls1046apscbc.yml
clear && kas shell kas/nxp/ls1046apscbc.yml -c "bitbake secure-boot-qoriq" && kas shell kas/nxp/ls1046apscbc.yml -c "bitbake qoriq-composite-firmware" && kas shell kas/nxp/ls1046apscbc.yml -c "bitbake generate-boottgz" && kas build kas/nxp/ls1046apscbc.yml
```
### Build Command for ls1046apxcp
```
kas shell kas/nxp/ls1046apxcp.yml -c "bitbake secure-boot-qoriq"
kas shell kas/nxp/ls1046apxcp.yml -c "bitbake qoriq-composite-firmware"
kas shell kas/nxp/ls1046apxcp.yml -c "bitbake generate-boottgz"
kas build kas/nxp/ls1046apxcp.yml
clear && kas shell kas/nxp/ls1046apxcp.yml -c "bitbake secure-boot-qoriq" && kas shell kas/nxp/ls1046apxcp.yml -c "bitbake qoriq-composite-firmware" && kas shell kas/nxp/ls1046apxcp.yml -c "bitbake generate-boottgz" && kas build kas/nxp/ls1046apxcp.yml
```
### Build Command for ls1046apscbx5
```
kas shell kas/nxp/ls1046apscbx5.yml -c "bitbake secure-boot-qoriq"
kas shell kas/nxp/ls1046apscbx5.yml -c "bitbake qoriq-composite-firmware"
kas shell kas/nxp/ls1046apscbx5.yml -c "bitbake generate-boottgz"
kas build kas/nxp/ls1046apscbx5.yml
clear && kas shell kas/nxp/ls1046apscbx5.yml -c "bitbake secure-boot-qoriq" && kas shell kas/nxp/ls1046apscbx5.yml -c "bitbake qoriq-composite-firmware" && kas shell kas/nxp/ls1046apscbx5.yml -c "bitbake generate-boottgz" && kas build kas/nxp/ls1046apscbx5.yml
```
### Format SD card
```
./flex-installer -i pf -d /dev/sdc
```
### Install Images to SD Card
```
sudo ./flex-installer -f firmware_ls1046apscb_uboot_sdboot.img -b boot_ls1046apscb_lts_6.6.tgz -r pico-sdk-ls1046a-ls1046apscb.rootfs.tar.gz -d /dev/sdc
```
### Set Ethernet MAC Address in U-Boot
```
setenv ethaddr 9F:86:A2:50:6F:BF
```
### Boot FIT image from TFTP server
```
tftp 80000000 kernel-fsl-ls1046a-pscbc-sdk.itb
bootm 80000000#ls1046apscbc
```
### Set MAC Address in U-boot
```
setenv eth10addr 00:E0:0C:00:02:0a
setenv eth11addr 00:E0:0C:00:02:0b
setenv eth12addr 00:E0:0C:00:02:0c
setenv eth13addr 00:E0:0C:00:02:0d
setenv eth14addr 00:E0:0C:00:02:0e
setenv eth15addr 00:E0:0C:00:02:0f
setenv ethaddr 00:E0:0C:00:02:00
setenv eth1addr 00:E0:0C:00:02:01
setenv eth2addr 00:E0:0C:00:02:02
setenv eth3addr 00:E0:0C:00:02:03
setenv eth4addr 00:E0:0C:00:02:04
setenv eth5addr 00:E0:0C:00:02:05
setenv eth6addr 00:E0:0C:00:02:06
setenv eth7addr 00:E0:0C:00:02:07
setenv eth8addr 00:E0:0C:00:02:08
setenv eth9addr 00:E0:0C:00:02:09
```
### Enable Ethernet Device in /etc/network/interfaces
```
# for ls1046apacb
auto fm1-mac5
iface fm1-mac5 inet dhcp

# for ls1046apscbc
auto fm1-mac6
iface fm1-mac6 inet dhcp
```
### Patch for meta-qoriq layer
- patches/ls1046apscb-meta-qoriq.patch

### Install packages through dev netwrok
#### Update /etc/apt/sources.list file as the following
```
deb [trusted=yes] http://101.69.253.219:8000/ls1046apscbc/deb/all ./
deb [trusted=yes] http://101.69.253.219:8000/ls1046apscbc/deb/aarch64 ./
deb [trusted=yes] http://101.69.253.219:8000/ls1046apscbc/deb/aarch64-qoriq ./
deb [trusted=yes] http://101.69.253.219:8000/ls1046apscbc/deb/ls1046apscbc ./
```
#### Set the correct system time if haven't done so
```
date -s "2025-07-02 15:52:00"
```
#### Install the packages
```
apt update
apt install gdb
```
#### Use u-boot-tools access u-boot environment in kernel
create file /etc/fw_env.config with the following content
```
# Device name      Device offset    Env. size      Flash sector size
/dev/mmcblk0       0x500000         0x2000         0x2000
```

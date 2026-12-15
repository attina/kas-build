# Picocom KAS build environment

## Debian images for NXP and Rockchip

Use Isar to assemble the root filesystem from Debian 13 (Trixie) arm64 packages. Keep the board's bootloader, kernel, device tree, firmware and matching modules together as one BSP release. A userspace package update then needs only APT. A kernel or driver update needs a matching BSP release.

| Platform | Boards | Build and installation |
| --- | --- | --- |
| NXP LS1046A | `ls1046apscb`, `ls1046apscbc`, `ls1046apscbx5`, `ls1046apxcp`, `ls1046ardb` | [QorIQ boot archive and root partition](docs/LS1046A-README.md) |
| Rockchip RK3576 | `ok3576`, `rk3576acp` | [RK3576 BSP and Debian rootfs](docs/RK3576-README.md) |
| Rockchip RK3399 | `scb600`, `scb605` | [RK3399 BSP and Debian rootfs](docs/RK3399-README.md) |
| Picocom PC805 | `pc805` (development and release configurations) | [Yocto build for 32-bit RISC-V](docs/PC805-README.md). Debian Trixie publishes RISC-V binaries for `riscv64` only. |

On a Linux host with Docker and uv, run the following from the repository root. Cross-building on x86 requires arm64 binfmt support (e.g. `qemu-user-static` and `binfmt-support` on a Debian host). The kas package installs both `kas` and `kas-container`. If the tool directory is missing from your PATH, run `uv tool update-shell` and start a new shell.

```sh
uv tool install kas==5.5
KAS_BUILD_DIR="$PWD/build-isar" kas-container --isar-privileged build isar/nxp/ls1046apscb.yml
```

Select another board by changing the configuration to `isar/<platform>/<board>.yml`. Keep the Isar build directory separate from the Yocto `build/` directory. The Debian rootfs archive is at `build-isar/tmp/deploy/images/<board>/bsp-image-debian-trixie-<board>.tar.gz`. Use the relevant board guide above to combine it with the BSP. The `kas/nxp/` and `kas/rockchip/` configurations still build the original BSP and Yocto images, including the RK3399 OpenWrt variants.

Before the first boot, provision a serial console login on the **mounted target root filesystem**. For example, on a systemd host with the root partition mounted at `/mnt/target`, run the following to set its root password interactively.

```sh
mountpoint -q /mnt/target &&
    sudo systemd-firstboot --root=/mnt/target --force --prompt-root-password
```

On the running board, `dpkg --print-architecture` should report `arm64`. Use `apt update && apt install gdb` as root to install a public package. To ship a package in every image, add its Debian binary package name to `IMAGE_PREINSTALL` in [bsp-image.bb](layers/meta-isar-bsp/recipes-core/images/bsp-image.bb). The pinned Isar configuration supplies the Debian release, updates and security repositories. [Isar Trixie APT sources](https://github.com/ilbers/isar/blob/v1.2/meta/conf/distro/debian-trixie.list)

The push workflow checks each NXP and Rockchip Isar image's BitBake task graph. Use the **Build board image** workflow to build and download an image for a selected configuration.

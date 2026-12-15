DESCRIPTION = "U-Boot for Picocom RK3576ACP"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "GPL-2.0-or-later"

inherit u-boot

COMPATIBLE_MACHINE = "^(rk3576acp|ok3576)$"

SRCREV = "127a42c7257a6ffbbd1575ed1cbaa8f5408a44b3"
SRC_URI += " \
    git://source.denx.de/u-boot/u-boot.git;protocol=https;nobranch=1;destsuffix=${P} \
    file://0001-rk3576-expand-kernel-decompress-space.patch \
    file://0002-rockchip-add-loader-and-maskrom-reset-modes.patch \
    file://rk3576_defconfig \
    file://rockchip-enable-environment-mmc.cfg \
    file://fw_env.config \
"

S = "${WORKDIR}/${P}"

DEPENDS += "rockchip-rkbin-rk3576"
DEBIAN_BUILD_DEPENDS .= ", rockchip-rkbin-rk3576, \
    libssl-dev:native, libssl-dev:${DISTRO_ARCH}, \
    libgnutls28-dev:native, libgnutls28-dev:${DISTRO_ARCH}, \
    swig, python3-dev:native, python3-setuptools, python3-pyelftools"

U_BOOT_CONFIG = "rk3576_defconfig"
U_BOOT_BIN = "all"
U_BOOT_BIN_INSTALL = "idbloader.img u-boot.itb"
U_BOOT_EXTRA_BUILDARGS = "BL31=/usr/lib/rockchip-rkbin/bl31-rk3576.elf ROCKCHIP_TPL=/usr/lib/rockchip-rkbin/ddr-rk3576.bin"
U_BOOT_CONFIG_PACKAGE = "1"

do_prepare_build:prepend() {
    cp "${WORKDIR}/rk3576_defconfig" "${S}/configs/rk3576_defconfig"
    cat "${WORKDIR}/rockchip-enable-environment-mmc.cfg" >> "${S}/configs/rk3576_defconfig"
}

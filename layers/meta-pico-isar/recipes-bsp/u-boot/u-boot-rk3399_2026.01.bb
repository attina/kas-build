DESCRIPTION = "U-Boot for Rockchip RK3399 Picocom boards (scb600/scb605)"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "GPL-2.0-or-later"

inherit u-boot

COMPATIBLE_MACHINE = "^(scb600|scb605)$"

SRCREV = "127a42c7257a6ffbbd1575ed1cbaa8f5408a44b3"
SRC_URI += " \
    git://source.denx.de/u-boot/u-boot.git;protocol=https;nobranch=1;destsuffix=${P} \
    file://0002-rockchip-add-loader-and-maskrom-reset-modes.patch \
    file://rk3399-picocom-u-boot.dtsi \
    file://rk3399-picocom.dtsi \
    file://rockchip-enable-environment-mmc.cfg \
    file://fw_env.config \
"

SRC_URI:append:scb600 = " \
    file://picocom-scb600_defconfig \
    file://rk3399-picocom-scb600-u-boot.dtsi \
    file://rk3399-picocom-scb600.dts \
"

SRC_URI:append:scb605 = " \
    file://picocom-scb605_defconfig \
    file://rk3399-picocom-scb605-u-boot.dtsi \
    file://rk3399-picocom-scb605.dts \
"

S = "${WORKDIR}/${P}"

DEPENDS += "trusted-firmware-a-rk3399"
DEBIAN_BUILD_DEPENDS .= ", trusted-firmware-a-rk3399, \
    libssl-dev:native, libssl-dev:${DISTRO_ARCH}, \
    libgnutls28-dev:native, libgnutls28-dev:${DISTRO_ARCH}, \
    swig, python3-dev:native, python3-setuptools, python3-pyelftools"

U_BOOT_CONFIG:scb600 = "picocom-scb600_defconfig"
U_BOOT_CONFIG:scb605 = "picocom-scb605_defconfig"
U_BOOT_BIN = "all"
U_BOOT_BIN_INSTALL = "idbloader.img u-boot.itb"
U_BOOT_EXTRA_BUILDARGS = "BL31=/usr/lib/trusted-firmware-a/rk3399/bl31.elf"
U_BOOT_CONFIG_PACKAGE = "1"

do_prepare_build:prepend() {
    cp "${WORKDIR}/rk3399-picocom-u-boot.dtsi" "${S}/arch/arm/dts/"
    cp "${WORKDIR}/rk3399-picocom.dtsi" "${S}/dts/upstream/src/arm64/rockchip/"
    cp "${WORKDIR}/${U_BOOT_CONFIG}" "${S}/configs/${U_BOOT_CONFIG}"
    cat "${WORKDIR}/rockchip-enable-environment-mmc.cfg" >> "${S}/configs/${U_BOOT_CONFIG}"
    if [ "${MACHINE}" = "scb600" ]; then
        cp "${WORKDIR}/rk3399-picocom-scb600-u-boot.dtsi" "${S}/arch/arm/dts/"
        cp "${WORKDIR}/rk3399-picocom-scb600.dts" "${S}/dts/upstream/src/arm64/rockchip/"
    elif [ "${MACHINE}" = "scb605" ]; then
        cp "${WORKDIR}/rk3399-picocom-scb605-u-boot.dtsi" "${S}/arch/arm/dts/"
        cp "${WORKDIR}/rk3399-picocom-scb605.dts" "${S}/dts/upstream/src/arm64/rockchip/"
    fi
}

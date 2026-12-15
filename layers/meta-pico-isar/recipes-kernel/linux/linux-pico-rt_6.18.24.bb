DESCRIPTION = "Picocom Rockchip PREEMPT_RT Linux kernel"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"

inherit linux-kernel

COMPATIBLE_MACHINE = "^(rk3576acp|ok3576|scb600|scb605)$"

PV = "6.18.24"
KBRANCH = "v6.18/standard/preempt-rt/base"
SRCREV = "61009d487b66b56d967a7d05e9ef15a05be8ca66"

SRC_URI += " \
    git://git.yoctoproject.org/linux-yocto.git;protocol=https;branch=${KBRANCH};destsuffix=${P} \
    file://802-uio.patch \
    file://uio.cfg;apply=no \
    file://preempt-rt.cfg;apply=no \
"

SRC_URI:append:rk3576acp = " \
    file://0001-rk3576-enable-gmac-25m-refout.patch \
    file://rk3576-picocom-rk3576acp.dts \
    file://remove-non-rockchip-arch-arm64.cfg;apply=no \
    file://picocom-rk3576-hardware.cfg;apply=no \
"

SRC_URI:append:ok3576 = " \
    file://0001-rk3576-enable-gmac-25m-refout.patch \
    file://rk3576-forlinx-ok3576.dts \
    file://remove-non-rockchip-arch-arm64.cfg;apply=no \
    file://picocom-rk3576-hardware.cfg;apply=no \
"

SRC_URI:append:scb600 = " \
    file://rk3399-picocom.dtsi \
    file://rk3399-picocom-scb600.dts \
    file://picocom-rk3399-hardware.cfg;apply=no \
"

SRC_URI:append:scb605 = " \
    file://rk3399-picocom.dtsi \
    file://rk3399-picocom-scb605.dts \
    file://picocom-rk3399-hardware.cfg;apply=no \
"

S = "${WORKDIR}/${P}"

KERNEL_DEFCONFIG = "defconfig"
LINUX_VERSION_EXTENSION = "-yocto-preempt-rt"

KERNEL_CONFIG_FRAGMENTS:rk3576acp = " \
    remove-non-rockchip-arch-arm64.cfg \
    picocom-rk3576-hardware.cfg \
    uio.cfg \
    preempt-rt.cfg \
"
KERNEL_CONFIG_FRAGMENTS:ok3576 = "${KERNEL_CONFIG_FRAGMENTS:rk3576acp}"
KERNEL_CONFIG_FRAGMENTS:scb600 = " \
    picocom-rk3399-hardware.cfg \
    uio.cfg \
    preempt-rt.cfg \
"
KERNEL_CONFIG_FRAGMENTS:scb605 = "${KERNEL_CONFIG_FRAGMENTS:scb600}"

PICOCOM_DTS_FILES = ""
PICOCOM_DTS_FILES:rk3576acp = "rk3576-picocom-rk3576acp.dts"
PICOCOM_DTS_FILES:ok3576 = "rk3576-forlinx-ok3576.dts"
PICOCOM_DTS_FILES:scb600 = "rk3399-picocom.dtsi rk3399-picocom-scb600.dts"
PICOCOM_DTS_FILES:scb605 = "rk3399-picocom.dtsi rk3399-picocom-scb605.dts"

do_prepare_build:prepend() {
    for f in ${PICOCOM_DTS_FILES}; do
        cp "${WORKDIR}/${f}" "${S}/arch/arm64/boot/dts/rockchip/"
        case "${f}" in
            *.dts)
                dtb="${f%.dts}.dtb"
                if ! grep -q "${dtb}" "${S}/arch/arm64/boot/dts/rockchip/Makefile"; then
                    echo "dtb-\$(CONFIG_ARCH_ROCKCHIP) += ${dtb}" >> \
                        "${S}/arch/arm64/boot/dts/rockchip/Makefile"
                fi
                ;;
        esac
    done
}

DESCRIPTION = "Picocom RK3576ACP PREEMPT_RT Linux kernel"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"

inherit linux-kernel

COMPATIBLE_MACHINE = "^(rk3576acp)$"

PV = "6.18.24"
KBRANCH = "v6.18/standard/preempt-rt/base"
SRCREV = "61009d487b66b56d967a7d05e9ef15a05be8ca66"

SRC_URI += " \
    git://git.yoctoproject.org/linux-yocto.git;protocol=https;branch=${KBRANCH};destsuffix=${P} \
    file://0001-rk3576-enable-gmac-25m-refout.patch \
    file://802-uio.patch \
    file://rk3576-picocom-rk3576acp.dts \
    file://remove-non-rockchip-arch-arm64.cfg;apply=no \
    file://picocom-rk3576-hardware.cfg;apply=no \
    file://uio.cfg;apply=no \
    file://preempt-rt.cfg;apply=no \
"

S = "${WORKDIR}/${P}"

KERNEL_DEFCONFIG = "defconfig"
LINUX_VERSION_EXTENSION = "-yocto-preempt-rt"

KERNEL_CONFIG_FRAGMENTS = " \
    remove-non-rockchip-arch-arm64.cfg \
    picocom-rk3576-hardware.cfg \
    uio.cfg \
    preempt-rt.cfg \
"

do_prepare_build:prepend() {
    cp "${WORKDIR}/rk3576-picocom-rk3576acp.dts" "${S}/arch/arm64/boot/dts/rockchip/"
    if ! grep -q "rk3576-picocom-rk3576acp.dtb" "${S}/arch/arm64/boot/dts/rockchip/Makefile"; then
        echo 'dtb-$(CONFIG_ARCH_ROCKCHIP) += rk3576-picocom-rk3576acp.dtb' >> \
            "${S}/arch/arm64/boot/dts/rockchip/Makefile"
    fi
}

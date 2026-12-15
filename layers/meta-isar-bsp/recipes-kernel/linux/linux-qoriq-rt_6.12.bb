DESCRIPTION = "NXP QorIQ PREEMPT_RT Linux kernel for LS1046A"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"

inherit linux-kernel

COMPATIBLE_MACHINE = "^(ls1046a.*)$"

PV = "6.12.49"
LINUX_QORIQ_BRANCH ?= "lf-6.12.y"
SRCREV = "df24f9428e38740256a410b983003a478e72a7c0"

SRC_URI += " \
    git://github.com/nxp-qoriq/linux.git;protocol=https;branch=${LINUX_QORIQ_BRANCH};destsuffix=${P} \
"

S = "${WORKDIR}/${P}"

KERNEL_DEFCONFIG = "defconfig"
LINUX_VERSION_EXTENSION = "-qoriq-rt"
KERNEL_CONFIG_FRAGMENTS = "lsdk.config"

do_prepare_build:prepend() {
    if [ -f "${S}/arch/arm64/configs/lsdk.config" ]; then
        cp "${S}/arch/arm64/configs/lsdk.config" "${WORKDIR}/lsdk.config"
    elif [ -f "${S}/kernel/configs/lsdk.config" ]; then
        cp "${S}/kernel/configs/lsdk.config" "${WORKDIR}/lsdk.config"
    else
        touch "${WORKDIR}/lsdk.config"
    fi
}

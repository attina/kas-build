DESCRIPTION = "U-Boot for NXP QorIQ LS1046A"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "GPL-2.0-or-later"

inherit u-boot

COMPATIBLE_MACHINE = "^(ls1046a.*)$"

UBOOT_BRANCH ?= "lf_v2025.04"
SRCREV = "4ddbad60eff308a5b356fb9ab8734ac382ddd692"
SRC_URI += " \
    git://github.com/nxp-qoriq/u-boot.git;protocol=https;branch=${UBOOT_BRANCH};destsuffix=${P} \
    file://fw_env.config \
"

S = "${WORKDIR}/${P}"

DEBIAN_BUILD_DEPENDS .= ", \
    libssl-dev:native, libssl-dev:${DISTRO_ARCH}, \
    libgnutls28-dev:native, libgnutls28-dev:${DISTRO_ARCH}, \
    swig, python3-dev:native, python3-setuptools, python3-pyelftools"

U_BOOT_CONFIG:ls1046ardb = "ls1046ardb_tfa_defconfig"
U_BOOT_BIN = "u-boot.bin"
U_BOOT_BIN_INSTALL = "u-boot.bin"
U_BOOT_EXTRA_BUILDARGS = ""
U_BOOT_CONFIG_PACKAGE = "1"

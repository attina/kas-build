DESCRIPTION = "Trusted Firmware-A (BL31) for Rockchip RK3399"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"

inherit trusted-firmware-a

COMPATIBLE_MACHINE = "^(scb600|scb605)$"

SRC_URI += "https://github.com/ARM-software/arm-trusted-firmware/archive/v${PV}.tar.gz;downloadfilename=arm-trusted-firmware-${PV}.tar.gz"
SRC_URI[sha256sum] = "2e18b881ada9198173238cca80086c787b1fa3f698944bde1743142823fc511c"

S = "${WORKDIR}/arm-trusted-firmware-${PV}"

TF_A_NAME = "rk3399"
TF_A_PLATFORM = "rk3399"
TF_A_EXTRA_BUILDARGS = "bl31"
TF_A_BINARIES = "release/bl31/bl31.elf"
DEBIAN_BUILD_DEPENDS = "gcc-arm-none-eabi"

do_prepare_build:append() {
    sed -i "s/#define RK3399_BAUDRATE\s\+.*/#define RK3399_BAUDRATE 1500000/" \
        "${S}/plat/rockchip/rk3399/rk3399_def.h"
}

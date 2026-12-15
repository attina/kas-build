DESCRIPTION = "Rockchip Bluetooth UART utility from the RK3576ACP BSP"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "GPL-2.0-only"
COMPATIBLE_MACHINE = "^rk3576acp$"

inherit dpkg

SRC_URI = "git://github.com/attina/rkwifibt.git;protocol=https;branch=develop;subpath=tools/rk-hciattach;destsuffix=${P} \
           file://rules"
SRCREV = "2db7beca9637cc25f6bb6ce73a4d59cb0d0ffa68"
S = "${WORKDIR}/${P}"

DEBIAN_DEPENDS = "\${shlibs:Depends}, \${misc:Depends}"

do_prepare_build[cleandirs] += "${S}/debian"
do_prepare_build() {
    deb_debianize
}

DESCRIPTION = "NXP QorIQ Reset Configuration Word (RCW) for LS1046A"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "BSD-3-Clause"

inherit dpkg

COMPATIBLE_MACHINE = "^(ls1046a.*)$"

SRC_URI += " \
    git://github.com/nxp-qoriq/rcw;protocol=https;nobranch=1;destsuffix=${P} \
    file://debian/ \
"
SRCREV = "82fa0c6d03b00dc84b6a64ba91f42c35762dd903"

S = "${WORKDIR}/${P}"

RCW_FOLDER ?= "${MACHINE}"
DEBIAN_BUILD_DEPENDS = "gcc:native, python3:native"

TEMPLATE_FILES = "debian/control.tmpl debian/rules.tmpl"
TEMPLATE_VARS += " \
    DEBIAN_COMPAT \
    DEBIAN_STANDARDS_VERSION \
    DEBIAN_BUILD_DEPENDS \
    RCW_FOLDER \
"

do_prepare_build() {
    cp -r "${WORKDIR}/debian" "${S}/"
    deb_add_changelog
}

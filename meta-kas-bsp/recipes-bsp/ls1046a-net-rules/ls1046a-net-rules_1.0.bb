DESCRIPTION = "QorIQ DPAA Ethernet port names for LS1046A boards"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "MIT"
DEBIAN_DEPENDS = "udev"

inherit dpkg-raw

FREESCALE_SOURCE = "https://raw.githubusercontent.com/Freescale/meta-freescale/094980a51779009574426c6ac24cd9ab218cec4a"
FREESCALE_RULES = "${FREESCALE_SOURCE}/recipes-core/udev/udev-rules-qoriq"
SRC_URI = " \
    ${FREESCALE_RULES}/73-fsl-dpaa-persistent-networking.rules;name=dpaa \
    ${FREESCALE_RULES}/74-ls1046a-xfi2-networking.rules;name=xfi2 \
    ${FREESCALE_SOURCE}/COPYING.MIT;name=license;downloadfilename=ls1046a-rules-MIT \
"
SRC_URI[dpaa.sha256sum] = "0c93b6c675c9209608ce45b4164b9a1053b9f71f86b3fefe9cf1be60c014a24b"
SRC_URI[xfi2.sha256sum] = "d6d71526639a95043e10d219a8583584f6d77d973e7e2cad92a1b1765900ccbd"
SRC_URI[license.sha256sum] = "a3cf78761a26fb2c850aec855708e83f808617c0c9c4620db58f06cbd2ce4d36"

do_install() {
    install -d "${D}/usr/lib/udev/rules.d"
    install -m 0644 "${WORKDIR}/73-fsl-dpaa-persistent-networking.rules" \
        "${WORKDIR}/74-ls1046a-xfi2-networking.rules" "${D}/usr/lib/udev/rules.d/"
    install -Dm 0644 "${WORKDIR}/ls1046a-rules-MIT" "${D}/usr/share/doc/${PN}/copyright"
}

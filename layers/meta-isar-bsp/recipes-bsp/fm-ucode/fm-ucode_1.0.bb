DESCRIPTION = "NXP QorIQ FMan microcode binary for LS1046A"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "Proprietary"

inherit dpkg-raw

COMPATIBLE_MACHINE = "^(ls1046a.*)$"

SRC_URI = "git://github.com/NXP/qoriq-fm-ucode.git;nobranch=1;protocol=https;destsuffix=${P}"
SRCREV = "41d603a1ad78e0bb61365500828d9f484bf9bf10"

S = "${WORKDIR}/${P}"

FMAN_UCODE_BIN = "fsl_fman_ucode_ls1046_r1.0_106_4_18.bin"

do_install() {
    install -Dm 0644 "${S}/${FMAN_UCODE_BIN}" "${D}/usr/lib/fm-ucode/${FMAN_UCODE_BIN}"
    install -Dm 0644 "${S}/LICENSE" "${D}/usr/share/doc/${PN}/copyright"
}

do_deploy() {
    install -d "${DEPLOY_DIR_IMAGE}"
    install -m 0644 "${D}/usr/lib/fm-ucode/${FMAN_UCODE_BIN}" "${DEPLOY_DIR_IMAGE}/${FMAN_UCODE_BIN}"
}
addtask deploy after do_install before do_build

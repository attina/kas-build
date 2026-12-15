DESCRIPTION = "Rockchip RK3399 loader.bin (DDR init, usbplug, miniloader)"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "Proprietary"

inherit dpkg-raw

COMPATIBLE_MACHINE = "^(scb600|scb605)$"

RKBIN_REV = "74213af1e952c4683d2e35952507133b61394862"
RKBIN_BASE = "https://raw.githubusercontent.com/rockchip-linux/rkbin/${RKBIN_REV}"
RK3399_DDR_BIN = "rk3399_ddr_800MHz_v1.30.bin"
RK3399_USBPLUG_BIN = "rk3399_usbplug_v1.30.bin"
RK3399_MINILOADER_BIN = "rk3399_miniloader_v1.30.bin"

SRC_URI = " \
    ${RKBIN_BASE}/bin/rk33/${RK3399_DDR_BIN};name=ddr \
    ${RKBIN_BASE}/bin/rk33/${RK3399_USBPLUG_BIN};name=usbplug \
    ${RKBIN_BASE}/bin/rk33/${RK3399_MINILOADER_BIN};name=miniloader \
    ${RKBIN_BASE}/RKBOOT/RK3399MINIALL.ini;name=ini \
    ${RKBIN_BASE}/tools/boot_merger;name=merger \
    ${RKBIN_BASE}/LICENSE;name=license;downloadfilename=rkbin-LICENSE \
"
SRC_URI[ddr.sha256sum] = "2c74f7c0a2f7b1a49225fd0dca2fd88f574177e2b87dd4c526d569a94a9bcd92"
SRC_URI[usbplug.sha256sum] = "ac4babf95a79822936236a7c0f8ef4db16582e109a1c5e23c7ded62509cfdff5"
SRC_URI[miniloader.sha256sum] = "17b4dc35fc88f9c9648a5428c5b6453cdd6759f74e90e8dce25f0b22d2db1c03"
SRC_URI[ini.sha256sum] = "d710ad7c47d1db5f682f94a78ef0ab6121396251e1e870b83d45c3c763276d4f"
SRC_URI[merger.sha256sum] = "30c5ae87038b77117fa27fb4c39d697e835492386f96f9553f57f343cee9f4dc"
SRC_URI[license.sha256sum] = "d2765124a2c24d71aba3cbc6cdd6975a5a297821264eb6c26378a4c16cd16e92"

do_install() {
    tree="${WORKDIR}/rkbin-tree"
    rm -rf "${tree}"
    install -d "${tree}/bin/rk33" "${tree}/RKBOOT" "${tree}/tools"
    cp "${WORKDIR}/${RK3399_DDR_BIN}" "${tree}/bin/rk33/"
    cp "${WORKDIR}/${RK3399_USBPLUG_BIN}" "${tree}/bin/rk33/"
    cp "${WORKDIR}/${RK3399_MINILOADER_BIN}" "${tree}/bin/rk33/"
    cp "${WORKDIR}/RK3399MINIALL.ini" "${tree}/RKBOOT/"
    install -m 0755 "${WORKDIR}/boot_merger" "${tree}/tools/boot_merger"

    (cd "${tree}" && ./tools/boot_merger RKBOOT/RK3399MINIALL.ini)

    install -Dm 0644 "${tree}/rk3399_loader_"*.bin "${D}/usr/lib/rockchip-rkbin/loader.bin"
    install -Dm 0644 "${WORKDIR}/rkbin-LICENSE" "${D}/usr/share/doc/${PN}/copyright"
}

do_deploy() {
    install -d "${DEPLOY_DIR_IMAGE}"
    install -m 0644 "${D}/usr/lib/rockchip-rkbin/loader.bin" "${DEPLOY_DIR_IMAGE}/loader.bin"
}
addtask deploy after do_install before do_build

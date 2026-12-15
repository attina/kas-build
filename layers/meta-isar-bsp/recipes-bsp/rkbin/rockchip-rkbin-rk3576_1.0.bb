DESCRIPTION = "Rockchip RK3576 DDR init, TF-A BL31, and loader.bin"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "Proprietary"

inherit dpkg-raw

COMPATIBLE_MACHINE = "^(rk3576acp|ok3576)$"

RKBIN_REV = "74213af1e952c4683d2e35952507133b61394862"
RKBIN_BASE = "https://raw.githubusercontent.com/rockchip-linux/rkbin/${RKBIN_REV}"
RK3576_DDR_BIN = "rk3576_ddr_lp4_2112MHz_lp5_2736MHz_v1.09.bin"
RK3576_BL31_ELF = "rk3576_bl31_v1.20.elf"
RK3576_USBPLUG_BIN = "rk3576_usbplug_v1.04.bin"
RK3576_BOOST_BIN = "rk3576_boost_v1.03.bin"
RK3576_SPL_BIN = "rk3576_spl_v1.08.bin"

SRC_URI = " \
    ${RKBIN_BASE}/bin/rk35/${RK3576_DDR_BIN};name=ddr \
    ${RKBIN_BASE}/bin/rk35/${RK3576_BL31_ELF};name=bl31 \
    ${RKBIN_BASE}/bin/rk35/${RK3576_USBPLUG_BIN};name=usbplug \
    ${RKBIN_BASE}/bin/rk35/${RK3576_BOOST_BIN};name=boost \
    ${RKBIN_BASE}/bin/rk35/${RK3576_SPL_BIN};name=spl \
    ${RKBIN_BASE}/RKBOOT/RK3576MINIALL.ini;name=ini \
    ${RKBIN_BASE}/tools/boot_merger;name=merger \
    ${RKBIN_BASE}/LICENSE;name=license;downloadfilename=rkbin-LICENSE \
"
SRC_URI[ddr.sha256sum] = "79bdf7eb259274eec83ea2f6330214b0c0035255bc5563746871f6f8ce7cf089"
SRC_URI[bl31.sha256sum] = "34f875f6cc4fd2a633e08dcbe9f4f031ddf95a1bf6d5eaeb7621ac750d997cac"
SRC_URI[usbplug.sha256sum] = "77238d47f10e84844d95707024b8171fc9f198e19ad6500f5e8a5810ca6c680b"
SRC_URI[boost.sha256sum] = "ca525f15e54fabd1c84ce40450a01ecd666db408e1cbf1902d62415d91826915"
SRC_URI[spl.sha256sum] = "aa79639fa94d71a2a152525bb57d90080c79819a27a004e9ab125f8a0ced8323"
SRC_URI[ini.sha256sum] = "31fb5dee242885c6b2fab1c63050cf787c3c361647c6c20d61df7592e42be30e"
SRC_URI[merger.sha256sum] = "30c5ae87038b77117fa27fb4c39d697e835492386f96f9553f57f343cee9f4dc"
SRC_URI[license.sha256sum] = "d2765124a2c24d71aba3cbc6cdd6975a5a297821264eb6c26378a4c16cd16e92"

do_install() {
    tree="${WORKDIR}/rkbin-tree"
    rm -rf "${tree}"
    install -d "${tree}/bin/rk35" "${tree}/RKBOOT" "${tree}/tools"
    cp "${WORKDIR}/${RK3576_DDR_BIN}" "${tree}/bin/rk35/"
    cp "${WORKDIR}/${RK3576_USBPLUG_BIN}" "${tree}/bin/rk35/"
    cp "${WORKDIR}/${RK3576_BOOST_BIN}" "${tree}/bin/rk35/"
    cp "${WORKDIR}/${RK3576_SPL_BIN}" "${tree}/bin/rk35/"
    cp "${WORKDIR}/RK3576MINIALL.ini" "${tree}/RKBOOT/"
    install -m 0755 "${WORKDIR}/boot_merger" "${tree}/tools/boot_merger"

    (cd "${tree}" && ./tools/boot_merger RKBOOT/RK3576MINIALL.ini)

    install -Dm 0644 "${WORKDIR}/${RK3576_DDR_BIN}" "${D}/usr/lib/rockchip-rkbin/ddr-rk3576.bin"
    install -Dm 0644 "${WORKDIR}/${RK3576_BL31_ELF}" "${D}/usr/lib/rockchip-rkbin/bl31-rk3576.elf"
    install -Dm 0644 "${tree}/rk3576_spl_loader_"*.bin "${D}/usr/lib/rockchip-rkbin/loader.bin"
    install -Dm 0644 "${WORKDIR}/rkbin-LICENSE" "${D}/usr/share/doc/${PN}/copyright"
}

do_deploy() {
    install -d "${DEPLOY_DIR_IMAGE}"
    install -m 0644 "${D}/usr/lib/rockchip-rkbin/loader.bin" "${DEPLOY_DIR_IMAGE}/loader.bin"
}
addtask deploy after do_install before do_build

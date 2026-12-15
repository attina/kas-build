DESCRIPTION = "Rockchip AP6256 WiFi/Bluetooth firmware files from rkwifibt"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "Proprietary"

inherit dpkg-raw

COMPATIBLE_MACHINE = "^(rk3576acp)$"

SRCREV = "2db7beca9637cc25f6bb6ce73a4d59cb0d0ffa68"
SRC_URI = "git://github.com/attina/rkwifibt.git;protocol=https;branch=develop;subpath=firmware/broadcom/AP6256;destsuffix=ap6256"

do_install() {
    src="${WORKDIR}/ap6256"
    install -d "${D}/usr/lib/firmware/brcm"
    install -m 0644 "${src}/wifi/fw_bcm43456c5_ag.bin" \
        "${D}/usr/lib/firmware/brcm/brcmfmac43456-sdio.bin"
    install -m 0644 "${src}/wifi/nvram_ap6256.txt" \
        "${D}/usr/lib/firmware/brcm/brcmfmac43456-sdio.txt"
    install -m 0644 "${src}/wifi/brcmfmac43456-sdio.clm_blob" \
        "${D}/usr/lib/firmware/brcm/brcmfmac43456-sdio.clm_blob"
    install -m 0644 "${src}/bt/BCM4345C5.hcd" \
        "${D}/usr/lib/firmware/brcm/BCM4345C5.hcd"

    ln -sf brcmfmac43456-sdio.bin "${D}/usr/lib/firmware/brcm/brcmfmac43456-sdio.picocom,rk3576acp.bin"
    ln -sf brcmfmac43456-sdio.txt "${D}/usr/lib/firmware/brcm/brcmfmac43456-sdio.picocom,rk3576acp.txt"
    ln -sf brcmfmac43456-sdio.clm_blob "${D}/usr/lib/firmware/brcm/brcmfmac43456-sdio.picocom,rk3576acp.clm_blob"
    ln -sf brcmfmac43456-sdio.bin "${D}/usr/lib/firmware/brcm/fw_bcm43456c5_ag.bin"
    ln -sf brcmfmac43456-sdio.clm_blob "${D}/usr/lib/firmware/brcm/clm_bcm43456c5_ag.blob"
}

do_prepare_build:append() {
    printf '\noverride_dh_auto_configure:\noverride_dh_auto_build:\n' >> "${S}/debian/rules"
}

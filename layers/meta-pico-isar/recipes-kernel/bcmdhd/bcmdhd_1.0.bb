DESCRIPTION = "Broadcom BCMDHD SDIO driver for AP6256"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "GPL-2.0-only"

KERNEL_NAME = "pico-rt"

inherit linux-module

COMPATIBLE_MACHINE = "^(rk3576acp)$"

SRCREV = "f2e8c4e33515370ea8ebb1260cb82b7ae7a0ab2e"
SRC_URI += " \
    git://github.com/attina/broadcom-bcmdhd.git;protocol=https;branch=users/gavin/kernel-6.18;destsuffix=${P} \
    file://config.txt \
    file://wifi-mac.conf \
"

S = "${WORKDIR}/${P}"

DEBIAN_DEPENDS = "${KERNEL_IMAGE_PKG}, rkwifibt-firmware"
AUTOLOAD = "bcmdhd"

BCMDHD_MAKE_OPTS = " \
    KBUILD_ABS_SRCTREE=0 \
    CONFIG_BCMDHD=m \
    CONFIG_BCMDHD_SDIO=y \
    CONFIG_BCMDHD_OOB=y \
    CONFIG_DHD_USE_STATIC_BUF=y \
    CONFIG_BCMDHD_STATIC_BUF_IN_DHD=y \
    CONFIG_MACH_PLATFORM=y \
    CONFIG_BCMDHD_DTS=y \
    CONFIG_CFG80211=y \
    CONFIG_MMC=y \
"

do_prepare_build:append() {
    sed -i "s|M=\${MODULE_DIR}|M=\${MODULE_DIR} ${BCMDHD_MAKE_OPTS}|g" "${S}/debian/rules"

    install -d "${S}/debian-extra"
    cp "${WORKDIR}/config.txt" "${S}/debian-extra/bcmdhd-ap6256-config.txt"
    cp "${WORKDIR}/wifi-mac.conf" "${S}/debian-extra/wifi-mac.conf"
    printf '%s\n' bcmdhd > "${S}/debian-extra/bcmdhd.conf"
    cat > "${S}/debian-extra/bcmdhd-ap6256.conf" <<'EOF'
blacklist brcmfmac
blacklist brcmutil
options bcmdhd firmware_path=/lib/firmware/brcm/brcmfmac43456-sdio.picocom,rk3576acp.bin nvram_path=/lib/firmware/brcm/brcmfmac43456-sdio.picocom,rk3576acp.txt clm_path=/lib/firmware/brcm/brcmfmac43456-sdio.picocom,rk3576acp.clm_blob config_path=/etc/bcmdhd-ap6256-config.txt
EOF

    cat > "${S}/debian/${BPN}.install" <<'EOF'
debian-extra/bcmdhd-ap6256-config.txt etc
debian-extra/bcmdhd-ap6256.conf etc/modprobe.d
debian-extra/bcmdhd.conf etc/modules-load.d
debian-extra/wifi-mac.conf etc/NetworkManager/conf.d
EOF
}

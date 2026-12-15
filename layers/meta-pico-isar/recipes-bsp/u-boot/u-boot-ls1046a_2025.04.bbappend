FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://0001-picocom-ls1046a-series-board-driver.patch \
"

SRC_URI:append:ls1046apscb = " \
    file://fsl-ls1046a-pscb.dts \
    file://ls1046apscb_tfa_defconfig \
"
SRC_URI:append:ls1046apscbc = " \
    file://fsl-ls1046a-pscbc.dts \
    file://ls1046apscbc_tfa_defconfig \
"
SRC_URI:append:ls1046apscbx5 = " \
    file://fsl-ls1046a-pscbx5.dts \
    file://ls1046apscbx5_tfa_defconfig \
"
SRC_URI:append:ls1046apxcp = " \
    file://fsl-ls1046a-pxcp.dts \
    file://ls1046apxcp_tfa_defconfig \
"

U_BOOT_CONFIG:ls1046apscb = "ls1046apscb_tfa_defconfig"
U_BOOT_CONFIG:ls1046apscbc = "ls1046apscbc_tfa_defconfig"
U_BOOT_CONFIG:ls1046apscbx5 = "ls1046apscbx5_tfa_defconfig"
U_BOOT_CONFIG:ls1046apxcp = "ls1046apxcp_tfa_defconfig"

PICO_UBOOT_DTS = ""
PICO_UBOOT_DTS:ls1046apscb = "fsl-ls1046a-pscb.dts"
PICO_UBOOT_DTS:ls1046apscbc = "fsl-ls1046a-pscbc.dts"
PICO_UBOOT_DTS:ls1046apscbx5 = "fsl-ls1046a-pscbx5.dts"
PICO_UBOOT_DTS:ls1046apxcp = "fsl-ls1046a-pxcp.dts"

do_prepare_build:prepend() {
    if [ -n "${PICO_UBOOT_DTS}" ]; then
        cp "${WORKDIR}/${PICO_UBOOT_DTS}" "${S}/arch/arm/dts/"
        dtb="${PICO_UBOOT_DTS%.dts}.dtb"
        if ! grep -q "${dtb}" "${S}/arch/arm/dts/Makefile"; then
            sed -i "3i\\dtb-\$(CONFIG_FSL_LSCH2) += ${dtb}" "${S}/arch/arm/dts/Makefile"
        fi
        cp "${WORKDIR}/${U_BOOT_CONFIG}" "${S}/configs/${U_BOOT_CONFIG}"
    fi
}

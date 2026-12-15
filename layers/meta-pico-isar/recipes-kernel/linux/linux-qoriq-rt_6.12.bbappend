FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://patch-6.12.28-rt10.patch \
    file://0001-sdk-fman-map-1000basex-to-sgmii-basex.patch \
    file://ls1046apscb.cfg;apply=no \
"

SRC_URI:append:ls1046apscb = " \
    file://fsl-ls1046a-pscb.dts \
    file://fsl-ls1046a-pscb-sdk.dts \
    file://fsl-ls1046a-pscb-usdpaa.dts \
    file://fsl-ls1046a-pscb_mac9.dts \
    file://fsl-ls1046a-pscb-sdk_mac9.dts \
    file://fsl-ls1046a-pscb-usdpaa_mac9.dts \
"
SRC_URI:append:ls1046apscbc = " \
    file://fsl-ls1046a-pscbc.dts \
    file://fsl-ls1046a-pscbc-sdk.dts \
    file://fsl-ls1046a-pscbc-usdpaa.dts \
    file://fsl-ls1046a-pscbc-puyu2.dts \
    file://fsl-ls1046a-pscbc-puyu2-sdk.dts \
    file://fsl-ls1046a-pscbc-puyu2-usdpaa.dts \
"
SRC_URI:append:ls1046apscbx5 = " \
    file://fsl-ls1046a-pscbx5.dts \
    file://fsl-ls1046a-pscbx5-sdk.dts \
    file://fsl-ls1046a-pscbx5-usdpaa.dts \
"
SRC_URI:append:ls1046apxcp = " \
    file://fsl-ls1046a-pxcp.dts \
    file://fsl-ls1046a-pxcp-sdk.dts \
    file://fsl-ls1046a-pxcp-usdpaa.dts \
    file://fsl-ls1046a-pxcp-cscn.dts \
    file://fsl-ls1046a-pxcp-cscn-sdk.dts \
    file://fsl-ls1046a-pxcp-cscn-usdpaa.dts \
    file://fsl-ls1046a-pxcp-xwyy-sdk.dts \
"

KERNEL_CONFIG_FRAGMENTS += "ls1046apscb.cfg"

PICO_QORIQ_DTS = ""
PICO_QORIQ_DTS:ls1046apscb = "fsl-ls1046a-pscb.dts fsl-ls1046a-pscb-sdk.dts fsl-ls1046a-pscb-usdpaa.dts fsl-ls1046a-pscb_mac9.dts fsl-ls1046a-pscb-sdk_mac9.dts fsl-ls1046a-pscb-usdpaa_mac9.dts"
PICO_QORIQ_DTS:ls1046apscbc = "fsl-ls1046a-pscbc.dts fsl-ls1046a-pscbc-sdk.dts fsl-ls1046a-pscbc-usdpaa.dts fsl-ls1046a-pscbc-puyu2.dts fsl-ls1046a-pscbc-puyu2-sdk.dts fsl-ls1046a-pscbc-puyu2-usdpaa.dts"
PICO_QORIQ_DTS:ls1046apscbx5 = "fsl-ls1046a-pscbx5.dts fsl-ls1046a-pscbx5-sdk.dts fsl-ls1046a-pscbx5-usdpaa.dts"
PICO_QORIQ_DTS:ls1046apxcp = "fsl-ls1046a-pxcp.dts fsl-ls1046a-pxcp-sdk.dts fsl-ls1046a-pxcp-usdpaa.dts fsl-ls1046a-pxcp-cscn.dts fsl-ls1046a-pxcp-cscn-sdk.dts fsl-ls1046a-pxcp-cscn-usdpaa.dts fsl-ls1046a-pxcp-xwyy-sdk.dts"

do_prepare_build:prepend() {
    for f in ${PICO_QORIQ_DTS}; do
        cp "${WORKDIR}/${f}" "${S}/arch/arm64/boot/dts/freescale/"
        dtb="${f%.dts}.dtb"
        if ! grep -q "${dtb}" "${S}/arch/arm64/boot/dts/freescale/Makefile"; then
            echo "dtb-\$(CONFIG_ARCH_LAYERSCAPE) += ${dtb}" >> \
                "${S}/arch/arm64/boot/dts/freescale/Makefile"
        fi
    done
}

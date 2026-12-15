FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://0001-picocom-rcw-for-ls1046apscb-and-ls1012aprs314.patch \
    file://0002-ls1046apscbc-add-rcw-configure.patch \
    file://0003-ls1046apxcp-add-rcw-configure.patch \
    file://0004-ls1046apscbx5-add-rcw-configure.patch \
    file://0005-ls1046apscbc-add-1800MHz-rcw-configure.patch \
"

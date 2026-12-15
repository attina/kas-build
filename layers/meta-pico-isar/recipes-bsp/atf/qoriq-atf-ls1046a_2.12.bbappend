FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://0001-picocom-ls1046apscb-patch-for-atf-2.8.patch \
    file://0002-ls1046apscbc-add-board-init-code.patch \
    file://0003-ls1046apxcp-add-board-init-code.patch \
    file://0004-ls1046apscbx5-add-board-init-code.patch \
    file://0005-create-pbl-remove-unused-file-size.patch \
"

RCWQSPI:ls1046apscb = "NN_FNSNPPPP_1133_8888/rcw_1600_qspiboot"
RCWSD:ls1046apscb = "NN_FNSNPPPP_1133_8888/rcw_1600_sdboot"

RCWQSPI:ls1046apscbc = "NN_FNSNPPPP_3333_8888/rcw_1800_qspiboot"
RCWSD:ls1046apscbc = "NN_FNSNPPPP_3333_8888/rcw_1800_sdboot"
RCWEMMC:ls1046apscbc = "NN_FNSNPPPP_3333_8888/rcw_1800_emmcboot"

RCWQSPI:ls1046apscbx5 = "NN_FNSNPPPP_1133_8888/rcw_1600_qspiboot"
RCWSD:ls1046apscbx5 = "NN_FNSNPPPP_1133_8888/rcw_1600_sdboot"
RCWEMMC:ls1046apscbx5 = "NN_FNSNPPPP_1133_8888/rcw_1600_emmcboot"

RCWQSPI:ls1046apxcp = "NN_FNSNPPPP_3333_5577/rcw_1600_qspiboot"
RCWSD:ls1046apxcp = "NN_FNSNPPPP_3333_5577/rcw_1600_sdboot"
RCWEMMC:ls1046apxcp = "NN_FNSNPPPP_3333_5577/rcw_1600_emmcboot"

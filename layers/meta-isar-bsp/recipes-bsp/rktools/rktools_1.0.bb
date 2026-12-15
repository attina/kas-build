DESCRIPTION = "Rockchip flashing utilities and flash.sh"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "Proprietary"

inherit dpkg-raw

SRC_URI = " \
    file://flash.sh \
    file://rkdeveloptool \
    file://upgrade_tool \
"

do_install() {
    # Host flashing tools are deployed to DEPLOY_DIR_IMAGE, not target rootfs.
    :
}

do_deploy() {
    install -d "${DEPLOY_DIR_IMAGE}"
    install -m 0755 "${WORKDIR}/flash.sh" "${DEPLOY_DIR_IMAGE}/flash.sh"
    install -m 0755 "${WORKDIR}/rkdeveloptool" "${DEPLOY_DIR_IMAGE}/rkdeveloptool"
    install -m 0755 "${WORKDIR}/upgrade_tool" "${DEPLOY_DIR_IMAGE}/upgrade_tool"
}
addtask deploy after do_install before do_build

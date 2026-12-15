DESCRIPTION = "NXP QorIQ ARM Trusted Firmware (BL2 PBL + FIP) for LS1046A"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "BSD-3-Clause"

inherit dpkg

COMPATIBLE_MACHINE = "^(ls1046a.*)$"

ATF_BRANCH ?= "lf_v2.12"
SRCREV = "a266ff458c2526a6474036a5c6648be6fdc54fe3"
SRC_URI += " \
    git://github.com/nxp-qoriq/atf.git;protocol=https;branch=${ATF_BRANCH};destsuffix=${P} \
    file://debian/ \
"

S = "${WORKDIR}/${P}"

DEPENDS += "rcw-ls1046a u-boot-${MACHINE}"
DEBIAN_BUILD_DEPENDS = " \
    rcw-ls1046a, \
    u-boot-${MACHINE}, \
    bc, \
    bison, \
    flex, \
    libssl-dev:native, \
    u-boot-tools, \
    device-tree-compiler, \
"

ATF_PLATFORM ?= "${MACHINE}"
RCW_FOLDER ?= "${MACHINE}"
RCWQSPI ?= "RR_FFSSPPPH_1133_5559/rcw_1800_qspiboot"
RCWSD ?= "RR_FFSSPPPH_1133_5559/rcw_1800_sdboot"
RCWEMMC ?= ""

ATF_BOOT_TARGETS = "\
    qspi:/usr/lib/rcw/${RCW_FOLDER}/${RCWQSPI}.bin \
    sd:/usr/lib/rcw/${RCW_FOLDER}/${RCWSD}.bin \
    ${@'emmc:/usr/lib/rcw/' + d.getVar('RCW_FOLDER') + '/' + d.getVar('RCWEMMC') + '.bin' if d.getVar('RCWEMMC') else ''} \
"

TEMPLATE_FILES = "debian/control.tmpl debian/rules.tmpl"
TEMPLATE_VARS += " \
    DEBIAN_COMPAT \
    DEBIAN_STANDARDS_VERSION \
    DEBIAN_BUILD_DEPENDS \
    MACHINE \
    ATF_PLATFORM \
    ATF_BOOT_TARGETS \
"

do_prepare_build() {
    cp -r "${WORKDIR}/debian" "${S}/"
    deb_add_changelog
}

do_deploy() {
    install -d "${DEPLOY_DIR_IMAGE}"
    tmpdir="${WORKDIR}/deploy-extract"
    rm -rf "${tmpdir}"
    mkdir -p "${tmpdir}"
    dpkg-deb -x "${WORKDIR}/deploy/qoriq-atf-ls1046a_"*.deb "${tmpdir}"
    install -m 0644 "${tmpdir}/usr/lib/qoriq-atf/${MACHINE}/"* "${DEPLOY_DIR_IMAGE}/"
}
addtask deploy after do_dpkg_build before do_build

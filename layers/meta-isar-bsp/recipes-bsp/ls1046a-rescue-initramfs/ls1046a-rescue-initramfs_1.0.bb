DESCRIPTION = "Initramfs hooks and rescue shell for LS1046A QSPI FIT .itb boot"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "MIT"

inherit dpkg-raw

COMPATIBLE_MACHINE = "^(ls1046a.*)$"

SRC_URI = " \
    file://ls1046a-rescue.hook \
    file://ls1046a-rescue.premount \
"

do_install() {
    install -Dm 0755 "${WORKDIR}/ls1046a-rescue.hook" \
        "${D}/etc/initramfs-tools/hooks/ls1046a-rescue"
    install -Dm 0755 "${WORKDIR}/ls1046a-rescue.premount" \
        "${D}/etc/initramfs-tools/scripts/init-premount/ls1046a-rescue"
}

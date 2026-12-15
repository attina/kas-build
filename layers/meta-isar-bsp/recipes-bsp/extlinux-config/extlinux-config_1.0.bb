DESCRIPTION = "Generate /boot/extlinux/extlinux.conf on kernel install"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "MIT"

inherit dpkg-raw

SRC_URI = "file://zz-extlinux"

DEBIAN_DEPENDS = "linux-base"

EXTLINUX_FDT ?= "${KERNEL_DEVICETREE}"
EXTLINUX_APPEND ?= "earlycon console=tty1 console=${MACHINE_SERIAL},${BAUDRATE_TTY}n8 root=PARTLABEL=rootfsA rw rootwait audit=0"

do_install() {
    install -Dm 0755 "${WORKDIR}/zz-extlinux" "${D}/etc/kernel/postinst.d/zz-extlinux"
    install -d "${D}/etc/default"
    cat > "${D}/etc/default/extlinux-config" <<EOF
EXTLINUX_TIMEOUT=10
EXTLINUX_LABEL="${MACHINE}"
EXTLINUX_FDT="${EXTLINUX_FDT}"
EXTLINUX_APPEND="${EXTLINUX_APPEND}"
EOF
}

do_prepare_build:append() {
    cat > "${S}/debian/postinst" <<'EOF'
#!/bin/sh
set -e
if [ "$1" = "configure" ]; then
    /etc/kernel/postinst.d/zz-extlinux || true
fi
EOF
    chmod 0755 "${S}/debian/postinst"
}

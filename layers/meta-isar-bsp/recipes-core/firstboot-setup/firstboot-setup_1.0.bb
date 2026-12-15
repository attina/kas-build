DESCRIPTION = "Interactive first-boot setup for hostname, root password, and first user"
MAINTAINER = "Gavin Gao <attinagaoxu@gmail.com>"
LICENSE = "MIT"

inherit dpkg-raw

SRC_URI = " \
    file://firstboot-setup \
    file://firstboot-setup.service \
"

DEBIAN_DEPENDS = "adduser, passwd, systemd"

do_install() {
    install -Dm 0755 "${WORKDIR}/firstboot-setup" "${D}/usr/sbin/firstboot-setup"
    install -Dm 0644 "${WORKDIR}/firstboot-setup.service" "${D}/usr/lib/systemd/system/firstboot-setup.service"
    install -d "${D}/etc/systemd/system/multi-user.target.wants"
    ln -sf /usr/lib/systemd/system/firstboot-setup.service \
        "${D}/etc/systemd/system/multi-user.target.wants/firstboot-setup.service"
}

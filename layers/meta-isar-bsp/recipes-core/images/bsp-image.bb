DESCRIPTION = "Debian root filesystem for boards with a vendor BSP"
LICENSE = "MIT"

IMAGE_FSTYPES ?= "tar.gz"

inherit image

# Debian supplies the binaries. Isar regenerates SSH host keys on first boot.
IMAGE_PREINSTALL += "apt ca-certificates iproute2 kmod network-manager sudo"
IMAGE_INSTALL += "firstboot-setup sshd-regen-keys"

do_deploy[depends] += "${@'rockchip-rkbin-rk3576:do_deploy' if 'rk3576' in d.getVar('MACHINE') else ''}"
do_deploy[depends] += "${@'rktools:do_deploy' if any(m in d.getVar('MACHINE') for m in ('rk3576', 'ok3576', 'scb600', 'scb605')) else ''}"

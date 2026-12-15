DESCRIPTION = "Debian root filesystem for boards with a vendor BSP"
LICENSE = "MIT"

IMAGE_FSTYPES ?= "tar.gz"

inherit image

# Debian supplies the binaries. Isar regenerates SSH host keys on first boot.
IMAGE_PREINSTALL += "apt ca-certificates iproute2 kmod network-manager"
IMAGE_INSTALL += "sshd-regen-keys"

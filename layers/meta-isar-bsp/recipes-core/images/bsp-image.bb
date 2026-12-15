DESCRIPTION = "Debian root filesystem for boards with a vendor BSP"
LICENSE = "MIT"

IMAGE_FSTYPES ?= "tar.gz"

inherit image

# Debian supplies the binaries. Isar regenerates SSH host keys on first boot.
IMAGE_PREINSTALL += "apt ca-certificates iproute2 kmod network-manager sudo"
IMAGE_INSTALL += "firstboot-setup sshd-regen-keys"

RKBIN_DEPLOY_DEP = ""
RKBIN_DEPLOY_DEP:rk3576acp = "rockchip-rkbin-rk3576:do_deploy rktools:do_deploy"
RKBIN_DEPLOY_DEP:ok3576 = "rockchip-rkbin-rk3576:do_deploy rktools:do_deploy"
RKBIN_DEPLOY_DEP:scb600 = "rockchip-rkbin-rk3399:do_deploy rktools:do_deploy"
RKBIN_DEPLOY_DEP:scb605 = "rockchip-rkbin-rk3399:do_deploy rktools:do_deploy"
RKBIN_DEPLOY_DEP:ls1046ardb = "qoriq-atf-ls1046a:do_deploy fm-ucode:do_deploy"
RKBIN_DEPLOY_DEP:ls1046apscb = "qoriq-atf-ls1046a:do_deploy fm-ucode:do_deploy"
RKBIN_DEPLOY_DEP:ls1046apscbc = "qoriq-atf-ls1046a:do_deploy fm-ucode:do_deploy"
RKBIN_DEPLOY_DEP:ls1046apscbx5 = "qoriq-atf-ls1046a:do_deploy fm-ucode:do_deploy"
RKBIN_DEPLOY_DEP:ls1046apxcp = "qoriq-atf-ls1046a:do_deploy fm-ucode:do_deploy"

do_deploy[depends] += "${RKBIN_DEPLOY_DEP}"

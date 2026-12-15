# The board BSP supplies U-Boot, the FIT (kernel and DTB) and matching modules.
DISTRO_ARCH = "arm64"
KERNEL_NAME = ""
BAUDRATE_TTY = "1500000"
IMAGE_PREINSTALL += "e2fsprogs nftables parted"
IMAGE_INSTALL += "expand-on-first-boot extlinux-config u-boot-${MACHINE}-config"
IMAGER_INSTALL += "u-boot-${MACHINE}"
IMAGER_BUILD_DEPS += "u-boot-${MACHINE}"

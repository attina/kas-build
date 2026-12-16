DISTRO_ARCH = "arm64"
KERNEL_NAME = "qoriq-rt"
MACHINE_SERIAL = "ttyS0"
BAUDRATE_TTY = "115200"

IMAGE_FSTYPES ?= "tar.gz wic"
WKS_FILE = "ls1046a-isar.wks"

EXTLINUX_APPEND = "earlycon=uart8250,mmio,0x21c0500 console=ttyS0,115200 root=/dev/mmcblk0p1 rw rootwait audit=0"

IMAGE_PREINSTALL:append = " curl ethtool gpiod lsb-release mtd-utils parted"
IMAGE_INSTALL:append = " expand-on-first-boot extlinux-config ls1046a-net-rules ls1046a-rescue-initramfs u-boot-${MACHINE}-config"

IMAGER_INSTALL += "qoriq-atf-ls1046a fm-ucode u-boot-tools device-tree-compiler"
IMAGER_BUILD_DEPS += "qoriq-atf-ls1046a fm-ucode"

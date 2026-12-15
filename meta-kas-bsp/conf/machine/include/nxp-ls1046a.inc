# flex-installer installs the QorIQ firmware and boot partition separately.
DISTRO_ARCH = "arm64"
KERNEL_NAME = ""
MACHINE_SERIAL = "ttyS0"
BAUDRATE_TTY = "115200"

IMAGE_PREINSTALL:append = " gpiod lsb-release"
IMAGE_INSTALL:append = " ls1046a-net-rules"

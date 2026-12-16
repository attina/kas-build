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
do_image_wic[depends] += "${RKBIN_DEPLOY_DEP}"
do_image_wic[postfuncs] += "deploy_ls1046a_extra"

deploy_ls1046a_extra() {
    case "${MACHINE}" in
        ls1046a*)
            qspi_img="${DEPLOY_DIR_IMAGE}/firmware_${MACHINE}_uboot_qspiboot.img"
            rm -f "${qspi_img}"
            dd if="${DEPLOY_DIR_IMAGE}/bl2_qspi.pbl" of="${qspi_img}" bs=1K seek=0 conv=notrunc status=none
            dd if="${DEPLOY_DIR_IMAGE}/fip_uboot.bin" of="${qspi_img}" bs=1K seek=1024 conv=notrunc status=none
            dd if="${DEPLOY_DIR_IMAGE}/fsl_fman_ucode_ls1046_r1.0_106_4_18.bin" of="${qspi_img}" bs=1K seek=9216 conv=notrunc status=none

            platform="ls1046a-$(printf '%s' "${MACHINE}" | sed 's/^ls1046a//')"
            itb_name="kernel-fsl-${platform}-sdk.itb"
            fit_dir="${WORKDIR}/fit-itb"
            rm -rf "${fit_dir}"
            mkdir -p "${fit_dir}"

            vmlinux_file="$(ls -1 "${IMAGE_ROOTFS}"/boot/vmlinux-* 2>/dev/null | head -n 1)"
            initrd_file="$(ls -1 "${IMAGE_ROOTFS}"/boot/initrd.img-* 2>/dev/null | head -n 1)"
            dtb_file="$(ls -1 "${IMAGE_ROOTFS}"/usr/lib/linux-image-*/"${KERNEL_DEVICETREE}" 2>/dev/null | head -n 1)"
            if [ -n "${vmlinux_file}" ] && [ -n "${initrd_file}" ] && [ -n "${dtb_file}" ]; then
                gzip -9c "${vmlinux_file}" > "${fit_dir}/kernel-image.gz"
                cp "${initrd_file}" "${fit_dir}/rootfs.cpio.gz"
                cp "${dtb_file}" "${fit_dir}/freescale.dtb"
                cat > "${fit_dir}/kernel.its" <<EOF
/dts-v1/;

/ {
	description = "arm64 kernel, ramdisk and FDT blob";
	#address-cells = <1>;

	images {
		kernel {
			description = "ARM64 Kernel";
			data = /incbin/("kernel-image.gz");
			type = "kernel";
			arch = "arm64";
			os = "linux";
			compression = "gzip";
			load = <0x84080000>;
			entry = <0x84080000>;
			hash-1 {
				algo = "crc32";
			};
		};

		initrd {
			description = "initrd for arm64";
			data = /incbin/("rootfs.cpio.gz");
			type = "ramdisk";
			arch = "arm64";
			os = "linux";
			compression = "none";
			load = <0x00000000>;
			entry = <0x00000000>;
			hash-1 {
				algo = "crc32";
			};
		};

		fdt-dtb {
			description = "nxp-dtb";
			data = /incbin/("freescale.dtb");
			type = "flat_dt";
			arch = "arm64";
			os = "linux";
			compression = "none";
			load = <0x90000000>;
			hash-1 {
				algo = "crc32";
			};
		};
	};

	configurations {
		default = "${MACHINE}";
		${MACHINE} {
			description = "config for ${MACHINE}";
			kernel = "kernel";
			ramdisk = "initrd";
			fdt = "fdt-dtb";
		};
	};
};
EOF
                imager_run -p -d "${PP_WORK}" -u root <<EOIMAGER
set -e
mkimage -f fit-itb/kernel.its "fit-itb/${itb_name}"
EOIMAGER
                install -m 0644 "${fit_dir}/${itb_name}" "${DEPLOY_DIR_IMAGE}/${itb_name}"
            fi
            ;;
    esac
}

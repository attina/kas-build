# HamGeek Z7-Pluto (`XC7Z020` + `AD9363`) — PulsarLab Standalone OS

Builds a 100% open-source Yocto (`scarthgap` LTS) image (`pulsarlab-image`) for **HamGeek Z7-Pluto** with:
- `linux-adi` (`2023_R2` / `2023_r2_p1`) + AD9361/AD9363 IIO drivers + `pulsargen@43c00000` (`generic-uio` -> `/dev/uio0`)
- `u-boot-xlnx` (`u-boot.elf`)
- `pulsarlab_zynq_tx` + Python WebUI (`:8080`) + SCPI (`:5025`) + TJC UART HMI `systemd` service

## Build with `kas-container`
```bash
./kas-container build kas/xilinx/z7-pluto.yml
```

## Outputs (`build/tmp/deploy/images/z7-pluto/`)
- `uImage`
- `z7-pluto-pulsargen.dtb` (copy as `devicetree.dtb`)
- `pulsarlab-image-z7-pluto.rootfs.cpio.gz.u-boot` (copy as `uramdisk.image.gz`)
- `u-boot.elf` (package with `fsbl.elf` + `z7_pluto_pulsargen.bit` into `BOOT.bin`)

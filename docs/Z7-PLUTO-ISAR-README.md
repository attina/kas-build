# HamGeek Z7-Pluto — ISAR (BitBake BSP + Debian Trixie `armhf`)

Builds a **Debian Trixie (`armhf`)** image using **ISAR `v1.2`** + `kas-container --isar-privileged`:
- **BitBake compiles only BSP + PulsarLab**: `linux-adi` (`2023_r2_p1` + UIO + AD9361/9363), `u-boot-z7-pluto`, and `pulsarlab_2.2_armhf.deb` (WebUI `:8080`, SCPI `:5025`, TJC HMI).
- **All userspace packages** (`systemd`, `python3`, `openssh-server`, `libiio-utils`, `iiod`, `iproute2`, `apt`) come directly from **official Debian Trixie `armhf` repos** — zero recipe maintenance!

## Build
```bash
kas-container --isar-privileged --ssh-dir ~/.ssh build isar/xilinx/z7-pluto.yml
```

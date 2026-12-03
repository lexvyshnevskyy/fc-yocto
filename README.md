# FlightController Yocto image (Raspberry Pi 5)

Yocto **Scarthgap** image with **ROS 2 Jazzy** for a Raspberry Pi 5. The headless image uses Yocto’s minimal Linux image as its base and adds:

- `fc_status_node`, `fc_flight_controller`, `fc_course_hold`, `fc_camera_ai`, `fc_mission_planner`
- OpenSSH, DHCP on Ethernet and onboard Wi-Fi, and the WFB-NG air-unit runtime
- mission files under `/opt/fc/missions`
- `mavlink-routerd` on `/dev/ttyACM0` at 921600 baud
- systemd services for the router, the status node (UDP 14551), and the command node (UDP 14552)

Course hold, visual guidance, and the mission planner are installed and left stopped. Enable them with `systemctl` after boot.

This repository is `packages/fc-yocto` inside the FlightController superproject. The image compiles the sibling checkouts under `packages/` and the mission files in `missions/`. Update those, then rebuild.

## Build

Native Linux is the recommended build host. Windows uses Ubuntu under WSL 2, and macOS uses an Ubuntu VM. All three use the same package installation and build commands.

### Choose a build host

Keep the source checkout and Yocto work directory on a Linux filesystem, with at least 100 GB of free space. The examples use `~/FlightController` for source and `~/yocto/fc-rpi5` for build files.

#### Linux (recommended)

Use a native Ubuntu or Debian machine. Open a terminal and go straight to [Install build dependencies](#install-build-dependencies).

#### Windows (WSL 2)

Open PowerShell as Administrator and install Ubuntu 22.04:

```powershell
wsl --install -d Ubuntu-22.04
```

Restart Windows if prompted. Run `wsl -l -v` in PowerShell and confirm that Ubuntu 22.04 shows version `2`. Open Ubuntu from the Start menu or run `wsl -d Ubuntu-22.04`.

Use Ubuntu's home directory for the checkout and build files. Check available space on the Windows drive that holds the WSL distribution. [Microsoft WSL installation guide](https://learn.microsoft.com/en-us/windows/wsl/install)

#### macOS (Ubuntu VM)

Install Multipass, then create and enter an Ubuntu 22.04 VM from macOS Terminal. [Canonical Multipass installer](https://canonical.com/multipass/install)

```bash
multipass launch 22.04 --name yocto --cpus 4 --memory 8G --disk 150G
multipass shell yocto
```

Use the VM's Linux disk for the checkout and build files. The guest is x86-64 on Intel and ARM64 on Apple Silicon. This project's ARM64-host build still needs validation.

### Install build dependencies

Run this and the remaining build commands in your Linux terminal. On Windows and macOS, use the Ubuntu terminal you just opened.

```bash
sudo apt update
sudo apt install gawk wget git diffstat unzip texinfo gcc build-essential \
  chrpath socat cpio python3 python3-pip python3-pexpect xz-utils debianutils \
  iputils-ping python3-git python3-jinja2 python3-subunit zstd liblz4-tool \
  file locales libacl1 python3-venv openssl
sudo locale-gen en_US.UTF-8
```

### Check out the source

To get a fresh checkout with its submodules, run:

```bash
git -c 'url.https://github.com/.insteadOf=git@github.com:' clone --recurse-submodules \
  https://github.com/lexvyshnevskyy/FlightController.git ~/FlightController
cd ~/FlightController
```

For an existing checkout, go to the FlightController root and initialize the submodules:

```bash
git submodule update --init --recursive
```

From the FlightController root, add `fc-yocto` if it is missing:

```bash
if [ ! -f packages/fc-yocto/build.sh ]; then
  git clone https://github.com/lexvyshnevskyy/fc-yocto.git packages/fc-yocto
fi
```

### Build the image

Keep your WFB-NG checkout next to the FlightController checkout, or set `FC_WFB_NG_SRC` to its absolute path. Each build takes a snapshot of the local WFB-NG runtime source files, including local edits.

From the FlightController root, run:

```bash
./packages/fc-yocto/build.sh
```

`build.sh` creates `packages/fc-yocto/.venv`, installs kas, writes `packages/fc-yocto/.kas-local.yml`, and runs bitbake. Other entry points:

```bash
./packages/fc-yocto/build.sh checkout   # clone layers only
./packages/fc-yocto/build.sh shell      # bitbake shell
./packages/fc-yocto/build.sh dump       # print the resolved kas config
```

To build a single recipe and its dependencies, set `KAS_TARGET`:

```bash
KAS_TARGET=fc-status-node ./packages/fc-yocto/build.sh
```

Put the work tree somewhere else with `KAS_WORK_DIR=/data/fc-yocto ./packages/fc-yocto/build.sh`.

The flashable image is:

```text
~/yocto/fc-rpi5/build/tmp/deploy/images/raspberrypi5/fc-image-jazzy-raspberrypi5.rootfs.wic.bz2
```

## Flash

Replace `sdX` with the SD card. Unmount it first.

```bash
bzcat ~/yocto/fc-rpi5/build/tmp/deploy/images/raspberrypi5/fc-image-jazzy-raspberrypi5.rootfs.wic.bz2 \
  | sudo dd of=/dev/sdX bs=4M conv=fsync status=progress
```

Boot the Pi 5 from that card. It joins `vyshni` as a Wi-Fi client using the configured passphrase and requests an IPv4 address via DHCP. Ethernet also uses DHCP. SSH is enabled for user `pi`, with the default password `raspberry`. Use `FC_PI_PASSWORD` to set a different password when building. For SSH, use the DHCP address assigned by your router.

## WFB-NG air unit

The onboard Wi-Fi interface is named `fcwifi0` and handles the management network. WFB-NG requires a separate compatible monitor-mode USB radio with its matching driver installed. The service auto-detects supported drivers. To select an interface explicitly, set `WFB_NICS="interface-name"` in `/etc/default/wfb-air`.

Provision the air-side member of your ground/air key pair as `/etc/drone.key`, then start the service:

```bash
sudo install -m 0600 drone.key /etc/drone.key
sudo systemctl start wfb-air
sudo journalctl -u wfb-air -b
```

Set the same channel on both units. The air profile ships with regulatory region `BO` and channel `161` in `/etc/wifibroadcast.cfg`. Feed an encoded RTP stream to `127.0.0.1:5602`. WFB handles that stream and exchanges MAVLink with the local router on UDP port 14550.

## On the board

```bash
. /opt/ros/jazzy/setup.sh
ros2 node list
systemctl status mavlink-router fc-status-node fc-flight-controller
```

`mavlink-routerd` is the only process that opens the flight controller:

| Endpoint | Address | Role |
|---|---|---|
| Serial | `/dev/ttyACM0` @ 921600 | Pixhawk / ArduPilot / PX4 |
| UDP 14550 | `127.0.0.1` | WFB-NG air unit |
| UDP 14551 | `127.0.0.1` | `fc_status_node` |
| UDP 14552 | `127.0.0.1` | `fc_flight_controller` |
| TCP 5760 | router default | GCS over TCP |

Edit `/etc/mavlink-router/main.conf` if the serial device or baud rate differs, then `systemctl restart mavlink-router`.

Motor-test commands are blocked (`allow_motor_test:=false`). Enable them only with the propellers removed.

Optional nodes:

```bash
systemctl enable --now fc-course-hold
systemctl enable --now fc-visual-guidance
systemctl enable --now fc-mission-planner
```

The mission planner waits for a `start` command. Example plans are in `/opt/fc/missions/examples/`.

`fc_camera_ai` on this image is the guidance node. The Hailo-8 perception node is left out until OpenCV and HailoRT are added to the `fc-camera-ai` recipe.

## Layout

```text
packages/fc-yocto/         # this repository
  build.sh                 # entry point
  kas/fc-rpi5.yml          # Scarthgap + Jazzy + raspberrypi5 + meta-fc
  meta-fc/                 # layer: recipes, image, systemd units
```

Upstream layers are pinned by the meta-ros kas file `oeros-scarthgap-jazzy-raspberrypi5.yml` on the `build` branch. `build.sh` clones that file's repositories into the work directory.

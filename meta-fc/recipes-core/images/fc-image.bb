require recipes-core/images/core-image-minimal.bb

SUMMARY = "Minimal Raspberry Pi 5 image with FlightController ROS 2 and WFB-NG"
LICENSE = "MIT"

inherit extrausers
inherit ros_distro_${ROS_DISTRO}
IMAGE_BASENAME:append = "-${ROS_DISTRO}"

IMAGE_FEATURES += "ssh-server-openssh"
IMAGE_FEATURES:remove = "debug-tweaks allow-root-login allow-empty-password empty-root-password"

EXTRA_USERS_PARAMS = "useradd -m -s /bin/sh -p '${FC_PI_PASSWORD_HASH}' pi;"

IMAGE_INSTALL:append = " \
    packagegroup-fc \
    iproute2 \
    kernel-module-brcmfmac \
    linux-firmware-rpidistro-bcm43455 \
    linux-firmware-rpidistro-bcm43456 \
    wfb-ng \
"

IMAGE_ROOTFS_EXTRA_SPACE = "65536"

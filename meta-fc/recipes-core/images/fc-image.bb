require recipes-core/images/ros-image-core.bb

SUMMARY = "FlightController image for Raspberry Pi 5"
DESCRIPTION = "ROS 2 Jazzy image with the FlightController nodes, mavlink-router, and systemd services."
LICENSE = "MIT"

IMAGE_FEATURES += "ssh-server-openssh"

IMAGE_INSTALL:append = " \
    packagegroup-fc \
    kernel-modules \
    iproute2 \
    less \
    procps \
    wpa-supplicant \
"

IMAGE_ROOTFS_EXTRA_SPACE ?= "524288"

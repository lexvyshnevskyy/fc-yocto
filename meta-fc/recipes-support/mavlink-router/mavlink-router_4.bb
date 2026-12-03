SUMMARY = "MAVLink router"
DESCRIPTION = "Routes MAVLink between the flight-controller serial port and local UDP endpoints."
HOMEPAGE = "https://github.com/mavlink-router/mavlink-router"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=93888867ace35ffec2c845ea90b2e16b"

SRC_URI = "gitsm://github.com/mavlink-router/mavlink-router.git;protocol=https;branch=master"
SRCREV = "42529d55b665e0a9a29e424e186f514c56c2e5b5"
S = "${WORKDIR}/git"

inherit meson pkgconfig

# fc-system-config provides the unit and main.conf. An empty install directory
# tells Meson to skip installing the upstream unit.
EXTRA_OEMESON = "-Dsystemdsystemunitdir="

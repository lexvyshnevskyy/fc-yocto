SUMMARY = "MAVLink router"
DESCRIPTION = "Routes MAVLink between the flight-controller serial port and local UDP endpoints."
HOMEPAGE = "https://github.com/mavlink-router/mavlink-router"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=93888867ace35ffec2c845ea90b2e16b"

DEPENDS = "systemd"

SRC_URI = "gitsm://github.com/mavlink-router/mavlink-router.git;protocol=https;branch=master"
SRCREV = "42529d55b665e0a9a29e424e186f514c56c2e5b5"
S = "${WORKDIR}/git"

inherit meson pkgconfig

# fc-system-config owns the FlightController unit and main.conf.
# Meson installs the upstream unit; delete it wherever it landed.
do_install:append() {
    find ${D} -name mavlink-router.service -delete
}

# Vendored MAVLink headers are compiled in. The project license file is Apache-2.0.
# The upstream unit is removed so it does not clash with fc-system-config.

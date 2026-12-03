SUMMARY = "FlightController systemd units and mavlink-router config"
DESCRIPTION = "Boots mavlink-router, the status node, and the command node. Course hold, visual guidance, and the mission planner are installed and left disabled."
HOMEPAGE = "https://github.com/lexvyshnevskyy/FlightController"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = " \
    file://main.conf \
    file://mavlink-router.service \
    file://fc-status-node.service \
    file://fc-flight-controller.service \
    file://fc-course-hold.service \
    file://fc-visual-guidance.service \
    file://fc-mission-planner.service \
    file://20-wired.network \
    file://10-fc-wifi.link \
    file://fc-wifi.service \
    file://wpa-fc.conf \
    file://pi-sudoers \
    file://20-wifi.network \
    file://90-fc.preset \
"

S = "${WORKDIR}"

inherit features_check
inherit systemd

REQUIRED_DISTRO_FEATURES = "systemd"

# Enabled on first boot. The other units are installed for systemctl enable.
SYSTEMD_SERVICE:${PN} = " \
    fc-wifi.service \
    mavlink-router.service \
    fc-status-node.service \
    fc-flight-controller.service \
"
SYSTEMD_AUTO_ENABLE = "enable"

do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
    install -d ${D}${sysconfdir}/mavlink-router
    install -m 0644 ${WORKDIR}/main.conf ${D}${sysconfdir}/mavlink-router/main.conf

    install -m 0600 ${WORKDIR}/wpa-fc.conf ${D}${sysconfdir}/wpa-fc.conf
    install -d ${D}${sysconfdir}/sudoers.d
    install -m 0440 ${WORKDIR}/pi-sudoers ${D}${sysconfdir}/sudoers.d/pi

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/fc-wifi.service ${D}${systemd_system_unitdir}/fc-wifi.service
    install -m 0644 ${WORKDIR}/mavlink-router.service ${D}${systemd_system_unitdir}/mavlink-router.service
    install -m 0644 ${WORKDIR}/fc-status-node.service ${D}${systemd_system_unitdir}/fc-status-node.service
    install -m 0644 ${WORKDIR}/fc-flight-controller.service ${D}${systemd_system_unitdir}/fc-flight-controller.service
    install -m 0644 ${WORKDIR}/fc-course-hold.service ${D}${systemd_system_unitdir}/fc-course-hold.service
    install -m 0644 ${WORKDIR}/fc-visual-guidance.service ${D}${systemd_system_unitdir}/fc-visual-guidance.service
    install -m 0644 ${WORKDIR}/fc-mission-planner.service ${D}${systemd_system_unitdir}/fc-mission-planner.service

    install -d ${D}${systemd_unitdir}/network
    install -m 0644 ${WORKDIR}/10-fc-wifi.link ${D}${systemd_unitdir}/network/10-fc-wifi.link
    install -m 0644 ${WORKDIR}/20-wired.network ${D}${systemd_unitdir}/network/20-wired.network
    install -m 0644 ${WORKDIR}/20-wifi.network ${D}${systemd_unitdir}/network/20-wifi.network

    install -d ${D}${systemd_unitdir}/system-preset
    install -m 0644 ${WORKDIR}/90-fc.preset ${D}${systemd_unitdir}/system-preset/90-fc.preset
}

FILES:${PN} += " \
    ${sysconfdir}/mavlink-router \
    ${systemd_system_unitdir} \
    ${systemd_unitdir}/network \
    ${systemd_unitdir}/system-preset \
"

RDEPENDS:${PN} = " \
    mavlink-router \
    fc-status-node \
    fc-flight-controller \
    fc-course-hold \
    fc-camera-ai \
    fc-mission-planner \
    systemd \
    wpa-supplicant \
    sudo \
"

CONFFILES:${PN} += "${sysconfdir}/wpa-fc.conf"

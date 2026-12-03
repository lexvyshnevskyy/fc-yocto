SUMMARY = "WFB-NG air-unit radio and Python runtime"
LICENSE = "GPL-3.0-only"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=84dcc94da3adb52b53ae4fa38fe49e5d"

FILESEXTRAPATHS:prepend := "${FC_WFB_SOURCE_DIR}:"
SRC_URI = "file://wfb-ng-source.tar;subdir=wfb-ng file://wfb-air.service file://wifibroadcast.cfg"
S = "${WORKDIR}/wfb-ng"

inherit python3-dir systemd

DEPENDS = "libsodium libpcap libevent"
RDEPENDS:${PN} = " \
    bash iproute2 iw wireless-regdb \
    python3-compression python3-core python3-curses python3-fcntl python3-io python3-logging \
    python3-jinja2 python3-msgpack python3-pyroute2 python3-pyserial \
    python3-pyyaml python3-twisted \
"

SYSTEMD_SERVICE:${PN} = "wfb-air.service"
SYSTEMD_AUTO_ENABLE = "enable"

EXTRA_OEMAKE = 'CC="${CC}" CXX="${CXX}" CFLAGS="${CFLAGS}" LDFLAGS="${LDFLAGS}" VERSION="${PV}" COMMIT="${FC_WFB_NG_COMMIT}" WFB_BUILD_RTSP=0'

do_compile() {
    oe_runmake all_bin
}

do_install() {
    install -d ${D}${bindir} ${D}${sysconfdir} ${D}${systemd_system_unitdir}
    install -m 0755 wfb_rx wfb_tx wfb_keygen wfb_tx_cmd wfb_tun ${D}${bindir}/
    install -m 0755 ${S}/scripts/wfb-nics ${D}${bindir}/
    install -m 0644 ${WORKDIR}/wfb-air.service ${D}${systemd_system_unitdir}/
    install -m 0644 ${WORKDIR}/wifibroadcast.cfg ${D}${sysconfdir}/
    install -d ${D}${sysconfdir}/sysctl.d
    install -m 0644 ${S}/scripts/sysctl/98-wifibroadcast.conf ${D}${sysconfdir}/sysctl.d/

    install -d ${D}${PYTHON_SITEPACKAGES_DIR}/wfb_ng/conf
    install -m 0644 ${S}/wfb_ng/*.py ${D}${PYTHON_SITEPACKAGES_DIR}/wfb_ng/
    install -m 0644 ${S}/wfb_ng/conf/__init__.py ${S}/wfb_ng/conf/master.cfg \
        ${D}${PYTHON_SITEPACKAGES_DIR}/wfb_ng/conf/
    printf "[common]\nversion = '%s'\ncommit = '%s'\n" "${PV}" "${FC_WFB_NG_COMMIT}" \
        > ${D}${PYTHON_SITEPACKAGES_DIR}/wfb_ng/conf/site.cfg

    for entry in server cli; do
        printf '#!%s/python3\nfrom wfb_ng.%s import main\nmain()\n' "${bindir}" "$entry" \
            > ${D}${bindir}/wfb-$entry
        chmod 0755 ${D}${bindir}/wfb-$entry
    done
}

FILES:${PN} += "${PYTHON_SITEPACKAGES_DIR}/wfb_ng"
CONFFILES:${PN} += "${sysconfdir}/wifibroadcast.cfg"

SUMMARY = "FlightController mission plans"
DESCRIPTION = "Mission schema and example plans, installed under /opt/fc/missions."
HOMEPAGE = "https://github.com/lexvyshnevskyy/FlightController"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

inherit externalsrc

EXTERNALSRC = "${FC_REPO_ROOT}/missions"
EXTERNALSRC_BUILD = "${WORKDIR}/build"
EXTERNALSRC_SYMLINKS = ""

do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
    install -d ${D}/opt/fc/missions
    # Keep the target ownership assigned by Yocto's fakeroot environment.
    cp -a --no-preserve=ownership "${S}/." "${D}/opt/fc/missions/"
    rm -rf ${D}/opt/fc/missions/.git
}

FILES:${PN} = "/opt/fc/missions"

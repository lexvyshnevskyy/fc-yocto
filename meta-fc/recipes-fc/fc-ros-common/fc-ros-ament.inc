# Shared bits for FlightController ament_cmake packages.
# Recipes require this file, then set ROS_*_DEPENDS and EXTERNALSRC.

inherit ros_distro_${ROS_DISTRO}
inherit ros_superflore_generated

AUTHOR = "Lex Vyshnevskyy <lex.vyshnevskyy@gmail.com>"
ROS_AUTHOR = "Lex Vyshnevskyy"
HOMEPAGE = "https://github.com/lexvyshnevskyy/FlightController"
SECTION = "devel"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

ROS_BUILDTOOL_DEPENDS ?= "ament-cmake-native"
ROS_BUILDTOOL_EXPORT_DEPENDS ?= ""
ROS_EXPORT_DEPENDS ?= ""
ROS_TEST_DEPENDS ?= ""

DEPENDS = "${ROS_BUILD_DEPENDS} ${ROS_BUILDTOOL_DEPENDS}"
DEPENDS += "${ROS_EXPORT_DEPENDS} ${ROS_BUILDTOOL_EXPORT_DEPENDS}"
RDEPENDS:${PN} += "${ROS_EXEC_DEPENDS}"

ROS_BUILD_TYPE = "ament_cmake"
inherit ros_${ROS_BUILD_TYPE}

# These packages install unversioned lib*.so runtime libraries.
INSANE_SKIP:${PN} += "dev-so"

# Build the checkout in this repository. build.sh refuses to start unless
# the submodule package.xml files are present. Keep oe-workdir symlinks out
# of the package trees.
inherit externalsrc
EXTERNALSRC_BUILD = "${WORKDIR}/build"
EXTERNALSRC_SYMLINKS = ""

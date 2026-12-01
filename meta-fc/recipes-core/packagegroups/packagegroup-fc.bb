SUMMARY = "FlightController runtime packages"
DESCRIPTION = "ROS 2 nodes, mavlink-router, mission files, and systemd units."
LICENSE = "MIT"

inherit packagegroup
inherit ros_distro_${ROS_DISTRO}

RDEPENDS:${PN} = " \
    fc-status-node \
    fc-flight-controller \
    fc-course-hold \
    fc-camera-ai \
    fc-mission-planner \
    fc-missions \
    fc-system-config \
    mavlink \
    mavlink-router \
    ros-core \
"

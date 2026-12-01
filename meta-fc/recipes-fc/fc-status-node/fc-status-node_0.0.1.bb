SUMMARY = "FlightController MAVLink status node"
DESCRIPTION = "ROS 2 node for flight-controller status, MAVLink telemetry, and sensor publishing."

require recipes-fc/fc-ros-common/fc-ros-ament.inc

ROS_CN = "fc_status_node"
ROS_BPN = "fc_status_node"

ROS_BUILD_DEPENDS = "rclcpp std-msgs mavlink"
ROS_EXPORT_DEPENDS = "rclcpp std-msgs mavlink"
ROS_EXEC_DEPENDS = "rclcpp std-msgs mavlink launch launch-ros"

EXTERNALSRC = "${FC_REPO_ROOT}/packages/fc-status-node"

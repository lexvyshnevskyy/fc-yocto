SUMMARY = "FlightController MAVLink command node"
DESCRIPTION = "ROS 2 MAVLink command node for arming, flight modes, setpoints, and guarded motor tests."

require recipes-fc/fc-ros-common/fc-ros-ament.inc

ROS_CN = "fc_flight_controller"
ROS_BPN = "fc_flight_controller"

ROS_BUILD_DEPENDS = "rclcpp std-msgs mavlink"
ROS_EXPORT_DEPENDS = "rclcpp std-msgs mavlink"
ROS_EXEC_DEPENDS = " \
    rclcpp \
    std-msgs \
    mavlink \
    launch \
    launch-ros \
    python3-core \
    rclpy \
"

EXTERNALSRC = "${FC_REPO_ROOT}/packages/fc-flight-controller"

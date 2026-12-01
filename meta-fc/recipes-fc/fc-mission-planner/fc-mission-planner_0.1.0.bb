SUMMARY = "FlightController mission planner"
DESCRIPTION = "Loads YAML missions and runs them after a start command."

require recipes-fc/fc-ros-common/fc-ros-ament.inc

ROS_CN = "fc_mission_planner"
ROS_BPN = "fc_mission_planner"

ROS_BUILD_DEPENDS = "rclcpp std-msgs yaml-cpp-vendor yaml-cpp"
ROS_EXPORT_DEPENDS = "rclcpp std-msgs yaml-cpp-vendor"
ROS_EXEC_DEPENDS = "rclcpp std-msgs yaml-cpp-vendor launch launch-ros"

EXTERNALSRC = "${FC_REPO_ROOT}/packages/fc-mission-planner"

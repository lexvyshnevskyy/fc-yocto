SUMMARY = "FlightController course-hold node"
DESCRIPTION = "Keeps the last velocity vector when GPS or the operator link drops."

require recipes-fc/fc-ros-common/fc-ros-ament.inc

ROS_CN = "fc_course_hold"
ROS_BPN = "fc_course_hold"

ROS_BUILD_DEPENDS = "rclcpp std-msgs"
ROS_EXPORT_DEPENDS = "rclcpp std-msgs"
ROS_EXEC_DEPENDS = "rclcpp std-msgs launch launch-ros"

EXTERNALSRC = "${FC_REPO_ROOT}/packages/fc-course-hold"

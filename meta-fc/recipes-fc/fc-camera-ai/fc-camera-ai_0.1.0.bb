SUMMARY = "FlightController camera guidance"
DESCRIPTION = "Visual-guidance node. The Hailo-8 perception node is built only when OpenCV and HailoRT are both staged."

require recipes-fc/fc-ros-common/fc-ros-ament.inc

ROS_CN = "fc_camera_ai"
ROS_BPN = "fc_camera_ai"

ROS_BUILD_DEPENDS = "rclcpp std-msgs"
ROS_EXPORT_DEPENDS = "rclcpp std-msgs"
ROS_EXEC_DEPENDS = "rclcpp std-msgs launch launch-ros"

EXTERNALSRC = "${FC_REPO_ROOT}/packages/fc-camera-ai"

# Perception (fc_camera_ai_node) needs OpenCV and HailoRT. CMake skips it
# when those libraries are absent, and fc_visual_guidance_node still builds.
# To build perception, add opencv and a hailort recipe to ROS_BUILD_DEPENDS
# and stage the Hailo headers where CMake's find_library(hailort) can see them.

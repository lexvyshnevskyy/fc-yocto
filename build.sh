#!/usr/bin/env bash
# Configure and build the Raspberry Pi 5 FlightController image.
#
# The Yocto work directory is tens of gigabytes. It defaults to
# ~/yocto/fc-rpi5 so a checkout inside Dropbox is not synced.
# Override with KAS_WORK_DIR or FC_YOCTO_WORK.

set -Eeuo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# fc-yocto is packages/fc-yocto inside the FlightController superproject.
# Sibling packages and missions/ live in that superproject, not in this repo.
REPO=""
KAS_FILE="${ROOT}/kas/fc-rpi5.yml"
LOCAL_KAS="${ROOT}/.kas-local.yml"
VENV="${ROOT}/.venv"

WORK="${KAS_WORK_DIR:-${FC_YOCTO_WORK:-${HOME}/yocto/fc-rpi5}}"
export KAS_WORK_DIR="${WORK}"

log() { printf '[fc-yocto] %s\n' "$*"; }
die() { printf '[fc-yocto] %s\n' "$*" >&2; exit 1; }

usage() {
  cat <<EOF
Usage: $(basename "$0") [build|checkout|shell|dump]

  build     Bitbake fc-image (default)
  checkout  Clone the Yocto layers only
  shell     Open a bitbake shell
  dump      Print the resolved kas configuration

Work directory: ${KAS_WORK_DIR}
Override with KAS_WORK_DIR=/path or FC_YOCTO_WORK=/path.
EOF
}

need_cmd() {
  command -v "$1" >/dev/null 2>&1 || die "Missing '$1'. On Debian/Ubuntu: sudo apt install $2"
}

check_host_tools() {
  local missing=()
  local tool
  for tool in gcc g++ git tar wget make patch cpio diffstat gawk chrpath lz4c; do
    command -v "${tool}" >/dev/null 2>&1 || missing+=("${tool}")
  done
  if ((${#missing[@]})); then
    die "Missing host tools: ${missing[*]}
Install the Yocto host packages, then rerun:
  sudo apt install gawk wget git diffstat unzip texinfo gcc build-essential \\
    chrpath socat cpio python3 python3-pip python3-pexpect xz-utils debianutils \\
    iputils-ping python3-git python3-jinja2 python3-subunit zstd lz4 liblz4-tool \\
    file locales libacl1 python3-venv"
  fi
}

find_flightcontroller_root() {
  local dir="${ROOT}"
  local i
  for i in 0 1 2 3 4 5; do
    if [[ -f "${dir}/missions/schema/mission.schema.json" && -f "${dir}/packages/fc-status-node/package.xml" ]]; then
      REPO="${dir}"
      return 0
    fi
    dir="$(cd "${dir}/.." && pwd)"
  done
  die "FlightController root not found above ${ROOT}.
Clone this repository as packages/fc-yocto inside the FlightController superproject so the image can build the sibling packages and missions/."
}

check_submodules() {
  local pkg
  for pkg in fc-status-node fc-flight-controller fc-course-hold fc-camera-ai fc-mission-planner; do
    if [[ ! -f "${REPO}/packages/${pkg}/package.xml" ]]; then
      die "Missing packages/${pkg}/package.xml. From the repository root run: git submodule update --init --recursive"
    fi
  done
  if [[ ! -f "${REPO}/missions/schema/mission.schema.json" ]]; then
    die "Missing missions/schema/mission.schema.json"
  fi
}

write_local_kas() {
  # Absolute layer path, so KAS_WORK_DIR can live outside this repository.
  cat > "${LOCAL_KAS}" <<EOF
header:
  version: 14

repos:
  meta-fc:
    path: ${ROOT}/meta-fc
    layers:
      .:
EOF
}

ensure_kas() {
  need_cmd python3 "python3 python3-venv python3-pip"
  if [[ ! -x "${VENV}/bin/kas" ]]; then
    log "Creating ${VENV} and installing kas"
    python3 -m venv "${VENV}"
    "${VENV}/bin/pip" install --upgrade pip
    "${VENV}/bin/pip" install 'kas>=4.4,<5'
  fi
}

main() {
  local cmd="${1:-build}"
  case "${cmd}" in
    -h|--help|help) usage; exit 0 ;;
    build|checkout|shell|dump) ;;
    *) die "Unknown command '${cmd}'. Try: $(basename "$0") --help" ;;
  esac

  find_flightcontroller_root
  log "FlightController root: ${REPO}"
  check_submodules
  write_local_kas
  ensure_kas
  mkdir -p "${KAS_WORK_DIR}"

  log "KAS_WORK_DIR=${KAS_WORK_DIR}"
  local kas_cmd=("${VENV}/bin/kas")
  local configs="${KAS_FILE}:${LOCAL_KAS}"

  case "${cmd}" in
    build)
      check_host_tools
      log "Building fc-image. First build downloads the layers and compiles ROS 2 Jazzy."
      "${kas_cmd[@]}" build "${configs}"
      log "Image directory: ${KAS_WORK_DIR}/build/tmp/deploy/images/raspberrypi5/"
      ;;
    checkout)
      "${kas_cmd[@]}" checkout "${configs}"
      ;;
    shell)
      "${kas_cmd[@]}" shell "${configs}"
      ;;
    dump)
      "${kas_cmd[@]}" dump "${configs}"
      ;;
  esac
}

main "$@"

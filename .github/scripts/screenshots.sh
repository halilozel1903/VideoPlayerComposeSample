#!/usr/bin/env bash
source "$(dirname "$0")/lib.sh"

# Two open movie trailers by the Blender Foundation, put on the device like downloads.
video() {
  curl -fsSL --retry 3 -o video.mp4 "$1"
  adb push video.mp4 "/sdcard/Download/$2"
  adb shell content call --uri content://media --method scan_file --arg "/sdcard/Download/$2" > /dev/null
}
video https://media.w3.org/2010/05/bunny/trailer.mp4 "Big Buck Bunny.mp4"
video https://media.w3.org/2010/05/sintel/trailer.mp4 "Sintel.mp4"

launch
shot empty "No videos yet"

pick() {
  tap "Add video"
  sleep 4
  if ! ui | grep -qF "$1"; then
    adb exec-out screencap -p > screenshots/failed-picker.png
  fi
  tap "$1"
}
pick "Big Buck Bunny.mp4"
sleep 4
pick "Sintel.mp4"
sleep 16
shot playing "Now playing"

# The playlist is still there after a restart.
adb shell am force-stop "$PKG"
launch
adb logcat -d | grep -E "ExoPlayer|MediaCodec" | grep " [EW] " | tail -40 || true
shot restored "Paused"

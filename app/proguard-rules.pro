# App-specific R8 rules belong here.
#
# Keep this file intentionally small. Prefer library consumer rules from
# dependencies and add app rules only when release verification proves they are
# needed.
#
# `validateReleaseR8Configuration` checks that Compose, CameraX, ML Kit, Room,
# and app entry points are covered by the merged release R8 configuration.

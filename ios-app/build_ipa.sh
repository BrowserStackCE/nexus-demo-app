#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

OUTPUT_DIR="$HOME/Downloads"
ARCHIVE_PATH="$ROOT/build/NexusDemo.xcarchive"
IPA_PATH="$OUTPUT_DIR/NexusDemo-v2.9.10.ipa"
TEAM_ID="${DEVELOPMENT_TEAM:-}"

echo "==> Generating Xcode project"
xcodegen generate

echo "==> Cleaning"
rm -rf "$ROOT/build"
mkdir -p "$ROOT/build"

BUILD_ARGS=(
  -project NexusDemo.xcodeproj
  -scheme NexusDemo
  -configuration Release
  -archivePath "$ARCHIVE_PATH"
  archive
)

if [[ -n "$TEAM_ID" ]]; then
  BUILD_ARGS+=(DEVELOPMENT_TEAM="$TEAM_ID")
else
  echo "Note: set DEVELOPMENT_TEAM=YOUR_TEAM_ID for device IPA signing"
  BUILD_ARGS+=(CODE_SIGNING_ALLOWED=NO)
fi

echo "==> Archiving"
xcodebuild "${BUILD_ARGS[@]}"

if [[ -n "$TEAM_ID" ]]; then
  echo "==> Exporting IPA"
  xcodebuild -exportArchive \
    -archivePath "$ARCHIVE_PATH" \
    -exportPath "$ROOT/build/export" \
    -exportOptionsPlist ExportOptions.plist
  cp "$ROOT/build/export/NexusDemo.ipa" "$IPA_PATH"
  echo "IPA ready: $IPA_PATH"
else
  echo "Archive created (unsigned): $ARCHIVE_PATH"
  echo "Open Xcode → Window → Organizer → Distribute App to export a signed IPA."
fi

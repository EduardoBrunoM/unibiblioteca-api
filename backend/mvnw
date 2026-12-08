#!/bin/sh
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#   http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
set -e

BASE_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
PROPS_FILE="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"
DIST_URL="$(grep '^distributionUrl=' "$PROPS_FILE" | head -n 1 | cut -d'=' -f2- | sed 's/\\:/:/g' | tr -d '\r')"
ZIP_NAME="$(basename "$DIST_URL")"
DIST_NAME="$(echo "$ZIP_NAME" | sed 's/-bin\.zip$//' | sed 's/\.zip$//')"
M2_HOME_DIR="${MAVEN_USER_HOME:-$HOME/.m2}"
TARGET_DIR="$M2_HOME_DIR/wrapper/dists/$DIST_NAME/default"

MVN_BIN="$(find "$TARGET_DIR" -name mvn -type f 2>/dev/null | head -n 1 || true)"
if [ -z "$MVN_BIN" ]; then
  mkdir -p "$TARGET_DIR"
  ZIP_PATH="$TARGET_DIR/$ZIP_NAME"
  echo "Downloading Maven from $DIST_URL"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$DIST_URL" -o "$ZIP_PATH"
  else
    wget -q "$DIST_URL" -O "$ZIP_PATH"
  fi
  if command -v unzip >/dev/null 2>&1; then
    unzip -q -o "$ZIP_PATH" -d "$TARGET_DIR"
  else
    (cd "$TARGET_DIR" && jar xf "$ZIP_PATH")
  fi
  rm -f "$ZIP_PATH"
  MVN_BIN="$(find "$TARGET_DIR" -name mvn -type f | head -n 1)"
  chmod +x "$MVN_BIN"
fi

export MAVEN_PROJECTBASEDIR="$BASE_DIR"
exec "$MVN_BIN" "$@"

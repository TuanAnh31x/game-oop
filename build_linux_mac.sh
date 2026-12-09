#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
javac --release 17 -encoding UTF-8 -d out src/com/bachkhoa/demdaicuong/*.java
jar --create --file BachKhoaKySu.jar --main-class com.bachkhoa.demdaicuong.Main -C out . -C . assets
java -jar BachKhoaKySu.jar

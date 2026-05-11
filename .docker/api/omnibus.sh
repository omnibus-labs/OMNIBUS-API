#!/bin/sh

if [ ! -f /app/app.jsa ]; then
  echo "[OMNBIUS] CDS 학습 중..."
  java \
    -XX:ArchiveClassesAtExit=/app/app.jsa \
    -Dspring.aot.enabled=true \
    -Dspring.context.exit=onRefresh \
    -XX:+UseContainerSupport \
    -XX:MaxRAMPercentage=75.0 \
    -XX:InitialRAMPercentage=50.0 \
    -XX:+UseZGC \
    -XX:+ZGenerational \
    -XX:+UseStringDeduplication \
    -Djava.security.egd=file:/dev/./urandom \
    -jar /app/omnibus.jar
  echo "학습 완료, 실행을 시작합니다."
fi

exec java \
  -XX:SharedArchiveFile=/app/app.jsa \
  -Dspring.aot.enabled=true \
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:InitialRAMPercentage=50.0 \
  -XX:+UseZGC \
  -XX:+ZGenerational \
  -XX:+UseStringDeduplication \
  -Djava.security.egd=file:/dev/./urandom \
  -jar /app/omnibus.jar


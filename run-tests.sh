#!/bin/bash

export MSYS_NO_PATHCONV=1

# Настройка
IMAGE_NAME=nbank-tests
TEST_PROFILE=${1:-api}
TIMESTAMP=$(date +"%Y%m%d_%H%M")
TEST_OUTPUT_DIR="$(pwd -W)/test-output/$TIMESTAMP"

# Собираем Docker образ
echo ">>> Сборка тестов запущена"
docker build -t $IMAGE_NAME .

mkdir -p "$TEST_OUTPUT_DIR/logs"
mkdir -p "$TEST_OUTPUT_DIR/results"
mkdir -p "$TEST_OUTPUT_DIR/report"

# Запуск Docker контейнера
echo ">>> Тесты запущены"
docker run --rm \
  -v "$TEST_OUTPUT_DIR/logs:/app/logs" \
  -v "$TEST_OUTPUT_DIR/results:/app/target/surefire-reports" \
  -v "$TEST_OUTPUT_DIR/report:/app/target/reports" \
  -e TEST_PROFILE="$TEST_PROFILE" \
  -e APIBASEURL=http://192.168.11.55:4111 \
  -e UIBASEURL=http://192.168.11.55:3000 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5433/nbank \
  $IMAGE_NAME

# Вывод итогов
echo ">>> Тесты завершены"
echo "Лог файл: $TEST_OUTPUT_DIR/logs/run.log"
echo "Результаты тестов: $TEST_OUTPUT_DIR/results"
echo "Репорт: $TEST_OUTPUT_DIR/report"
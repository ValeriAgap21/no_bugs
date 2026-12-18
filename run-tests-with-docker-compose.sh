#!/bin/bash

set -eo pipefail

export MSYS_NO_PATHCONV=1

cd "$(dirname "$0")"

# Настройка
IMAGE_NAME=nbank-tests
TEST_PROFILE=${1:-all}
COMPOSE_FILE="infra/docker_compose/docker-compose-test.yml"
PROJECT_NAME="nbank-test"
TIMESTAMP=$(date +"%Y%m%d_%H%M")
TEST_OUTPUT_DIR="$(pwd -W)/test-output/$TIMESTAMP"
BROWSERS_FILE="infra/docker_compose/config/browsers.json"

# Собираем Docker образ
echo ">>> Сборка тестов запущена"
docker build -t "$IMAGE_NAME" .

# Загружаем образы браузеров
echo ">>> Загрузка образов браузеров"

images=$(jq -r '.. | objects | select(.image) | .image' "$BROWSERS_FILE" | tr -d '\r')

for image in $images; do
    echo "Pulling $image..."
    docker pull "$image"
done

# Создаем директории для результатов
mkdir -p "$TEST_OUTPUT_DIR/logs"
mkdir -p "$TEST_OUTPUT_DIR/results"
mkdir -p "$TEST_OUTPUT_DIR/report"

# Остановка тестового окружения
cleanup() {
    echo ">>> Остановка тестового окружения"
    docker compose -p "$PROJECT_NAME" -f "$COMPOSE_FILE" down
}

trap cleanup EXIT

# Запуск тестового окружения
echo ">>> Запуск тестового окружения"
docker compose -p "$PROJECT_NAME" -f "$COMPOSE_FILE" up -d --wait

# Запуск Docker контейнера
echo ">>> Тесты запущены"

docker run --rm \
    --network host \
    -v "$TEST_OUTPUT_DIR/logs:/app/logs" \
    -v "$TEST_OUTPUT_DIR/results:/app/target/surefire-reports" \
    -v "$TEST_OUTPUT_DIR/report:/app/target/reports" \
    -e TEST_PROFILE="$TEST_PROFILE" \
    -e APIBASEURL=http://localhost:4111 \
    -e UIBASEURL=http://localhost:3000 \
    -e SELENOID_URL=http://localhost:4444 \
    -e SELENOID_UI_URL=http://localhost:8080 \
    -e DB_URL=jdbc:postgresql://localhost:5433/nbank \
    "$IMAGE_NAME"

# Вывод итогов
echo ">>> Тесты завершены"
echo "Лог файл: $TEST_OUTPUT_DIR/logs/run.log"
echo "Результаты тестов: $TEST_OUTPUT_DIR/results"
echo "Репорт: $TEST_OUTPUT_DIR/report"
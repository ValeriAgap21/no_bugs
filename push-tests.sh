#!/bin/bash

set -e

# Настройка
IMAGE_NAME=nbank-tests
DOCKERHUB_USERNAME=valerieb21
TAG=latest

FULL_IMAGE_NAME="$DOCKERHUB_USERNAME/$IMAGE_NAME:$TAG"

# Проверка наличия токена
if [ -z "$DOCKERHUB_TOKEN" ]; then
    echo ">>> Ошибка: DOCKERHUB_TOKEN не установлен"
    exit 1
fi

# Авторизация в Docker Hub
echo ">>> Авторизация в Docker Hub"
echo "$DOCKERHUB_TOKEN" | docker login \
    -u "$DOCKERHUB_USERNAME" \
    --password-stdin

# Тегирование образа
echo ">>> Тегирование Docker образа"
docker tag "$IMAGE_NAME:latest" "$FULL_IMAGE_NAME"

# Публикация образа
echo ">>> Публикация образа в Docker Hub"
docker push "$FULL_IMAGE_NAME"

# Вывод итогов
echo ">>> Образ успешно опубликован"
echo "Docker image: $FULL_IMAGE_NAME"
echo "Для скачивания образа:"
echo "docker pull $FULL_IMAGE_NAME"

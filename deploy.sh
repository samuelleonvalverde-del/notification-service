#!/bin/bash

# Script de despliegue local del Notification Service con Docker Compose

set -e

echo "=========================================="
echo "Notification Service - Deploy Script"
echo "=========================================="

# Opciones
case "${1:-help}" in
  "start")
    echo "Iniciando servicios..."
    docker-compose up -d
    echo "✅ Servicios iniciados"
    echo "   - MQTT Broker: localhost:1883"
    echo "   - Notification Service: http://localhost:8085"
    ;;

  "stop")
    echo "Deteniendo servicios..."
    docker-compose down
    echo "✅ Servicios detenidos"
    ;;

  "restart")
    echo "Reiniciando servicios..."
    docker-compose restart
    echo "✅ Servicios reiniciados"
    ;;

  "logs")
    echo "Mostrando logs..."
    docker-compose logs -f
    ;;

  "build")
    echo "Compilando proyecto..."
    mvn clean package -DskipTests
    echo "✅ Proyecto compilado"
    ;;

  "test")
    echo "Ejecutando tests..."
    mvn test
    echo "✅ Tests completados"
    ;;

  "clean")
    echo "Limpiando..."
    docker-compose down -v
    mvn clean
    echo "✅ Limpieza completada"
    ;;

  "status")
    echo "Estado de los servicios:"
    docker-compose ps
    ;;

  "health")
    echo "Verificando salud de los servicios..."
    echo -n "Notification Service: "
    curl -s http://localhost:8085/ping || echo "No disponible"
    ;;

  "help"|*)
    cat << EOF
Uso: ./deploy.sh [comando]

Comandos disponibles:
  start       - Inicia los servicios con Docker Compose
  stop        - Detiene los servicios
  restart     - Reinicia los servicios
  logs        - Muestra logs en tiempo real
  build       - Compila el proyecto Maven
  test        - Ejecuta los tests
  clean       - Limpia los contenedores y compilación
  status      - Muestra el estado de los servicios
  health      - Verifica la salud de los servicios
  help        - Muestra esta ayuda

Ejemplos:
  ./deploy.sh start
  ./deploy.sh logs
  ./deploy.sh test
  ./deploy.sh clean
EOF
    ;;
esac


# Knote - Note Taking Application

Aplicación de toma de notas con soporte para imágenes, desplegada en Kubernetes.

## Características

- Crear y visualizar notas
- Soporte para Markdown
- Upload de imágenes con MinIO
- Almacenamiento persistente con MongoDB
- Desplegada en Kubernetes

## Arquitectura

```
┌─────────────────────────────────────────────────────────────┐
│                     MINIKUBE CLUSTER                         │
│                                                              │
│   ┌─────────────┐     ┌─────────────┐     ┌─────────────┐   │
│   │   Knote     │────▶│   MongoDB   │     │    MinIO    │   │
│   │  (Spring)   │     │  (notas)    │     │  (imágenes) │   │
│   │  Puerto 80  │     │  Puerto     │     │  Puerto     │   │
│   │             │     │   27017     │     │   9000      │   │
│   └─────────────┘     └─────────────┘     └─────────────┘   │
│         │                    ▲                  ▲           │
│         └────────────────────┴──────────────────┘           │
│                    (guarda imágenes)                         │
└─────────────────────────────────────────────────────────────┘
```

## Requisitos

- Java 15+
- Maven
- Docker
- Minikube
- kubectl

## Ejecución Local

### 1. Iniciar MongoDB

```bash
docker run -d --name mongo -p 27017:27017 mongo:6.0
```

### 2. Iniciar MinIO (opcional)

```bash
docker run -d --name minio \
  -p 9000:9000 \
  -p 9001:9001 \
  -e MINIO_ROOT_USER=mykey \
  -e MINIO_ROOT_PASSWORD=mysecret \
  minio/minio server /data --console-address ":9001"
```

### 3. Compilar y Ejecutar

```bash
mvn clean install -DskipTests
mvn spring-boot:run
```

Acceso: http://localhost:8080

## Despliegue en Kubernetes

### 1. Iniciar Minikube

```bash
minikube start --driver=docker
```

### 2. Construir imagen Docker

```bash
docker build -t tav07/knote:1.0.0 .
docker push tav07/knote:1.0.0
```

### 3. Desplegar en Kubernetes

```bash
kubectl apply -f kube/
```

### 4. Obtener URL de la aplicación

```bash
minikube service knote --url
```

## Estructura del Proyecto

```
knote/
├── src/main/java/io/learnk8s/knote/
│   ├── KnoteApplication.java
│   ├── KnoteController.java
│   ├── KnoteConfig.java
│   ├── KnoteProperties.java
│   ├── MinioConfig.java
│   ├── Note.java
│   └── NotesRepository.java
├── src/main/resources/
│   ├── application.properties
│   └── templates/index.ftl
├── kube/
│   ├── mongo.yaml
│   ├── minio.yaml
│   └── knote.yaml
├── Dockerfile
└── pom.xml
```

## Variables de Entorno

| Variable | Default | Descripción |
|----------|---------|-------------|
| `MONGO_URL` | `mongodb://localhost:27017/dev` | URL de conexión MongoDB |
| `MINIO_URL` | `http://localhost:9000` | URL del servidor MinIO |
| `MINIO_ACCESS_KEY` | `mykey` | MinIO access key |
| `MINIO_SECRET_KEY` | `mysecret` | MinIO secret key |

## Capturas de Pantalla

Ver carpeta `images/` para las capturas de:
- Minikube funcionando localmente
- Pods y servicios en Kubernetes
- Aplicación funcionando en el cluster
- Aplicación funcionando localmente
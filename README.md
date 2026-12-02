# smartdrop-support-service

[![CI](https://github.com/smartdrop-w/smartdrop-support-service/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/smartdrop-w/smartdrop-support-service/actions/workflows/ci.yml)

> **SmartDrop - IoT Liquid Monitoring & Quality Management**  
> *UPC - Fundamentos de Arquitectura de Software (1ASI0657, 2026-20)*  
> *Autor Responsable:* **Luis Alonso Huaco Oliva**

---

## Descripción General

Microservicio de soporte técnico e incidencias de SmartDrop. Gestiona alertas críticas de emergencia, tickets de soporte y despacho confiable de notificaciones hacia canales externos.

## Resumen Técnico

| Dato | Valor |
| --- | --- |
| Puerto | `8084` |
| Base de datos | `drop_support_db` (TiDB Cloud Serverless / MySQL 8; perfil `dev` usa H2 en memoria) |
| Stack | Java 21, Spring Boot, Arquitectura Hexagonal / DDD |
| Patrones aplicados | Transactional Outbox (`OutboxEventEntity`, `OutboxEventJpaRepository`, `TransactionalOutboxRelay`), Adapter (`TwilioAdapter`, `ZendeskAdapter`), Repository Adapter |
| Health Probe | `GET /api/v1/health` |
| Swagger UI / OpenAPI | `/swagger-ui/index.html` y `/v3/api-docs` |

## Endpoints Principales

- `/api/v1/support/alerts` (emisión, consulta y seguimiento de alertas críticas)
- `/api/v1/support/management` (creación, atención y cierre de tickets de soporte)

## Variables de Entorno

- `SPRING_PROFILES_ACTIVE`: `dev` (H2 en memoria, por defecto) o `mysql` (TiDB Cloud / MySQL 8).
- `SERVER_PORT` / `PORT`: puerto HTTP del servicio (por defecto `8084`).
- `DATABASE_HOST`, `DATABASE_PORT`, `DATABASE_USER`, `DATABASE_PASSWORD`, `DATABASE_USE_SSL`, `JPA_DDL_AUTO`: conexión a MySQL / TiDB Cloud.

## Ejecución Local, Docker y Pruebas

```powershell
# 1. Arranque local con perfil dev (H2 en memoria)
./mvnw spring-boot:run

# 2. Pruebas unitarias y de integración
./mvnw -B test

# 3. Construcción de imagen Docker
docker build -t smartdrop-support-service:v1.2.0 .
```

## Decisiones Arquitectónicas y Desviaciones (v1.2)

- Transactional Outbox implementado con persistencia atómica en `drop_support_db` (`OutboxEventEntity` + `TransactionalOutboxRelay` con `@Scheduled`), evitando desplegar un broker pesado (Kafka/RabbitMQ) en la VM sin perder confiabilidad de entrega.
- Integraciones externas encapsuladas tras puertos propios mediante `TwilioAdapter` y `ZendeskAdapter` (Arquitectura Hexagonal).

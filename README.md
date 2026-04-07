# Broker Message Service (broker-message-be)

## Descripción General
Este microservicio (`broker-message-be`) está diseñado bajo una arquitectura tolerante a fallos para reintentar operaciones (`Pagos`, `Órdenes` y `Productos`) que hayan fallado en sus origenes correspondientes. Su propósito es funcionar como un "consumidor resolutor" aplicando un esquema de reintentos asíncronos basado en tareas calendarizadas.

El flujo principal, conforme a la arquitectura propuesta, se comporta de la siguiente forma:

1. **Ingreso de Datps (Producer/Kafka):** Un microservicio externo falla al realizar su tarea principal (por ejemplo: falla en crear un pago). Ese servicio emite un mensaje JSON de fallo a un tópico específico en Apache Kafka.
2. **Consumo de Fallos (Listeners):** El `broker-message-be` consume estos tópicos e inmediatamente extrae el mensaje de Kafka para persistirlo en PostgreSQL.
3. **Lectura y Exitosización (Scheduler):** Una tarea Cron (`@Scheduled`) cada 10 segundos consulta las tablas correspondientes en la Base de Datos buscando registros con el estado `PENDING`.
4. **Cadena de Responsabilidades (Retry Flow):** Se reintenta el fallo utilizando el patrón de diseño `Chain of Responsibility`, desencadenando 4 pasos.

## Patrón de Diseño: Chain of Responsibility (Cadena de Responsabilidad)
El núcleo que maneja un registro pendiente está compuesto por 4 eslabones (Handlers) que se evalúan secuencialmente si no hay interrupciones o fallos.

* **Paso A (RestCallHandler):** Envía de nuevo el Payload original mediante una llama REST (`RestTemplate`) al endpoint que generó el problema originalmente. 
* **Paso B (SendEmailHandler):** Si el REST Call fue exitoso, notifica a los implicados a través del envío de un correo electrónico y actualiza el valor equivalente (`sendEmail`) en el payload JSON.
* **Paso C (UpdateDbHandler):** Si el correo se envía correctamente, altera el estado maestro del registro en PostgreSQL para cambiarlo de `PENDING` a `SUCCESS`, marcando también su completitud dentro del payload de respuesta.
* **Paso D (UpdateMongoHandler):** Tras de culminar el éxito en PostgreSQL, el servicio genera un documento a modo de historial final consolidado en **MongoDB** para su archivo, marcando su atributo correspondiente (`updateMongoDb`) como exitoso dentro del payload general.

> **Importante acerca de Manejo de Errores**
> Si _CUALQUIERA_ de los 4 pasos definidos anteriormente llegara a fallar, la excepción es absorbida por la clase principal (`RetryHandler`). Esto causará que la cadena en curso se **destruya**  (no pasará al siguiente nivel), marcando el valor principal en base de datos como `FAILED` y enviando dinámicamente un correo advirtiendo en qué paso exacto falló la secuencia.

## Estructura de Entidades
Se administran 3 entidades segregadas en PostgreSQL que heredan de una misma clase Base:
- `payments_retry_jobs`
- `order_retry_jobs`
- `product_retry_jobs`

La carga de información viaja de manera dinámica dentro de un campo nativo en la base de datos `JSON` y es representado dentro del código local utilizando la clase `RetryPayload.java`.

### Forma del JSON (Payload de Kafka y DB)
```json
{
  "data": {
    "id": "123",
    "name": "Producto 1",
    ...
    "status": "SUCCESS"
  },
  "sendEmail": {
    "status": "SUCCESS",
    "message": "N/A"
  },
  "updateRetryJobs": {
    "status": "SUCCESS",
    "message": "Registro actualizado correctamente"
  },
  "updateMongoDb": {
    "status": "SUCCESS",
    "message": "Registro guardado en MongoDB correctamente"
  }
}
```

## Requisitos de Entorno de Ejecución
- **Java 17+**
- **Spring Boot 3+**
- **Kafka local / Docker (en puerto 9092)**
- **PostgresSQL local (en puerto 5432, base de dtaos: broker_db)**
- **MongoDB local (en puerto 27017, base de datos: broker_db)**

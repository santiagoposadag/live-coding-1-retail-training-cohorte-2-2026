# Sesión de debugging: del clic al render

Flujo: «Confirmar pedido» en la caja (`DRAFT -> PENDING_PAYMENT`). Recorre el navegador, el controlador, el servicio, el dominio, el repositorio y la vuelta hasta el render.

## 1. Arrancar

1. Base de datos, desde la raíz: `docker compose -f docker/compose.yaml up -d --wait`
2. Frontend, en otra terminal: `cd frontend && npm run dev -- --strictPort`
3. VS Code, con la raíz del repositorio abierta: **Run and Debug > Full stack > F5**. Esperar `Started InfrastructureApplication`.

Usar la ventana de Chrome que abre VS Code: es la que está conectada al debugger. Si falta la entrada **Full stack**, ver el [anexo](#anexo-vscodelaunchjson).

## 2. Crear el pedido

En <http://localhost:5173/backoffice/register>, hacer clic en «Crear pedido» **antes** de poner los breakpoints. Así solo se detiene el flujo de confirmación.

## 3. Poner los breakpoints

Cada enlace abre el archivo en su línea; F9 pone el breakpoint. Si el código cambió, buscar la línea por su contenido.

| # | Breakpoint | Línea de código | Qué mirar en **Variables** |
|---|---|---|---|
| 1 | [OrderCard.jsx:29](../frontend/src/components/OrderCard.jsx#L29) | `setOrder(await readData(ACTIONS[action]...` | `action = "confirm"`, `order.status = "DRAFT"` |
| 2 | [api.js:4](../frontend/src/services/api.js#L4) | `const response = await fetch(...` | `method` y `path`: la petición por salir |
| 3 | [OrderController.java:87](../infrastructure/src/main/java/com/example/demo/infrastructure/entrypoints/http/OrderController.java#L87) | `return OrderResponse.of(orderService.apply(...` | `id` y `action`: ya en Java |
| 4 | [OrderService.java:46](../application/src/main/java/com/example/demo/application/order/OrderService.java#L46) | `OrderStatus next = action.apply(...` | `order` leído de la base, en `DRAFT` |
| 5 | [DraftState.java:13](../domain/src/main/java/com/example/demo/domain/order/state/DraftState.java#L13) | `return OrderStatus.PENDING_PAYMENT;` | El dominio decide el estado siguiente |
| 6 | [PostgresOrderRepository.java:71](../infrastructure/src/main/java/com/example/demo/infrastructure/drivenadapters/repository/PostgresOrderRepository.java#L71) | `return jdbcTemplate.update(` | `expected` y `next`, antes del `UPDATE` |
| 7 | [OrderController.java:55](../infrastructure/src/main/java/com/example/demo/infrastructure/entrypoints/http/OrderController.java#L55) | `return new OrderResponse(...` | `allowedActions`: lo que verá el navegador |
| 8 | [api.js:88](../frontend/src/services/api.js#L88) | `return data;` | `data`: el JSON recibido |
| 9 | [OrderCard.jsx:41](../frontend/src/components/OrderCard.jsx#L41) | `<p>Estado: {STATUS_LABELS[order.status]}</p>` | `order.status` nuevo, durante el render |

## 4. Ejecutar

Hacer clic en «Confirmar pedido» y avanzar en orden. **F5** va a la parada siguiente, **F10** ejecuta una línea y **F11** entra al método.

## 5. Evidenciar

- **Base de datos:** en Adminer (<http://localhost:8081>; sistema PostgreSQL, servidor `db`, usuario y clave `customer`, base `customerdb`), ejecutar en la parada 6 y otra vez en la 7. Debe pasar de `DRAFT` a `PENDING_PAYMENT`.
  ```sql
  SELECT id, status FROM customer_order ORDER BY id DESC LIMIT 1;
  ```
- **Red:** en la pestaña Network, `POST .../confirm` queda *pending* con Java pausado y termina en `200`.
- **Consola del backend:** `POST /api/orders/{id}/{action} id=... action=confirm`.
- **Pantalla:** en la parada 9 se ve el estado anterior; al continuar cambian el estado y los botones.

Capturas sugeridas: paradas 1, 5, 6 y 9, y las dos consultas de Adminer.

## Si algo falla

- `ERR_CONNECTION_REFUSED` en el navegador: Vite no está corriendo.
- `The project '...' is not a valid java project`: `projectName` debe ser `com.example-infrastructure`, no `infrastructure`.
- Error de red al hacer clic: comprobar que el backend responde en el puerto 8080 y que la página está en `localhost:5173`, no en `127.0.0.1`.

## Anexo: `.vscode/launch.json`

`.vscode/` está en `.gitignore`, por lo que hay que crear este archivo en cada copia nueva del repositorio.

```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "name": "Backend (Spring Boot)",
      "type": "java",
      "request": "launch",
      "mainClass": "com.example.demo.infrastructure.InfrastructureApplication",
      "projectName": "com.example-infrastructure",
      "console": "internalConsole"
    },
    {
      "name": "Frontend (Chrome)",
      "type": "chrome",
      "request": "launch",
      "url": "http://localhost:5173/backoffice/register",
      "webRoot": "${workspaceFolder}/frontend"
    }
  ],
  "compounds": [
    {
      "name": "Full stack",
      "configurations": ["Backend (Spring Boot)", "Frontend (Chrome)"],
      "stopAll": true
    }
  ]
}
```

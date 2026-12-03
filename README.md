
# Order Management System – Aplicación de SOLID

## 1. Información del equipo

- Grupo: Martes_GR_6 (Calidad de Software, ISWZ3208)
- Integrantes:
  - Javier Arias
  - Julián Torres
  - Miguel Molina

## 2. Objetivo

Mejorar el diseño del proyecto Order Management System mediante
la aplicación de los cinco principios SOLID, conservando su
comportamiento funcional.

## 3. Aplicación de los principios SOLID

| Principio | Violación identificada | Solución implementada | Beneficio obtenido |
|-----------|------------------------|-----------------------|--------------------|
| SRP | `OrderService` hacía tres cosas: procesaba el pedido, armaba el texto de la factura (`generateInvoice`) y enviaba el correo (`sendNotification`). Tenía tres razones distintas para cambiar. | Se extrajo `InvoiceGenerator` (formato de la factura) y `OrderConfirmationNotifier` (mensaje de confirmación). `OrderService` quedó solo coordinando el proceso. | Cambiar el formato de la factura o del correo ya no obliga a tocar el procesamiento del pedido. Cada parte se prueba por separado (escenarios *Invoice format* y *Email confirmation*). |
| OCP | `DiscountCalculator` elegía el porcentaje con una cadena de `if / else if` por tipo de cliente. Para cada descuento nuevo había que modificar el método `finalAmount`. | Se creó la interfaz `DiscountPolicy`, la implementación `CustomerTypeDiscount` y el catálogo `DiscountPolicies`. El calculador recorre las políticas y aplica la que corresponde. El VIP del 20 % se agregó con una sola línea en el catálogo, en un commit aparte (`feat: add VIP discount`), sin tocar `DiscountCalculator`. | Se pueden agregar políticas nuevas sin modificar la lógica de cálculo. Un pedido VIP de 10000 centavos queda en 8000, y siguen iguales los descuentos anteriores (REGULAR: 10000 → 9500; PREMIUM: 20000 → 18000). |
| LSP | El contrato de `Payment` decía que `pay` cobra el monto completo, pero `DeferredPayment` devolvía 0. Por eso `OrderService` preguntaba `instanceof DeferredPayment` y le daba un trato especial. | `Payment` pasó a ser una interfaz con un contrato que las dos modalidades cumplen: `collectNow` devuelve lo que se cobra ahora, un valor entre 0 y el monto. Se eliminó el `instanceof` de `OrderService`. | Cualquier modalidad se puede usar en lugar de otra sin que `OrderService` conozca el tipo concreto. Se conservan las reglas: el pago inmediato cobra 9500 y el diferido cobra 0 en ese momento. |
| ISP | `NotificationService` obligaba a implementar `sendEmail`, `sendSMS` y `sendPush`. `EmailNotification` solo sabe enviar correos y lanzaba `UnsupportedOperationException` en los otros dos. | Se reemplazó por la interfaz `EmailSender`, que tiene solo `sendEmail`. `EmailNotification` la implementa y se eliminó `NotificationService`. Si después se necesita SMS o push, tendrán su propia interfaz. | Ninguna clase ofrece métodos que fallan al llamarlos. `OrderConfirmationNotifier` depende solo de lo que usa, y en las pruebas un emisor falso implementa un único método. |
| DIP | `OrderService` creaba dentro de la clase `new MemoryOrderRepository()` y sus demás dependencias. Dependía de una implementación concreta y no había forma de cambiarla. | Se creó la interfaz `OrderRepository`. `OrderService` recibe el repositorio, el calculador, el generador de facturas y el notificador por constructor, y `Main` arma las dependencias. Se agregó `ListOrderRepository` como repositorio alternativo. | El almacenamiento se cambia sin tocar `OrderService`. Con `ListOrderRepository` se obtienen los mismos resultados, incluido `null` para un pedido inexistente. |

## 4. Verificación funcional

| Comprobación | Resultado (PASS / FAIL) |
|--------------|-------------------------|
| Compilación y ejecución | PASS |
| Ocho pruebas de regresión originales | PASS |
| Descuento VIP del 20 % | PASS |
| Pago inmediato y diferido | PASS |
| Generación de facturas y notificaciones | PASS |
| Funcionamiento con un repositorio alternativo | PASS |

Detalle de cómo se verificó cada punto:

- **Compilación y ejecución:** `java -cp out Main` imprime las mismas cuatro líneas del proyecto original (A01: 9500 cobrado 9500; A02: 18000 cobrado 0).
- **Ocho pruebas originales:** `OrderManagementTest` termina con `Passed: 8`. Solo se adaptó la creación de `OrderService`, que ahora recibe sus dependencias. Las comprobaciones y los valores esperados son los mismos.
- **Escenarios adicionales:** `SolidScenariosTest` termina con `Passed: 14`. Cubre la factura, el correo, el VIP (10000 → 8000), el contrato de pago, el emisor de correo y el repositorio alternativo, incluido el pedido inexistente.

## 5. Conclusión grupal

La mejora más significativa fue aplicar DIP sobre el repositorio, porque se apoya en todo lo anterior. Como `OrderService` ya no crea sus dependencias, se probó el mismo proceso con `ListOrderRepository` sin cambiar una sola línea de su lógica, y se obtuvieron los mismos resultados. También nos dejó la lección de LSP: el `instanceof DeferredPayment` era una señal de que el contrato de `Payment` no era cierto para todas las subclases. Al corregir el contrato, el caso especial desapareció en lugar de esconderse.

## 6. Instrucciones de ejecución

Consultar el archivo GUIA_EJECUCION.md.

Los escenarios adicionales (VIP, contrato de pago, emisor de correo y repositorio alternativo) se ejecutan con `SolidScenariosTest`; los comandos están en la sección 4.1 de la guía.

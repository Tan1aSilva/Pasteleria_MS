# Pastelería Mil Sabores — Plataforma Web Full Stack

Aplicación web de comercio electrónico y gestión administrativa para **Pastelería Mil Sabores**, desarrollada con arquitectura desacoplada (Frontend en React + Vite y Backend REST en Spring Boot con autenticación JWT y base de datos MySQL), desplegada en AWS EC2.

## Arquitectura y Tecnologías

- **Frontend:** React 19, Vite, React Router DOM, React Bootstrap, CSS Modules.
- **Backend:** Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA.
- **Base de Datos:** MySQL 8.
- **Infraestructura:** AWS EC2 (Nginx como proxy inverso y servidor de estáticos).

## Funcionalidades Principales

- **Catálogo y Filtros:** Exploración de productos por categoría, búsqueda por nombre y detalle individual.
- **Carrito y Descuentos:** Gestión de cantidades en `localStorage`, aplicación de cupones promocionales (`FELICES50`), descuento automático por edad (50% mayores de 50 años) y torta gratis de cumpleaños para correos institucionales Duoc UC.
- **Checkout y Boletas:** Generación de órdenes persistidas en base de datos (`PED-XXXX`) con validación de inventario y datos de despacho.
- **Seguimiento de Envíos (`/envios`):** Consulta pública por código de pedido sin requerir sesión (`PED-1001`), reprogramación de fecha de entrega y avance de estados (`Preparando` → `En Camino` → `Entregado`) restringido a roles operativos (`ADMIN` / `VENDEDOR`).
- **Panel Administrativo (`/dashboard`):** Control de acceso basado en roles (RBAC):
  - **ADMIN:** Gestión CRUD de productos, creación de categorías, monitoreo de boletas e ingresos y visualización de usuarios.
  - **VENDEDOR:** Vista de solo consulta sobre catálogo de productos y órdenes emitidas.

## Ejecucion Local (Frontend)

```bash
npm install
npm run dev
# 🛒 Scorpion POS — Punto de venta para tienda (Java + MySQL)

Sistema de escritorio para tiendas, abarrotes, papelerías y minisúpers: ventas con lector de código de barras, cobro con cambio, **ticket** para impresora térmica, inventario, entradas de mercancía, corte de caja y reportes. Hecho en **Java Swing (NetBeans)** con **MySQL**.

> Desarrollado por **Scorpion Security** — San Juan del Río, Querétaro.
> ¿Lo quieres para tu negocio? Lo instalamos y adaptamos a tu medida. 👉 [Contáctanos](#-scorpion-security--trabajos-a-la-medida)

<p align="center">
  <img src="docs/capturas/03_venta.png" alt="Pantalla de venta" width="48%">
  <img src="docs/capturas/04_cobro.png" alt="Cobro" width="48%">
</p>
<p align="center">
  <img src="docs/capturas/05_ticket.png" alt="Ticket" width="30%">
  <img src="docs/capturas/11_corte.png" alt="Corte de caja" width="65%">
</p>

---

## ✨ Funciones

| Módulo | Qué hace |
|---|---|
| **Vender** | Código de barras o búsqueda por nombre (F2), cantidades, cliente, cobro en efectivo con cambio, tarjeta o transferencia (F12). |
| **Ticket** | Logotipo, datos del negocio, IVA desglosado opcional, importe con letra; reimpresión y cancelación de ventas (regresa la existencia). |
| **Productos** | Código de barras, categoría, costo, precio, ganancia, existencia y stock mínimo (en rojo los que hay que surtir). |
| **Entradas** | Compras a proveedores que aumentan existencias y actualizan el costo. |
| **Corte de caja** | Por forma de pago, con fondo inicial y efectivo esperado. |
| **Reportes** | Ventas, más vendidos, stock bajo, entradas y ventas por cajero; exportación a CSV (Excel). |
| **Usuarios** | Roles *Administrador* y *Cajero*, contraseñas cifradas (PBKDF2). |
| **Configuración** | Nombre, dirección, RFC, mensaje y ancho del ticket desde el propio sistema. |

Todas las pantallas se editan de forma **visual** en el diseñador de NetBeans (pestaña *Design*), sin tocar código.

## 🧰 Requisitos

- JDK 17 o superior
- Apache NetBeans (proyecto Ant)
- MySQL 8 o superior
- MySQL Connector/J 9.0.0 (incluido en `lib/`)

## 🚀 Instalación

1. Importa `database/scorpion_pos.sql` en MySQL (crea la base `scorpion_pos` con datos de ejemplo).
2. Edita `db.properties` con tu contraseña de MySQL (déjala vacía si no tienes).
3. Abre la carpeta en NetBeans y ejecuta con **F6**.

**Usuarios de ejemplo:** `admin / admin123` (Administrador) y `cajero / cajero123` (Cajero). Cámbialos en *Mi perfil*.

Instrucciones completas en [LEEME.txt](LEEME.txt).

---

## 🦂 Scorpion Security — Trabajos a la medida

En **Scorpion Security** desarrollamos soluciones tecnológicas para negocios, escuelas y emprendedores:

- 💻 **Sistemas a la medida**: punto de venta para tiendas, farmacias y gimnasios, inventario, cobranza y más (Java, Python, MySQL).
- 📱 **Aplicaciones Android** para tu negocio.
- 🌐 **Proyectos IoT** con ESP32 y Arduino: monitoreo, sensores, domótica y Home Assistant.
- 🤖 **Inteligencia artificial y visión por computadora** (YOLO, OpenCV, TinyML).
- 🛠️ **Soporte técnico** a computadoras y laptops.
- 🎓 **Cursos y asesorías** de programación, IoT e IA.

📍 San Juan del Río, Querétaro (Zona Oriente)
▶️ YouTube: [@AprendamosconScorpionSecurity](https://www.youtube.com/@AprendamosconScorpionSecurity)
🎵 TikTok / Instagram: **@scorpionmarcosanchez**
📂 Más proyectos: [github.com/ScorpionSecurity](https://github.com/ScorpionSecurity)

**¿Quieres este sistema instalado en tu negocio o uno personalizado? Escríbenos por cualquiera de nuestras redes y cotizamos tu proyecto.**

---

<sub>© Scorpion Security — Marco Sánchez. El código se comparte como muestra de portafolio.</sub>

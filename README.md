# FotoLumen

Aplicación de escritorio hecha en **Java**, **JavaFX** y **MySQL** para administrar los clientes y reservas de un estudio fotográfico (sesiones de *Retrato* y *Producto*).

---
## Información del Proyecto

* **Asignatura:** DSY1102 – Programación Orientada a Objetos
* **Integrantes:** Benjamín Marín - Ariel Kopp
* **Sección:** 001D
* **Docente:** Arturo Vargas
* **Variantes asignadas:**
  * **R2:** Máximo 5 solicitudes por cliente (contando todos los estados).
  * **I2:** Estilo visual diferenciado por estado (`Pendiente`, `En proceso`, `Finalizada`) en las filas de la tabla.

## Tecnologías Utilizadas

* **Lenguaje:** Java 21
* **Gestión de dependencias:** Apache Maven
* **Interfaz gráfica:** JavaFX + Scene Builder
* **Base de datos:** MySQL / MySQL Workbench
* **IDE:** IntelliJ IDEA
## ¿Qué permite hacer?

* **Gestión de clientes:** Registrar y listar clientes en MySQL, revisando que el código cumpla el formato (`ENT-XXXX`) y pasándolo a mayúsculas automáticamente.
* **Registro de reservas:** Crear reservas de tipo **Retrato** o **Producto**. El formulario activa o desactiva los campos según el tipo de sesión que elijas.
* **Cálculo automático:** Calcula el valor total y arma el detalle de cada reserva según su tipo, usando herencia y polimorfismo.
* **Buscador en tiempo real:** Filtra la tabla de reservas mientras escribes, buscando por código (`FOT-XXXX`) o por el nombre del cliente.
* **Cambio de estado y eliminación:** Permite actualizar el estado de una reserva (*Pendiente*, *En proceso*, *Finalizada*) o borrarla de la base de datos.
* **Validaciones y alertas:** Revisa los datos antes de guardar y muestra ventanas de aviso si falta algún campo, hay un código repetido o falla la conexión con MySQL.

---

## Estructura del proyecto

El código está separado en paquetes para mantener la interfaz visual ordenada y separada de las consultas SQL:

```text
FotoLumen/
├── pom.xml
└── src/main/
    ├── java/
    │   ├── app/
    │   │   └── App.java                      # Inicia la aplicación y carga la ventana principal
    │   ├── controller/
    │   │   └── MainController.java           # Maneja los botones, formularios, tablas y el buscador
    │   ├── dao/
    │   │   ├── ClienteDAO.java               # Interfaz con las operaciones de clientes
    │   │   ├── ClienteMySQLDAO.java          # Consultas SQL para clientes en MySQL
    │   │   ├── ReservaFotoDAO.java           # Interfaz con las operaciones de reservas
    │   │   ├── ReservaFotoMySQLDAO.java      # Consultas SQL para reservas en MySQL
    │   │   ├── FotoLumenRepository.java      # Conecta el controlador con los DAO y valida duplicados
    │   │   └── PersistenciaException.java    # Excepción propia para errores de base de datos
    │   ├── database/
    │   │   └── ConexionBD.java               # Datos de conexión a MySQL
    │   └── model/
    │       ├── Resumible.java                # Interfaz para obtener el resumen de una reserva
    │       ├── Cliente.java                  # Clase cliente con sus validaciones
    │       ├── ReservaFoto.java              # Clase padre abstracta para las reservas
    │       ├── Retrato.java                  # Clase hija para sesiones de retrato
    │       └── Producto.java                 # Clase hija para sesiones de producto
    └── resources/
        └── view/
            ├── main-view.fxml                # Estructura de la ventana
            └── styles.css                    # Colores y estilos visuales
```

---

## Requisitos

* **Java JDK** 16 o superior
* **Maven**
* **MySQL Server**

---

## Configuración de la base de datos

Ejecuta este script en MySQL Workbench para crear la base de datos `fotolumen`, el usuario del proyecto y las dos tablas:

```sql
CREATE DATABASE IF NOT EXISTS fotolumen;
USE fotolumen;

CREATE USER IF NOT EXISTS 'examen_java'@'localhost' IDENTIFIED BY 'duoc2026';
GRANT ALL PRIVILEGES ON fotolumen.* TO 'examen_java'@'localhost';
FLUSH PRIVILEGES;

CREATE TABLE cliente (
    codigo VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE reserva_foto (
    codigo VARCHAR(20) PRIMARY KEY,
    tipo VARCHAR(30) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    cant_sesiones INT NOT NULL,
    estado VARCHAR(30) NOT NULL,
    cliente_codigo VARCHAR(20) NOT NULL,
    locacion VARCHAR(100) NULL,
    cant_personas INT NULL,
    cant_productos INT NULL,
    requiere_edicion BOOLEAN NULL,
    FOREIGN KEY (cliente_codigo) REFERENCES cliente(codigo)
);
````
## Configuración de la base de datos

![Diagrama de Clases FotoLumen](docs/diagrama-clases.png)
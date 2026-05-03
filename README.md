# Piltimer 💊

Piltimer es una aplicación de escritorio desarrollada en Java diseñada para ayudar a los usuarios a gestionar sus medicamentos de forma eficiente. Permite programar alarmas, llevar un historial de tomas y mantener un catálogo de medicamentos personalizado con una interfaz moderna inspirada en macOS.

## ✨ Características

- 📅 **Gestión de Medicamentos**: Añade, edita y elimina medicamentos de tu catálogo.
- 🔔 **Sistema de Alarmas**: Notificaciones visuales para recordarte cuándo tomar tu dosis.
- 📊 **Historial y Estadísticas**: Visualiza tu cumplimiento semanal y el historial detallado de tomas.
- 👤 **Perfil de Usuario**: Personalización de datos básicos para el seguimiento.
- 🎨 **Interfaz Moderna**: Diseño minimalista y limpio con estilos CSS personalizados.

## 🛠️ Requisitos

- **Java JDK 17** o superior.
- **Maven 3.6** o superior.
- **MySQL 8.0** o superior.

## 🚀 Instalación y Configuración

Sigue estos pasos para poner en marcha el proyecto sin errores:

### 1. Clonar el repositorio
```bash
git clone https://github.com/TU_USUARIO/Piltimer.git
cd Piltimer
```

### 2. Configurar la Base de Datos
1. Asegúrate de tener MySQL instalado y en ejecución.
2. Crea una base de datos llamada `piltimer_db`.
3. Ejecuta el script SQL de inicialización (si se proporciona) o asegúrate de que las tablas necesarias estén creadas.

### 3. Configurar Credenciales
Abre el archivo `src/main/java/com/piltimer/db/DatabaseConnection.java` y actualiza la contraseña de tu base de datos local:

```java
private static final String DB_PASS = "TU_CONTRASEÑA_AQUÍ";
```

### 4. Compilar y Ejecutar
Usa Maven para compilar y ejecutar la aplicación:

```bash
mvn clean install
mvn exec:java -Dexec.mainClass="com.piltimer.App"
```

## 📂 Estructura del Proyecto

- `src/main/java`: Código fuente Java organizado por paquetes (db, service, views).
- `src/main/resources`: Recursos del sistema como hojas de estilo CSS e imágenes.
- `pom.xml`: Configuración de dependencias de Maven.

---
Desarrollado con ❤️ para mejorar la adherencia al tratamiento médico.

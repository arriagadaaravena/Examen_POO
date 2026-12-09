# EcoPrint - Sistema de Gestión de Órdenes de Impresión

## 1. Descripción del proyecto

EcoPrint es un centro de impresión que presenta dificultades
para organizar y gestionar sus órdenes de trabajo.

Para solucionar este problema, se desarrolló una aplicación
de escritorio que permite registrar, consultar, editar y
eliminar órdenes de impresión de documentos y afiches,
calcular sus valores y almacenar la información en una
base de datos MySQL.

El proyecto fue desarrollado para la asignatura de
Programación Orientada a Objetos de Duoc UC.

## 2. Tecnologías utilizadas

- Java 21.
- IntelliJ IDEA.
- JavaFX.
- Scene Builder.
- Maven.
- MySQL.
- MySQL Workbench.
- JDBC.
- FXML y CSS.
- Git y GitHub.

## 3. Funcionalidades del sistema

- Registro de órdenes de impresión.
- Selección de clientes existentes.
- Registro de nuevos clientes.
- Listado de órdenes mediante TableView.
- Búsqueda por código de orden o nombre del cliente.
- Edición de órdenes existentes.
- Eliminación de órdenes previa confirmación.
- Cálculo automático del valor de impresión.
- Validación de los datos ingresados.
- Cambio de estado de las órdenes.
- Persistencia de información en MySQL.

## 4. Reglas de negocio

### Documentos

- Cantidad de copias: entre 1 y 100.
- Cantidad de páginas: entre 1 y 500.
- Impresión en blanco y negro: $50 por página.
- Impresión a color: $150 por página.

Valor total = copias x páginas x tarifa.

### Afiches

- Cantidad de copias: entre 1 y 100.
- Tamaño A3: $2.000.
- Tamaño A2: $3.500.
- Acabado mate: sin recargo.
- Acabado brillante: recargo de $500.

Valor total = copias x (tarifa + recargo).

### Estados de las órdenes

Las órdenes avanzan de manera secuencial:

Pendiente → En proceso → Finalizada.

Toda orden nueva comienza en estado Pendiente.
Las órdenes finalizadas no pueden editarse,
eliminarse ni avanzar nuevamente de estado.

## 5. Arquitectura del proyecto

El proyecto utiliza el patrón MVC (Modelo, Vista,
Controlador), junto con DAO y Repository para separar
las responsabilidades de la aplicación.

- **Model:** contiene las clases Cliente, OrdenImpresion
  (abstracta), Documento, Afiche y la interfaz Resumible.

- **DAO:** contiene las interfaces de acceso a datos,
  sus implementaciones MySQL y PersistenciaException.

- **Database:** contiene la clase ConexionBD,
  encargada de establecer la conexión mediante JDBC.

- **Repository:** centraliza las operaciones de acceso
  a datos y las reglas de negocio.

- **Controladores:** HelloController y
  VentanaSecundariaController gestionan la interacción
  entre las vistas y el sistema.

- **Resources:** contiene las vistas FXML y la hoja
  de estilos CSS.

- **SQL:** contiene el script de creación de la base
  de datos y sus registros iniciales.

- **Docs:** contiene los diagramas del proyecto.

## 6. Programación Orientada a Objetos

Durante el desarrollo se aplicaron los siguientes
conceptos:

- Encapsulamiento.
- Abstracción.
- Herencia.
- Polimorfismo.
- Interfaces.
- Sobrescritura de métodos.
- Sobrecarga de métodos.
- Manejo de excepciones.
- Colecciones de objetos.

## 7. Instalación y configuración

### Requisitos previos

- Java JDK 21.
- IntelliJ IDEA.
- Maven.
- MySQL Server.
- MySQL Workbench.

### Paso 1: Clonar el repositorio

```bash
git clone https://github.com/arriagadaaravena/Examen_POO.git
```

Abrir el proyecto en IntelliJ IDEA y esperar que Maven
descargue las dependencias correspondientes.

### Paso 2: Crear la base de datos

Abrir MySQL Workbench con una cuenta de administrador
y ejecutar el archivo:

[Script de base de datos](sql/ecoprint.sql)

El script está destinado a una instalación inicial
y permite crear la base de datos ecoprint, sus tablas,
restricciones y registros ficticios.

Las tablas utilizadas son:

- cliente
- orden
- documento
- afiche

### Paso 3: Configurar el usuario MySQL

Desde una conexión de administrador, crear el usuario
de la aplicación si todavía no existe y asignar los
permisos correspondientes:

```sql
CREATE USER IF NOT EXISTS 'alumno_java'@'localhost'
IDENTIFIED BY 'TU_CONTRASEÑA';

GRANT SELECT, INSERT, UPDATE, DELETE
ON ecoprint.*
TO 'alumno_java'@'localhost';

COMMIT;
```

Reemplazar TU_CONTRASEÑA por una contraseña local.

### Paso 4: Configurar la conexión JDBC

Abrir la clase ConexionBD.java, ubicada en el paquete
cl.duoc.ecoprint.database.

Configurar los siguientes datos:

```java
private static final String URL =
        "jdbc:mysql://localhost:3306/ecoprint";

private static final String USUARIO = "alumno_java";

private static final String CLAVE = "TU_CONTRASEÑA";
```

La contraseña debe coincidir con la configurada
para el usuario de MySQL.

Por seguridad, no se incluyen contraseñas personales
en el repositorio.

### Paso 5: Ejecutar la aplicación

1. Verificar que MySQL Server esté funcionando.
2. Abrir el proyecto en IntelliJ IDEA.
3. Ejecutar la clase Launcher.java.
4. Comprobar que las órdenes iniciales aparezcan
   en la ventana principal.

## 8. Diagramas del proyecto

### Diagrama de clases UML

Representa las clases, atributos, métodos, interfaces
y relaciones utilizadas en el sistema.

[Ver diagrama UML](docs/UML_EcoPrint.svg)

### Modelo Entidad-Relación (MER)

Representa las entidades y relaciones correspondientes
al diseño de la base de datos.

[Ver MER](docs/MER_EcoPrint.jpeg)

## 9. Pruebas realizadas

Se realizaron pruebas funcionales para verificar:

- Conexión con la base de datos MySQL.
- Carga de registros iniciales.
- Registro de documentos y afiches.
- Registro de nuevos clientes.
- Edición de órdenes.
- Eliminación y confirmación de eliminación.
- Búsqueda por código y nombre del cliente.
- Cálculo de valores.
- Validación de códigos duplicados.
- Validación de campos y rangos permitidos.
- Cambio secuencial de estados.
- Bloqueo de órdenes finalizadas.
- Persistencia de los datos al cerrar y volver
  a ejecutar la aplicación.

Todos los datos utilizados son ficticios y fueron
creados con fines académicos.

## 10. Información académica

- **Institución:** Duoc UC.
- **Asignatura:** Desarrollo Orientado a Objetos.
- **Profesor:** Arturo Vargas Reyes
- **Proyecto:** EcoPrint.
- **Año:** 2026.
- **Integrantes:** Abigail Arriagada y Josefa Maureira
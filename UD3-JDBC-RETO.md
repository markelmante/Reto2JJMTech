# UD3-JDBC-RETO --- JJMTech

## 1. Datos del proyecto

-   **Proyecto:** JJMTech --- Tienda de productos deportivos
-   **Unidad:** UD3 --- Acceso a Datos
-   **Laboratorio:** Laboratorio 1. Conexión JDBC con la base de datos
    del RETO
-   **Sistema gestor:** MySQL
-   **Base de datos:** `jjmtech`
-   **Tabla principal:** `productos`
-   **Tabla relacionada:** `categorias`
-   **Lenguaje:** Java
-   **Tecnología de acceso:** JDBC
-   **Controlador:** MySQL Connector/J

## 2. Objetivo

El objetivo de este laboratorio es conectar la aplicación Java JJMTech
con la base de datos MySQL y recuperar información real mediante
consultas JDBC.

Se utilizan conexiones, sentencias `PreparedStatement`, resultados
`ResultSet` y cierre automático de recursos mediante
`try-with-resources`.

## 3. Configuración de JDBC

El proyecto utiliza MySQL como sistema gestor de bases de datos y MySQL
Connector/J como controlador JDBC.

La clase `ConexionBD.java` centraliza la configuración y proporciona el
método:

``` java
public static Connection getConexion() throws SQLException
```

Este método devuelve una conexión a la base de datos `jjmtech`.

**Seguridad:** las credenciales de acceso no deben incluirse en este
documento ni subirse al repositorio compartido. Deben configurarse
localmente o mediante variables de entorno/archivo de configuración
excluido del repositorio.

## 4. Tablas seleccionadas

### 4.1. Tabla `productos`

Es la tabla principal de la tienda. Contiene los datos de los productos:

  -----------------------------------------------------------------------
  Campo                               Descripción
  ----------------------------------- -----------------------------------
  `id_producto`                       Identificador del producto (clave
                                      primaria)

  `nombre_producto`                   Nombre del producto

  `precio_compra`                     Precio de compra

  `precio_venta`                      Precio de venta

  `stock_disponible`                  Unidades disponibles

  `stock_minimo`                      Nivel mínimo de existencias

  `categoria`                         Campo de texto de categoría
                                      conservado de la estructura inicial

  `id_categoria`                      Identificador relacionado con la
                                      tabla `categorias` (clave foránea)
  -----------------------------------------------------------------------

### 4.2. Tabla `categorias`

Contiene las categorías de los productos:

  Campo                Descripción
  -------------------- ------------------------------------------------
  `id_categoria`       Identificador de la categoría (clave primaria)
  `nombre_categoria`   Nombre de la categoría

La relación entre ambas tablas se realiza mediante
`productos.id_categoria` y `categorias.id_categoria`.

La columna de texto `productos.categoria` se conserva en la base de
datos para mantener los datos y la compatibilidad con el modelo Java
utilizado en este proyecto.

## 5. Consultas JDBC realizadas

Las consultas se encuentran en la clase `ProductosDAO.java`.

### 5.1. Recuperar todos los productos

``` sql
SELECT * FROM productos;
```

El método `listar()` ejecuta la consulta, recorre el `ResultSet` y
construye una lista de objetos `Productos`.

### 5.2. Buscar un producto por identificador

``` sql
SELECT * FROM productos WHERE id_producto = ?;
```

El método `buscarPorId(int id)` utiliza `PreparedStatement` para asignar
el identificador al parámetro. Devuelve el producto encontrado o `null`
si no existe.

### 5.3. Buscar productos por nombre

``` sql
SELECT * FROM productos WHERE nombre_producto LIKE ?;
```

El método `buscarPorNombre(String nombre)` utiliza `PreparedStatement` y
añade comodines `%` para permitir búsquedas parciales.

Por ejemplo, buscar `Camiseta` permite encontrar nombres que contengan
ese texto.

### 5.4. Consulta de productos y categorías mediante JOIN

``` sql
SELECT
    p.id_producto,
    p.nombre_producto,
    p.precio_venta,
    p.stock_disponible,
    c.nombre_categoria
FROM productos p
INNER JOIN categorias c
    ON p.id_categoria = c.id_categoria;
```

El método `listarProductosConCategoria()` combina la información de las
dos tablas y muestra el nombre de la categoría asociada a cada producto.

### 5.5. Inserción utilizada por la aplicación

Aunque la inserción no es un requisito de este laboratorio, el proyecto
conserva el método `insertar(Productos p)` para la funcionalidad de la
tienda. La categoría indicada debe existir en la tabla `categorias` para
que pueda obtenerse su identificador relacionado.

## 6. Gestión de recursos y errores

Las operaciones JDBC utilizan `try-with-resources` para cerrar
automáticamente:

-   `Connection`
-   `PreparedStatement`
-   `ResultSet`

Los métodos propagan `SQLException` para que la aplicación pueda
informar de los errores de acceso a la base de datos.

La aplicación también comprueba si una búsqueda devuelve resultados. Si
no se encuentra un producto por ID, el método devuelve `null`; si una
búsqueda por nombre o una consulta general no devuelve filas, se muestra
un mensaje indicando que no hay resultados.

## 7. Pruebas de funcionamiento

La clase `Main.java` ofrece un menú para ejecutar las comprobaciones:

  -----------------------------------------------------------------------
  Opción                              Prueba
  ----------------------------------- -----------------------------------
  1                                   Insertar producto (funcionalidad
                                      adicional del proyecto)

  2                                   Recuperar y mostrar todos los
                                      productos

  3                                   Buscar un producto por ID

  4                                   Buscar productos por nombre

  5                                   Consultar productos con sus
                                      categorías mediante JOIN

  6                                   Comprobar la conexión JDBC

  0                                   Salir y generar los archivos XML y
                                      JSON (funcionalidad adicional)
  -----------------------------------------------------------------------

### Evidencias que se deben adjuntar

Añadir capturas de pantalla de las pruebas realizadas:

-   [ ] Conexión correcta con MySQL (opción 6).
-   [ ] Listado de productos (opción 2).
-   [ ] Búsqueda de un producto existente por ID (opción 3).
-   [ ] Búsqueda por nombre con resultados (opción 4).
-   [ ] Búsqueda por nombre sin resultados (opción 4).
-   [ ] Consulta de productos y categorías mediante JOIN (opción 5).
-   [ ] Comprobación del comportamiento cuando la conexión falla.

**Nota sobre la prueba de error de conexión:** debe realizarse de forma
controlada, por ejemplo, deteniendo temporalmente el servicio MySQL o
utilizando una configuración de conexión de prueba incorrecta. Después
se debe restaurar la configuración correcta.

## 8. Problemas encontrados y soluciones

Durante el desarrollo se encontraron los siguientes problemas:

1.  **Controlador JDBC no disponible:** apareció el error
    `No suitable driver found`. Se solucionó incorporando MySQL
    Connector/J a las bibliotecas del proyecto.
2.  **Columnas inexistentes:** las consultas Java utilizaban campos que
    todavía no estaban creados en la tabla `productos`. Se actualizó la
    estructura de la tabla para incorporar precios, existencias y
    categoría.
3.  **Parámetros SQL sin asignar:** apareció el error
    `No value specified for parameter`. Se revisó la correspondencia
    entre los signos `?` de la consulta y las llamadas `set...()` de
    `PreparedStatement`.
4.  **Modo de actualización segura de MySQL:** MySQL Workbench rechazó
    una actualización sin condición sobre una columna clave. Se añadió
    una condición basada en `id_producto`.
5.  **Formato de salida de productos:** apareció
    `IllegalFormatConversionException` en `Productos.toString()`. Se
    corrigieron los especificadores de formato para distinguir valores
    enteros y decimales.
6.  **Relación entre productos y categorías:** se añadió la tabla
    `categorias`, la columna `id_categoria` en `productos` y una clave
    foránea para poder realizar la consulta `INNER JOIN`.

## 9. Conclusión

La aplicación JJMTech dispone de una conexión JDBC centralizada con
MySQL y de consultas para recuperar todos los productos, buscar por
identificador, realizar búsquedas parciales por nombre y combinar
productos con sus categorías mediante `INNER JOIN`.

Las pruebas y capturas indicadas en este documento deben completarse con
los resultados obtenidos al ejecutar la aplicación en el entorno local.

## 10. Archivos principales del proyecto

-   `ConexionBD.java`: configuración y creación de conexiones JDBC.
-   `Productos.java`: modelo de datos de producto.
-   `ProductosDAO.java`: consultas y acceso a la tabla de productos.
-   `Main.java`: menú para ejecutar las pruebas.
-   `GeneradorXML.java` y `GeneradorJSON.java`: funcionalidades
    adicionales de exportación, no exigidas en este laboratorio.

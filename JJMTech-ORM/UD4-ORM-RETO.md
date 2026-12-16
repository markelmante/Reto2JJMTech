# UD4-ORM-RETO — JJMTech

## 1. Datos del proyecto

- **Proyecto:** JJMTech — Tienda de productos deportivos
- **Unidad:** UD4 — Acceso a Datos
- **Laboratorio:** Laboratorio 2. Persistencia y operaciones CRUD mediante ORM en el RETO
- **Sistema gestor:** MySQL (base de datos `jjmtech`, la misma del laboratorio JDBC)
- **Tecnología ORM:** JPA (Jakarta Persistence 3.2) + Hibernate 7.4
- **Gestión de dependencias:** Maven (`pom.xml`)
- **Entidad principal:** `Producto` → tabla `productos`
- **Entidad relacionada:** `Categoria` → tabla `categorias`
- **Carpeta del proyecto:** `JJMTech-ORM/`

## 2. Objetivo

Sustituir el acceso JDBC manual del laboratorio anterior por una capa de persistencia ORM. Ahora la aplicación trabaja con objetos `Producto` y `Categoria`, y Hibernate genera el SQL: no hay `PreparedStatement` ni `ResultSet`, y el CRUD básico no lleva ninguna sentencia SQL escrita a mano.

## 3. Configuración del ORM (Tarea 1)

### 3.1. Dependencias (`pom.xml`)

Es el mismo `pom.xml` del laboratorio de la biblioteca, con cuatro dependencias:

| Dependencia | Para qué |
|---|---|
| `hibernate-core` 7.4.15.Final | Motor ORM. Trae la API de JPA (`jakarta.persistence`) y el resto de librerías |
| `mysql-connector-j` | Conector JDBC de MySQL, que Hibernate usa por debajo |
| `h2` (solo test) | Base de datos en memoria para los test |
| `junit-jupiter` (solo test) | Ejecutar `TiendaServiceTest` |

### 3.2. Conexión (`src/META-INF/persistence.xml`)

- Unidad `jjmtech`: MySQL, `jdbc:mysql://localhost:3306/jjmtech`.
- `hibernate.hbm2ddl.auto = validate`: la base de datos ya existe, así que Hibernate solo **comprueba** que las entidades coinciden con las tablas. Nunca se usa `create` porque borraría los productos.
- `hibernate.show_sql = true`: se ve en la consola el SQL que genera Hibernate.
- Unidad `jjmtech-test`: H2 en memoria para los test. No toca MySQL.

### 3.3. Credenciales

Igual que en el laboratorio de la biblioteca, la URL, el usuario y la contraseña están en `persistence.xml` y se repiten en `PruebaConexion` para la conexión JDBC directa. Son las credenciales del entorno local de prácticas; en un entorno real se sacarían del repositorio (por ejemplo, con variables de entorno).

### 3.4. Puesta en marcha en Eclipse

1. Restaurar la base de datos con `JJMTech/docs/bbdd/JJMTech.sql` (MySQL Workbench).
2. **File → Import → Maven → Existing Maven Projects** → carpeta `JJMTech-ORM`.
3. Esperar a que Maven descargue las dependencias. Si sale una X roja: clic derecho → **Maven → Update Project**.
4. Si el usuario o la contraseña de MySQL son otros, cambiarlos en `persistence.xml` y en `PruebaConexion`.
5. Ejecutar `PruebaConexion`: debe mostrar `OK: mapeo validado contra la base de datos`.

## 4. Entidades y mapeo (Tarea 2)

### 4.1. `Producto` → `productos`

| Atributo Java | Tipo | Columna | Anotaciones |
|---|---|---|---|
| `id` | `Integer` | `id_producto` | `@Id`, `@GeneratedValue(IDENTITY)`, `@Column` |
| `nombre` | `String` | `nombre_producto` | `@Column(nullable = false, length = 100)` |
| `precioCompra` | `BigDecimal` | `precio_compra` | `@Column(precision = 10, scale = 2)` |
| `precioVenta` | `BigDecimal` | `precio_venta` | `@Column(precision = 10, scale = 2)` |
| `stockDisponible` | `Integer` | `stock_disponible` | `@Column` |
| `stockMinimo` | `Integer` | `stock_minimo` | `@Column` |
| `categoriaTexto` | `String` | `categoria` | `@Column(length = 100)` |
| `categoria` | `Categoria` | `id_categoria` (FK) | `@ManyToOne(fetch = LAZY)`, `@JoinColumn(name = "id_categoria")` |

### 4.2. `Categoria` → `categorias`

| Atributo Java | Tipo | Columna | Anotaciones |
|---|---|---|---|
| `id` | `Integer` | `id_categoria` | `@Id`, `@GeneratedValue(IDENTITY)`, `@Column` |
| `nombre` | `String` | `nombre_categoria` | `@Column(nullable = false, unique = true)` |
| `productos` | `List<Producto>` | *(FK en productos)* | `@OneToMany(mappedBy = "categoria")` |

### 4.3. Relación

- **Categoria 1 — N Producto.**
- **Lado propietario:** `Producto`, porque su tabla tiene la clave ajena `id_categoria` (`@JoinColumn`).
- **Lado inverso:** `Categoria`, con `mappedBy = "categoria"`: el nombre del **atributo** de `Producto`, no de la columna.
- Las dos relaciones son **LAZY**. Las consultas que devuelven productos para mostrarlos usan `JOIN FETCH p.categoria` para evitar `LazyInitializationException` al cerrar el `EntityManager`.

### 4.4. Decisiones de mapeo

- Los `DECIMAL(10,2)` se mapean con **`BigDecimal`** y no con `double`: así no se pierden céntimos, y `validate` acepta el tipo.
- `Integer` en vez de `int`, porque las columnas de stock admiten `NULL`.
- La columna de texto `categoria` viene de la estructura inicial (UD3). Se mantiene y `Producto.setCategoria(...)` la rellena sola con el nombre de la categoría, para que no se contradiga con `id_categoria`.

## 5. Arquitectura (Tarea 6)

```
Main (consola)          → interacción con el usuario: lee datos, muestra resultados y errores
TiendaService           → reglas de negocio y transacciones (begin / commit / rollback / close)
ProductoRepository
CategoriaRepository     → persistencia: persist, find, remove y consultas JPQL
MySQL jjmtech
```

| Paquete | Clases |
|---|---|
| `jjmtech.orm` | `Main`, `PruebaConexion` |
| `jjmtech.orm.modelo` | `Producto`, `Categoria`, `ProductosPorCategoria` (record del informe), `NuevoProducto` (record) |
| `jjmtech.orm.repositorio` | `ProductoRepository`, `CategoriaRepository` |
| `jjmtech.orm.servicio` | `TiendaService`, `TiendaException` |
| `jjmtech.orm.util` | `JPAUtil` |

Los repositorios reciben un `EntityManager` ya abierto y **no** hacen commit. Así el servicio puede usar varios repositorios dentro de una misma transacción (Tarea 5).

## 6. Operaciones CRUD (Tarea 3)

| Operación | Método del servicio | Cómo lo hace el ORM |
|---|---|---|
| CREATE | `altaProducto(...)` | `em.persist(producto)`. El id lo genera MySQL (`IDENTITY`) y Hibernate lo copia al objeto |
| READ (todos) | `listarProductos()` | `SELECT p FROM Producto p LEFT JOIN FETCH p.categoria ORDER BY p.id` |
| READ (por id) | `buscarProducto(id)` | JPQL `WHERE p.id = :id` con `JOIN FETCH` |
| UPDATE | `modificarPrecios(id, compra, venta)` | El producto está **gestionado**: se cambian los setters y al hacer `commit` Hibernate lanza el `UPDATE` (dirty checking). No hay método `update` |
| DELETE | `eliminarProducto(id)` | `em.find(...)` y `em.remove(...)` |
| COUNT | `contarProductos()` | `SELECT COUNT(p) FROM Producto p` (devuelve `Long`) |

## 7. Consultas y relaciones (Tarea 4)

| Funcionalidad | Método | Mecanismo |
|---|---|---|
| Productos de una categoría (objetos asociados) | `productosDeCategoria(id)` | Navega la relación `categoria.getProductos()` con el `EntityManager` abierto |
| Búsqueda por atributo significativo | `buscarPorNombre(texto)` | `WHERE LOWER(p.nombre) LIKE :patron` (búsqueda parcial, parámetro con nombre) |
| Modificar información relacionada | `cambiarCategoria(idProducto, idCategoria)` | `producto.setCategoria(nueva)` y dirty checking |
| Venta (regla de stock) | `venderUnidades(id, unidades)` | Resta stock si hay suficiente |
| Productos que hay que reponer | `productosBajoMinimo()` | `WHERE p.stockDisponible <= p.stockMinimo` |
| Informe por categoría | `informeProductosPorCategoria()` | `SELECT new ...ProductosPorCategoria(c.nombre, COUNT(p), SUM(p.stockDisponible)) FROM Categoria c LEFT JOIN c.productos p GROUP BY ...` |
| Borrar categoría | `eliminarCategoria(id)` | Solo si `categoria.getProductos().isEmpty()` |

### Reglas de negocio (en `TiendaService`)

1. El nombre del producto es obligatorio.
2. Precios y stock no pueden ser negativos.
3. El precio de venta no puede ser menor que el de compra.
4. Todo producto nuevo pertenece a una categoría existente.
5. No se pueden vender más unidades de las que hay en stock.
6. El nombre de una categoría no se repite (sin distinguir mayúsculas).
7. No se puede borrar una categoría que tiene productos.

Si una regla no se cumple se lanza `TiendaException`, y la consola la muestra como `NO PERMITIDO: ...`.

## 8. Operación transaccional (Tarea 5)

**Operación:** `altaCategoriaConProductos(nombre, productos)` abre una categoría nueva en la tienda junto con sus productos iniciales. Son varias modificaciones relacionadas: 1 `INSERT` en `categorias` y N en `productos`. **O se guardan todas o ninguna.**

```java
EntityManager em = emf.createEntityManager();
EntityTransaction tx = em.getTransaction();
try {
    tx.begin();                          // 1. iniciar
    categorias.guardar(categoria);       // 2. INSERT categoria
    em.flush();
    for (...) {
        validarProducto(...);            //    regla de negocio DENTRO de la transaccion
        productos.guardar(producto);     //    INSERT producto
        em.flush();
    }
    tx.commit();                         // 3. confirmar
} catch (RuntimeException e) {
    if (tx.isActive()) tx.rollback();    // 4. revertir
    throw e;
} finally {
    em.close();                          // 5. liberar recursos
}
```

`em.flush()` envía los `INSERT` a MySQL en ese momento (se ven en la consola), pero todavía no están confirmados. Si un producto falla, el `rollback` deshace también los anteriores y la categoría.

**Demostración (opción 15 del menú y test `t5_2`):** se intenta crear la categoría *Natacion* con tres productos. El tercero, *Banador*, tiene un precio de venta (5.00) menor que el de compra (9.00). Se cuentan productos y categorías antes y después, y deben coincidir:

```
ANTES  -> productos: 17 | categorias: 9
ERROR en la transaccion: El precio de venta (5.00) no puede ser menor que el de compra (9.00)
Se ha hecho ROLLBACK.
DESPUES -> productos: 17 | categorias: 9
OK: la base de datos no conserva modificaciones parciales.
```

## 9. Comprobación de funcionamiento

### 9.1. Consola (`Main`)

| Opción | Prueba |
|---|---|
| 1 | Listar productos con su categoría |
| 2 | Buscar producto por id (existente e inexistente) |
| 3 | Alta de producto (muestra el id generado) |
| 4 | Modificar precios (UPDATE por dirty checking) |
| 5 | Eliminar producto |
| 6 | Contar productos |
| 7 / 8 | Categorías y productos de una categoría |
| 9 | Buscar por nombre (con y sin resultados) |
| 10 | Cambiar la categoría de un producto |
| 11 | Vender unidades (error si no hay stock) |
| 12 | Productos bajo stock mínimo |
| 13 | Informe de productos por categoría |
| 14 | Alta de categoría con productos (transacción correcta) |
| 15 | Demostración de transacción fallida (rollback) |
| 16 | Eliminar categoría (error si tiene productos) |

### 9.2. Test automáticos (`test/jjmtech/orm/TiendaServiceTest.java`)

Usan H2 en memoria con los mismos 17 productos y 9 categorías, más la categoría *Ciclismo* sin productos para probar el `LEFT JOIN`. Antes de cada test se recrean los datos. Se ejecutan con clic derecho en la carpeta `test` → **Run As → JUnit Test**.

| Test | Comprueba |
|---|---|
| `t1_1` | El ORM lee los datos existentes |
| `t2_1` | Producto tiene su Categoria como objeto |
| `t3_1` – `t3_7` | CRUD + COUNT, id generado, errores (categoría inexistente, precio incorrecto, id inexistente) |
| `t4_1` – `t4_6` | Relaciones, búsqueda, cambio de categoría, regla de stock, borrado de categoría, informe |
| `t5_1` | Transacción correcta |
| `t5_2` | Transacción fallida: rollback sin cambios parciales |
| `t5_3` | Categoría repetida: no se guarda nada |

### 9.3. Evidencias (capturas en `evidencias/`)

- [ ] `PruebaConexion`: mapeo validado (paso 1 y 2 OK).
- [ ] Error de conexión: `Main` con MySQL parado o con una contraseña incorrecta en `persistence.xml` (después se restaura).
- [ ] Opción 1: listado de productos.
- [ ] Opción 3: alta con el id generado y el `insert` de Hibernate en la consola.
- [ ] Opción 4: cambio de precios y el `update` en la consola.
- [ ] Opción 5 y 6: borrado y recuento.
- [ ] Opción 8 y 9: productos de una categoría y búsqueda sin resultados.
- [ ] Opción 11 con más unidades que el stock: `NO PERMITIDO`.
- [ ] Opción 15: transacción fallida y rollback.
- [ ] Workbench: `SELECT * FROM productos` después de los cambios.
- [ ] JUnit: 18 test en verde.

## 10. Problemas encontrados y soluciones

1. **Tipos `DECIMAL` y `validate`:** si los precios se mapean como `double`, Hibernate espera una columna `float/double` y no arranca. Se usa `BigDecimal` con `precision = 10, scale = 2`.
2. **`LazyInitializationException`:** la categoría es LAZY y `toString()` la usa después de cerrar el `EntityManager`. Se soluciona con `JOIN FETCH p.categoria` en las consultas que devuelven productos.
3. **`mappedBy`:** debe llevar el nombre del atributo (`categoria`), no el de la columna (`id_categoria`).
4. **Columna de texto `categoria` duplicada:** la tabla conserva el nombre de la categoría como texto además de la FK. `setCategoria(...)` rellena las dos para que no se desincronicen.
5. **Credenciales:** se dejan en `persistence.xml` como en el laboratorio de clase, porque son las del entorno local de prácticas.
6. **Datos que no cumplen las reglas:** el producto 16 (*Pepe*) tiene venta 20.00 < compra 120.00. Las reglas se aplican en las altas y modificaciones. Para cambiar sus precios hay que corregirlos.
7. **Ver el rollback:** sin `em.flush()` los `INSERT` se quedan en memoria hasta el commit y no se aprecia que se deshacen. Con `flush()` se ve en la consola que llegan a MySQL y que el rollback los revierte.

## 11. Conclusión

La aplicación JJMTech dispone de una capa de persistencia ORM con JPA + Hibernate sobre la base de datos del RETO. Mapea `Producto` y `Categoria` con su relación N:1, hace el CRUD completo sin SQL manual, consulta y modifica información relacionada respetando las reglas de negocio y ejecuta una operación transaccional que se revierte por completo si falla.
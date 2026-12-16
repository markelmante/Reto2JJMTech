
package JJMTech;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Genera un archivo XML con los productos de MySQL.
 */
public final class GeneradorXML {

    private GeneradorXML() { }

    /**
     * Genera el archivo XML.
     */
    public static void generar(ProductosDAO dao, Path destino)
            throws SQLException, Exception {

        Document documento = construirDocumento(dao);
        guardar(documento, destino);
    }

    /**
     * Guarda el documento XML.
     */
    private static void guardar(Document documento, Path destino)
            throws Exception {

        Transformer transformer =
                TransformerFactory.newInstance().newTransformer();

        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

        transformer.setOutputProperty(
                "{http://xml.apache.org/xslt}indent-amount", "4");

        DOMSource source = new DOMSource(documento);

        StreamResult result = new StreamResult(destino.toFile());

        transformer.transform(source, result);
    }

    /**
     * Construye el documento XML con los productos.
     */
    static Document construirDocumento(ProductosDAO dao)
            throws SQLException, Exception {

        List<Productos> lista = dao.listar();

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        DocumentBuilder builder = factory.newDocumentBuilder();

        Document documento = builder.newDocument();

        Element raiz = documento.createElement("productos");
        documento.appendChild(raiz);

        for (Productos p : lista) {

            Element producto =
                    documento.createElement("producto");

            raiz.appendChild(producto);

            agregarElemento(documento, producto,
                    "id_producto",
                    String.valueOf(p.getIdProducto()));

            agregarElemento(documento, producto,
                    "nombre_producto",
                    p.getNombreProducto());

            agregarElemento(documento, producto,
                    "precio_compra",
                    String.valueOf(p.getPrecioCompra()));

            agregarElemento(documento, producto,
                    "precio_venta",
                    String.valueOf(p.getPrecioVenta()));

            agregarElemento(documento, producto,
                    "stock_disponible",
                    String.valueOf(p.getStockDisponible()));

            agregarElemento(documento, producto,
                    "stock_minimo",
                    String.valueOf(p.getStockMinimo()));

            agregarElemento(documento, producto,
                    "categoria",
                    p.getCategoria());
        }

        return documento;
    }

    private static void agregarElemento(
            Document documento,
            Element padre,
            String nombre,
            String valor) {

        Element elemento = documento.createElement(nombre);

        elemento.setTextContent(valor == null ? "" : valor);

        padre.appendChild(elemento);
    }
}

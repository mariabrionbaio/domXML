/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package domxml;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/**
 *
 * @author mabridor
 */
public class DomXML {

    public static void main(String[] args) {
        File file = new File("recetas.xml");
        try (FileInputStream fis = new FileInputStream(file); InputStreamReader isr = new InputStreamReader(fis, "UTF-8")) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dB = factory.newDocumentBuilder();
            Document doc = dB.parse(new InputSource(isr));
            //Leer el nodo raíz
            System.out.println("Raíz: " + doc.getDocumentElement().getNodeName());

            //recorrer todos los nodos por nombre
            NodeList listaRecetas = doc.getElementsByTagName("nombre");
            for (int i = 0; i < listaRecetas.getLength(); i++) {
                Node nodo = listaRecetas.item(i);
                System.out.println("Nombre de la receta: " + nodo.getTextContent());
            }

            //acceder al contenido de los elementos simples
            listaRecetas = doc.getElementsByTagName("receta");
            for (int i = 0; i < listaRecetas.getLength(); i++) {
                Element element = (Element) listaRecetas.item(i);
                String n = element.getElementsByTagName("nombre").item(0).getTextContent();
                String c = element.getElementsByTagName("calorias").item(0).getTextContent();
                String e = element.getElementsByTagName("elaboracion").item(0).getTextContent();
                System.out.printf("%s: (%s calorías) %s.%n", n, c, e);
            }

            //acceder al contenido de elementos anidados, como los pasos:
            listaRecetas = doc.getElementsByTagName("receta");
            for (int i = 0; i < listaRecetas.getLength(); i++) {
                Element receta = (Element) listaRecetas.item(i);
                String n = receta.getElementsByTagName("nombre").item(0).getTextContent();
                String c = receta.getElementsByTagName("calorias").item(0).getTextContent();
                System.out.printf("%s: (%s calorías)%n", n, c);
                NodeList listaPasos = receta.getElementsByTagName("paso");
                for (int j = 0; j < listaPasos.getLength(); j++) {
                    String p = listaPasos.item(j).getTextContent();
                    System.out.printf("\tPaso %d: %s.%n", j + 1, p);
                }
            }

            //obtener los atributos
            listaRecetas = doc.getElementsByTagName("receta");
            for (int i = 0; i < listaRecetas.getLength(); i++) {
                Element receta = (Element) listaRecetas.item(i);
                String n = receta.getElementsByTagName("nombre").item(0).getTextContent();
                String c = receta.getElementsByTagName("calorias").item(0).getTextContent();
                System.out.printf("%s: (%s calorías)%n", n, c);

                NodeList listaIngredientes = receta.getElementsByTagName("ingrediente");
                for (int j = 0; j < listaIngredientes.getLength(); j++) {
                    Element ingrediente = (Element) listaIngredientes.item(j);
                    String nomIng = ingrediente.getAttribute("nombre");
                    System.out.printf("Ingrediente %d: %s%n", j + 1, nomIng);
                }
            }

            //modificar el archivo XML
            //1. modificar elementos: nombre recetas a mayúscula
            NodeList listaReceta = doc.getElementsByTagName("nombre");
            for (int i = 0; i < listaReceta.getLength(); i++) {
                Element nodo = (Element) listaReceta.item(i);
                nodo.setTextContent(nodo.getTextContent().toUpperCase());
                System.out.println(nodo.getTextContent());
            }
            //2. modificar atributos: cambiar azúcar por sacarina cada vez que aparezca
            NodeList listaIngredientes = doc.getElementsByTagName("ingrediente");
            for (int i = 0; i < listaIngredientes.getLength(); i++) {
                Element paso = (Element) listaIngredientes.item(i);
                if (paso.getAttribute("nombre").equals("azúcar")) {
                    paso.setAttribute("nombre", "sacarina");
                    System.out.println(paso.getAttribute("nombre"));
                }
            }

            //guardar estos cambios en otro documento
            File ficheroSalida = new File("recetas2.xml");
            TransformerFactory tFactory = TransformerFactory.newInstance();
            Transformer transformer = tFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.transform(new DOMSource(doc), new StreamResult(ficheroSalida));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

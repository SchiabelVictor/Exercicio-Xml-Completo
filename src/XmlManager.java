import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XmlManager {
    private final String ARQUIVO = "jogos.xml";

    // PASSO 1: CRIAR O XML
    public void criarXML() {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.newDocument();

            Element rootElement = doc.createElement("torneio");
            doc.appendChild(rootElement);

            salvarDocumento(doc);
            System.out.println("Arquivo XML criado com sucesso!");
        } catch (Exception e) {
            System.out.println("Erro ao criar XML: " + e.getMessage());
        }
    }

    // PASSO 2 e PASSO 8: ADICIONAR JOGO E VALIDAR IDS DUPLICADOS
    public void adicionarJogo(String id, String jogador1, String jogador2, String placar, String quadra) {
        try {
            Document doc = carregarDocumento();
            if (doc == null) return;

            // Passo 8: Validar IDs duplicados
            if (existeId(doc, id)) {
                System.out.println("ERRO: Já existe um jogo com este ID.");
                return;
            }

            Element root = doc.getDocumentElement();

            Element jogo = doc.createElement("jogo");
            jogo.setAttribute("id", id);

            Element j1 = doc.createElement("jogador1");
            j1.appendChild(doc.createTextNode(jogador1));
            jogo.appendChild(j1);

            Element j2 = doc.createElement("jogador2");
            j2.appendChild(doc.createTextNode(jogador2));
            jogo.appendChild(j2);

            Element placarNode = doc.createElement("placar");
            placarNode.appendChild(doc.createTextNode(placar));
            jogo.appendChild(placarNode);

            Element quadraNode = doc.createElement("quadra");
            quadraNode.appendChild(doc.createTextNode(quadra));
            jogo.appendChild(quadraNode);

            root.appendChild(jogo);
            salvarDocumento(doc);
            System.out.println("Jogo adicionado com sucesso!");

        } catch (Exception e) {
            System.out.println("Erro ao adicionar jogo: " + e.getMessage());
        }
    }

    // PASSO 3: LISTAR JOGOS
    public void listarJogos() {
        try {
            Document doc = carregarDocumento();
            if (doc == null) return;

            NodeList nList = doc.getElementsByTagName("jogo");
            System.out.println("\n--- Lista de Jogos ---");
            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    imprimirJogo((Element) nNode);
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao listar jogos.");
        }
    }

    // PASSO 4: ALTERAR PLACAR
    public void alterarPlacar(String id, String novoPlacar) {
        alterarNoDoJogo(id, "placar", novoPlacar);
    }

    // PASSO 5: ALTERAR QUADRA
    public void alterarQuadra(String id, String novaQuadra) {
        alterarNoDoJogo(id, "quadra", novaQuadra);
    }

    // PASSO 6: REMOVER UM JOGO
    public void removerJogo(String id) {
        try {
            Document doc = carregarDocumento();
            if (doc == null) return;

            NodeList nList = doc.getElementsByTagName("jogo");
            boolean encontrado = false;

            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element eElement = (Element) nNode;
                    if (eElement.getAttribute("id").equals(id)) {
                        eElement.getParentNode().removeChild(eElement);
                        encontrado = true;
                        break;
                    }
                }
            }

            if (encontrado) {
                salvarDocumento(doc);
                System.out.println("Jogo removido com sucesso.");
            } else {
                System.out.println("Jogo com ID " + id + " não encontrado.");
            }
        } catch (Exception e) {
            System.out.println("Erro ao remover jogo.");
        }
    }

    // PASSO 7: BUSCAR POR ID
    public void buscarJogoPorId(String id) {
         try {
            Document doc = carregarDocumento();
            if (doc == null) return;

            NodeList nList = doc.getElementsByTagName("jogo");
            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element eElement = (Element) nNode;
                    if (eElement.getAttribute("id").equals(id)) {
                        System.out.println("\nJogo Encontrado:");
                        imprimirJogo(eElement);
                        return;
                    }
                }
            }
            System.out.println("Jogo com ID " + id + " não encontrado.");
        } catch (Exception e) {
            System.out.println("Erro ao buscar jogo.");
        }
    }

    // PASSO 9: CONTAR JOGOS
    public void contarJogos() {
        try {
            Document doc = carregarDocumento();
            if (doc == null) return;
            NodeList nList = doc.getElementsByTagName("jogo");
            System.out.println("Quantidade de jogos cadastrados: " + nList.getLength());
        } catch (Exception e) {
            System.out.println("Erro ao contar jogos.");
        }
    }

    // PASSO 10: FILTRAR POR QUADRA
    public void filtrarPorQuadra(String quadraFiltro) {
        try {
            Document doc = carregarDocumento();
            if (doc == null) return;

            NodeList nList = doc.getElementsByTagName("jogo");
            System.out.println("\n--- Jogos na Quadra " + quadraFiltro + " ---");
            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element eElement = (Element) nNode;
                    String quadraJogo = eElement.getElementsByTagName("quadra").item(0).getTextContent();
                    if (quadraJogo.equalsIgnoreCase(quadraFiltro)) {
                        String j1 = eElement.getElementsByTagName("jogador1").item(0).getTextContent();
                        String j2 = eElement.getElementsByTagName("jogador2").item(0).getTextContent();
                        System.out.println(j1 + " x " + j2);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao filtrar jogos.");
        }
    }

    // PASSO 11: BACKUP DO XML
    public void fazerBackup() {
        try {
            File arquivoOriginal = new File(ARQUIVO);
            File arquivoBackup = new File("jogos_backup.xml");

            if (arquivoOriginal.exists()) {
                Files.copy(arquivoOriginal.toPath(), arquivoBackup.toPath(), StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Backup realizado com sucesso: jogos_backup.xml");
            } else {
                System.out.println("O arquivo original ainda não existe para fazer backup.");
            }
        } catch (Exception e) {
            System.out.println("Erro ao fazer backup: " + e.getMessage());
        }
    }

    // PASSO 12: ORDENAÇÃO
    public void listarJogosOrdenados(boolean porId) {
        try {
            Document doc = carregarDocumento();
            if (doc == null) return;

            NodeList nList = doc.getElementsByTagName("jogo");
            List<Element> listaJogos = new ArrayList<>();

            for (int i = 0; i < nList.getLength(); i++) {
                if (nList.item(i).getNodeType() == Node.ELEMENT_NODE) {
                    listaJogos.add((Element) nList.item(i));
                }
            }

            if (porId) {
                listaJogos.sort(Comparator.comparingInt(e -> Integer.parseInt(e.getAttribute("id"))));
            } else {
                listaJogos.sort(Comparator.comparing(e -> e.getElementsByTagName("jogador1").item(0).getTextContent()));
            }

            System.out.println("\n--- Jogos Ordenados ---");
            for (Element e : listaJogos) {
                imprimirJogo(e);
            }

        } catch (Exception e) {
            System.out.println("Erro ao ordenar jogos. Verifique se os IDs são números.");
        }
    }

    // DESAFIO EXTRA: ESTATÍSTICAS
    public void exibirEstatisticas() {
        try {
            Document doc = carregarDocumento();
            if (doc == null) return;

            NodeList nList = doc.getElementsByTagName("jogo");
            int countCentral = 0;
            int countTieBreak = 0;
            Map<String, Integer> frequenciaJogadores = new HashMap<>();

            for (int i = 0; i < nList.getLength(); i++) {
                if (nList.item(i).getNodeType() == Node.ELEMENT_NODE) {
                    Element eElement = (Element) nList.item(i);
                    
                    // 1. Quantidade na Quadra Central
                    String quadra = eElement.getElementsByTagName("quadra").item(0).getTextContent();
                    if (quadra.equalsIgnoreCase("Central")) {
                        countCentral++;
                    }

                    // 2. Jogos com Tie-break
                    String placar = eElement.getElementsByTagName("placar").item(0).getTextContent();
                    if (placar.contains("7-6") || placar.contains("6-7")) {
                        countTieBreak++;
                    }

                    // 3. Jogador mais frequente
                    String j1 = eElement.getElementsByTagName("jogador1").item(0).getTextContent();
                    String j2 = eElement.getElementsByTagName("jogador2").item(0).getTextContent();
                    
                    frequenciaJogadores.put(j1, frequenciaJogadores.getOrDefault(j1, 0) + 1);
                    frequenciaJogadores.put(j2, frequenciaJogadores.getOrDefault(j2, 0) + 1);
                }
            }

            String jogadorMaisFrequente = "";
            int maxFrequencia = 0;
            for (Map.Entry<String, Integer> entry : frequenciaJogadores.entrySet()) {
                if (entry.getValue() > maxFrequencia) {
                    maxFrequencia = entry.getValue();
                    jogadorMaisFrequente = entry.getKey();
                }
            }

            System.out.println("\n--- Estatísticas do Torneio ---");
            System.out.println("1. Jogos na Quadra Central: " + countCentral);
            System.out.println("2. Jogos com Tie-break (7-6 ou 6-7): " + countTieBreak);
            System.out.println("3. Jogador mais frequente: " + jogadorMaisFrequente + " (" + maxFrequencia + " jogos)");

        } catch (Exception e) {
            System.out.println("Erro ao gerar estatísticas.");
        }
    }


    // --- MÉTODOS AUXILIARES ---

    private void imprimirJogo(Element eElement) {
        System.out.println("ID: " + eElement.getAttribute("id"));
        System.out.println("Jogador 1: " + eElement.getElementsByTagName("jogador1").item(0).getTextContent());
        System.out.println("Jogador 2: " + eElement.getElementsByTagName("jogador2").item(0).getTextContent());
        System.out.println("Placar: " + eElement.getElementsByTagName("placar").item(0).getTextContent());
        System.out.println("Quadra: " + eElement.getElementsByTagName("quadra").item(0).getTextContent());
        System.out.println("----------------------");
    }

    private boolean existeId(Document doc, String id) {
        NodeList nList = doc.getElementsByTagName("jogo");
        for (int i = 0; i < nList.getLength(); i++) {
            Node nNode = nList.item(i);
            if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                Element eElement = (Element) nNode;
                if (eElement.getAttribute("id").equals(id)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void alterarNoDoJogo(String id, String nomeDaTag, String novoValor) {
        try {
            Document doc = carregarDocumento();
            if (doc == null) return;

            NodeList nList = doc.getElementsByTagName("jogo");
            boolean atualizado = false;

            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element eElement = (Element) nNode;
                    if (eElement.getAttribute("id").equals(id)) {
                        eElement.getElementsByTagName(nomeDaTag).item(0).setTextContent(novoValor);
                        atualizado = true;
                        break;
                    }
                }
            }

            if (atualizado) {
                salvarDocumento(doc);
                System.out.println(nomeDaTag + " atualizado com sucesso.");
            } else {
                System.out.println("Jogo não encontrado.");
            }
        } catch (Exception e) {
            System.out.println("Erro ao alterar " + nomeDaTag);
        }
    }

    private Document carregarDocumento() throws Exception {
        File inputFile = new File(ARQUIVO);
        if (!inputFile.exists()) {
            System.out.println("Arquivo XML não existe. Crie o arquivo primeiro (Opção 1).");
            return null;
        }
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        return dBuilder.parse(inputFile);
    }

    private void salvarDocumento(Document doc) throws Exception {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(new File(ARQUIVO));
        transformer.transform(source, result);
    }
}
import java.util.Scanner;

public class Menu {
    private XmlManager manager;
    private Scanner scanner;

    public Menu() {
        manager = new XmlManager();
        scanner = new Scanner(System.in);
    }

    public void exibirMenu() {
        int opcao = 0;

        do {
            System.out.println("\n=========== TORNEIO DE TÊNIS ===========");
            System.out.println("1 - Criar arquivo XML");
            System.out.println("2 - Adicionar jogo");
            System.out.println("3 - Listar jogos");
            System.out.println("4 - Alterar placar");
            System.out.println("5 - Alterar quadra");
            System.out.println("6 - Remover jogo");
            System.out.println("7 - Buscar jogo por ID");
            System.out.println("--- Funcionalidades Extras ---");
            System.out.println("8 - Contar jogos cadastrados");
            System.out.println("9 - Filtrar por quadra");
            System.out.println("10 - Fazer backup do XML");
            System.out.println("11 - Listar jogos ordenados");
            System.out.println("12 - Exibir estatísticas (Desafio)");
            System.out.println("0 - Sair");
            System.out.println("========================================");
            System.out.print("Escolha uma opção: ");
            
            opcao = scanner.nextInt();
            scanner.nextLine(); // Consumir a quebra de linha

            processarOpcao(opcao);

        } while (opcao != 0);
        
        scanner.close();
    }

    private void processarOpcao(int opcao) {
        String id;
        switch (opcao) {
            case 1:
                manager.criarXML();
                break;
            case 2:
                System.out.print("ID: ");
                id = scanner.nextLine();
                System.out.print("Jogador 1: ");
                String j1 = scanner.nextLine();
                System.out.print("Jogador 2: ");
                String j2 = scanner.nextLine();
                System.out.print("Placar (ex: 6-4 3-6): ");
                String placar = scanner.nextLine();
                System.out.print("Quadra: ");
                String quadra = scanner.nextLine();
                manager.adicionarJogo(id, j1, j2, placar, quadra);
                break;
            case 3:
                manager.listarJogos();
                break;
            case 4:
                System.out.print("Informe o ID do jogo: ");
                id = scanner.nextLine();
                System.out.print("Novo placar: ");
                String novoPlacar = scanner.nextLine();
                manager.alterarPlacar(id, novoPlacar);
                break;
            case 5:
                System.out.print("Informe o ID do jogo: ");
                id = scanner.nextLine();
                System.out.print("Nova quadra: ");
                String novaQuadra = scanner.nextLine();
                manager.alterarQuadra(id, novaQuadra);
                break;
            case 6:
                System.out.print("Informe o ID do jogo a remover: ");
                id = scanner.nextLine();
                manager.removerJogo(id);
                break;
            case 7:
                System.out.print("Informe o ID do jogo: ");
                id = scanner.nextLine();
                manager.buscarJogoPorId(id);
                break;
            case 8:
                manager.contarJogos();
                break;
            case 9:
                System.out.print("Informe a quadra para filtrar: ");
                String quadraFiltro = scanner.nextLine();
                manager.filtrarPorQuadra(quadraFiltro);
                break;
            case 10:
                manager.fazerBackup();
                break;
            case 11:
                System.out.println("Ordenar por: 1 - ID | 2 - Nome do Jogador 1");
                int opOrdenacao = scanner.nextInt();
                scanner.nextLine();
                if(opOrdenacao == 1) manager.listarJogosOrdenados(true);
                else if (opOrdenacao == 2) manager.listarJogosOrdenados(false);
                else System.out.println("Opção inválida.");
                break;
            case 12:
                manager.exibirEstatisticas();
                break;
            case 0:
                System.out.println("Saindo do sistema...");
                break;
            default:
                System.out.println("Opção inválida!");
        }
    }
}
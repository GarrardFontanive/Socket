import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class ClienteEventos {
    public static void main(String[] args) {
        final String HOST = "localhost";
        final int PORTA = 7001;

        try (Socket socket = new Socket(HOST, PORTA);
             PrintStream saida = new PrintStream(socket.getOutputStream());
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado ao servidor de eventos em " + HOST + ":" + PORTA);
            String opcao = "";

            while (!"3".equals(opcao)) {
                System.out.println("\nEscolha uma opção:");
                System.out.println("1. Cadastrar novo evento");
                System.out.println("2. Listar eventos com fuso horário específico");
                System.out.println("3. Sair");
                System.out.print("Opção: ");
                opcao = scanner.nextLine();

                switch (opcao) {
                    case "1":
                        enviarCadastro(scanner, saida);
                        break;
                    case "2":
                        enviarListagemComFuso(scanner, saida);
                        break;
                    case "3":
                        System.out.println("Encerrando cliente.");
                        break;
                    default:
                        System.out.println("Opção inválida. Tente novamente.");
                }
            }
        } catch (UnknownHostException e) {
            System.err.println("Erro: Host '" + HOST + "' não encontrado.");
        } catch (IOException e) {
            System.err.println("Erro de conexão com o servidor: " + e.getMessage());
        }
    }

    private static void enviarCadastro(Scanner scanner, PrintStream saida) {
        System.out.print("Descrição do evento (única): ");
        String descricao = scanner.nextLine();

        System.out.print("Local do evento: ");
        String local = scanner.nextLine();

        System.out.println("Data e hora (formato ISO, ex: 2025-10-28T20:00:00-03:00[America/Sao_Paulo])");
        System.out.print("Data: ");
        String data = scanner.nextLine();

        String comando = String.format("CADASTRAR;%s;%s;%s", descricao, local, data);
        saida.println(comando);
        System.out.println(">>> Comando de cadastro enviado.");
    }

    private static void enviarListagemComFuso(Scanner scanner, PrintStream saida) {
        System.out.print("Digite o fuso horário (ex: America/New_York, Europe/London, Japan): ");
        String fuso = scanner.nextLine();

        String comando = "LISTAR_TZ;" + fuso;
        saida.println(comando);
        System.out.println(">>> Comando de listagem enviado.");
    }
}
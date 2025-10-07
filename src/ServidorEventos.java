import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServidorEventos {
    private static final Map<String, Evento> eventos = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        final int PORTA = 7001;
        try (ServerSocket servidor = new ServerSocket(PORTA)) {
            System.out.println("Servidor de Eventos iniciado na porta " + PORTA + ". Aguardando cliente...");

            while (true) {
                try (Socket cliente = servidor.accept();
                     BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()))) {

                    System.out.println("Cliente conectado: " + cliente.getInetAddress().getHostAddress());
                    String comandoCliente;

                    while ((comandoCliente = entrada.readLine()) != null) {
                        processarComando(comandoCliente);
                    }
                    System.out.println("Cliente desconectado.");
                } catch (IOException e) {
                    System.err.println("Erro na comunicação com o cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao iniciar o servidor: " + e.getMessage());
        }
    }

    private static void processarComando(String comando) {
        System.out.println("\n[Comando recebido]: " + comando);
        String[] partes = comando.split(";", 4);
        String acao = partes[0].toUpperCase();

        switch (acao) {
            case "CADASTRAR":
                if (partes.length < 4) {
                    System.out.println("ERRO: Formato inválido para CADASTRAR.");
                    return;
                }
                cadastrarEvento(partes[1], partes[2], partes[3]);
                break;
            case "LISTAR_TZ":
                if (partes.length < 2) {
                    System.out.println("ERRO: Formato inválido para LISTAR_TZ.");
                    return;
                }
                listarEventosComFuso(partes[1]);
                break;
            default:
                System.out.println("Comando desconhecido: " + acao);
        }
    }

    private static void cadastrarEvento(String descricao, String local, String dataStr) {
        if (eventos.containsKey(descricao)) {
            System.out.println("FALHA: A descrição '" + descricao + "' já existe. Evento não cadastrado.");
            return;
        }

        try {
            ZonedDateTime data = ZonedDateTime.parse(dataStr);
            Evento novoEvento = new Evento(descricao, local, data);
            eventos.put(descricao, novoEvento);
            System.out.println("SUCESSO: Evento '" + descricao + "' cadastrado.");
            listarTodosOsEventos();
        } catch (DateTimeParseException e) {
            System.out.println("FALHA: Formato de data e hora inválido.");
        }
    }

    private static void listarEventosComFuso(String fusoId) {
        try {
            ZoneId fusoHorario = ZoneId.of(fusoId);
            System.out.println("\n--- Listando Eventos no Fuso Horário [" + fusoId + "] ---");
            if (eventos.isEmpty()) {
                System.out.println("Nenhum evento cadastrado.");
            } else {
                for (Evento evento : eventos.values()) {
                    System.out.println(evento.toString(fusoHorario));
                }
            }
            System.out.println("--------------------------------------------------");
        } catch (Exception e) {
            System.out.println("FALHA: Fuso horário '" + fusoId + "' inválido.");
        }
    }

    private static void listarTodosOsEventos() {
        System.out.println("--- Lista Atualizada de Eventos Cadastrados ---");
        if (eventos.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
        } else {
            for (Evento evento : eventos.values()) {
                System.out.println(evento.toString());
            }
        }
        System.out.println("---------------------------------------------");
    }
}
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class SistemaDeEntregasEventoConsole {

    enum Categoria {
        FESTA, SHOW, ESPORTE, CULTURAL, OUTRO
    }

    static class Evento implements Serializable {
        private static final long serialVersionUID = 1L;

        private String nome;
        private String endereco;
        private Categoria categoria;
        private LocalDateTime dataHora;
        private String descricao;
        private List<String> participantes = new ArrayList<>();

        public Evento(String nome, String endereco, Categoria categoria, LocalDateTime dataHora, String descricao) {
            this.nome = nome;
            this.endereco = endereco;
            this.categoria = categoria;
            this.dataHora = dataHora;
            this.descricao = descricao;
        }

        public String getNome() { return nome; }
        public String getEndereco() { return endereco; }
        public Categoria getCategoria() { return categoria; }
        public LocalDateTime getDataHora() { return dataHora; }
        public String getDescricao() { return descricao; }
        public List<String> getParticipantes() { return participantes; }

        public boolean isOcorrendoAgora() {
            LocalDateTime agora = LocalDateTime.now();
            return !agora.isBefore(dataHora) && agora.isBefore(dataHora.plusHours(2));
        }

        public boolean jaOcorreu() {
            return LocalDateTime.now().isAfter(dataHora.plusHours(2));
        }

        public void adicionarParticipante(String nomeUsuario) {
            if (!participantes.contains(nomeUsuario)) participantes.add(nomeUsuario);
        }

        public void removerParticipante(String nomeUsuario) {
            participantes.remove(nomeUsuario);
        }

        @Override
        public String toString() {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            return String.format("%s | %s | %s | %s | %s | participantes: %d",
                    this.nome,
                    this.categoria.name(),
                    this.dataHora.format(fmt),
                    this.endereco,
                    this.descricao,
                    Integer.valueOf(this.participantes.size())
            );
        }
    }

    static class Usuario {
        private String nome;
        private String email;
        private String cidade;

        public Usuario(String nome, String email, String cidade) {
            this.nome = nome;
            this.email = email;
            this.cidade = cidade;
        }

        public String getNome() { return nome; }
        public String getEmail() { return email; }
        public String getCidade() { return cidade; }

        @Override
        public String toString() {
            return nome + " (" + cidade + ")";
        }
    }

    private static final String FILE_NAME = "events.data";
    private static List<Evento> eventos = new ArrayList<>();
    private static Usuario usuario;
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        carregarEventos();
        System.out.println("=== Sistema de Eventos ===");
        cadastrarUsuario();
        menuPrincipal();
        salvarEventos();
    }

    private static void cadastrarUsuario() {
        System.out.print("Digite seu nome: ");
        String nome = sc.nextLine();
        System.out.print("Digite seu email: ");
        String email = sc.nextLine();
        System.out.print("Digite sua cidade: ");
        String cidade = sc.nextLine();

        usuario = new Usuario(nome, email, cidade);
        System.out.println("Usuário cadastrado com sucesso!\n");
    }

    private static void menuPrincipal() {
        int opcao;
        do {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1. Cadastrar evento");
            System.out.println("2. Listar eventos");
            System.out.println("3. Participar de um evento");
            System.out.println("4. Meus eventos confirmados");
            System.out.println("5. Cancelar participação");
            System.out.println("0. Sair");
            System.out.print("Escolha: ");
            opcao = Integer.parseInt(sc.nextLine());

            switch (opcao) {
                case 1 -> cadastrarEvento();
                case 2 -> listarEventos();
                case 3 -> participarEvento();
                case 4 -> listarParticipacoes();
                case 5 -> cancelarParticipacao();
                case 0 -> System.out.println("Saindo...");
                default -> System.out.println("Opção inválida!");
            }
        } while (opcao != 0);
    }

    private static void cadastrarEvento() {
        System.out.println("\n=== Cadastrar Evento ===");
        System.out.print("Nome: ");
        String nome = sc.nextLine();
        System.out.print("Endereço: ");
        String endereco = sc.nextLine();

        System.out.println("Categorias: ");
        for (Categoria c : Categoria.values()) {
            System.out.println("- " + c);
        }
        System.out.print("Escolha a categoria: ");
        Categoria categoria = Categoria.valueOf(sc.nextLine().toUpperCase());

        System.out.print("Data e hora (dd/MM/yyyy HH:mm) ou apenas dd/MM/yyyy: ");
        String dataHoraStr = sc.nextLine();
        LocalDateTime dataHora;

        if (dataHoraStr.length() == 10) {
            LocalDate date = LocalDate.parse(dataHoraStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            dataHora = date.atTime(20, 0);
        } else {
            dataHora = LocalDateTime.parse(dataHoraStr, DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }

        System.out.print("Descrição: ");
        String descricao = sc.nextLine();

        eventos.add(new Evento(nome, endereco, categoria, dataHora, descricao));
        System.out.println("Evento cadastrado com sucesso!");
    }

    private static void listarEventos() {
        System.out.println("\n=== Eventos Cadastrados ===");
        if (eventos.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }

        eventos.sort(Comparator.comparing(Evento::getDataHora));
        for (int i = 0; i < eventos.size(); i++) {
            Evento e = eventos.get(i);
            String status = e.isOcorrendoAgora() ? "⏳ (ocorrendo agora)" :
                    e.jaOcorreu() ? "✅ (já ocorreu)" : "";
            System.out.println("[" + i + "] " + e + " " + status);
        }
    }

    private static void participarEvento() {
        listarEventos();
        System.out.print("\nDigite o número do evento: ");
        int idx = Integer.parseInt(sc.nextLine());
        if (idx >= 0 && idx < eventos.size()) {
            Evento e = eventos.get(idx);
            e.adicionarParticipante(usuario.getNome());
            System.out.println("Participação confirmada!");
        } else {
            System.out.println("Evento inválido!");
        }
    }

    private static void listarParticipacoes() {
        System.out.println("\n=== Meus Eventos ===");
        for (Evento e : eventos) {
            if (e.getParticipantes().contains(usuario.getNome())) {
                System.out.println(e);
            }
        }
    }

    private static void cancelarParticipacao() {
        System.out.println("\n=== Cancelar Participação ===");
        List<Evento> meus = new ArrayList<>();
        for (Evento e : eventos) {
            if (e.getParticipantes().contains(usuario.getNome())) meus.add(e);
        }

        if (meus.isEmpty()) {
            System.out.println("Você não está participando de nenhum evento.");
            return;
        }

        for (int i = 0; i < meus.size(); i++) {
            System.out.println("[" + i + "] " + meus.get(i));
        }

        System.out.print("Digite o número do evento para cancelar: ");
        int idx = Integer.parseInt(sc.nextLine());
        if (idx >= 0 && idx < meus.size()) {
            meus.get(idx).removerParticipante(usuario.getNome());
            System.out.println("Participação cancelada!");
        } else {
            System.out.println("Número inválido!");
        }
    }

    private static void salvarEventos() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(eventos);
        } catch (IOException e) {
            System.err.println("Erro ao salvar eventos: " + e.getMessage());
        }
    }

    private static void carregarEventos() {
        File f = new File(FILE_NAME);
        if (!f.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            eventos = (List<Evento>) in.readObject();
        } catch (Exception e) {
            System.err.println("Erro ao carregar eventos: " + e.getMessage());
        }
    }
}

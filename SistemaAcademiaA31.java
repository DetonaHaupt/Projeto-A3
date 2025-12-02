import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SistemaAcademiaA31 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaInicial().setVisible(true));
    }
}

//tela principal 
class TelaInicial extends JFrame {
    public TelaInicial() {
        setTitle("Bem-vindo - Academia Ak De Mel");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centraliza a janela na tela
        setLayout(new GridBagLayout()); // Layout para centralizar tudo
        
        
        JPanel painel = new JPanel(new GridLayout(3, 1, 10, 20)); // 3 linhas, espaçamento vertical

        // Título Grande
        JLabel titulo = new JLabel("SISTEMA ACADEMIA A3", JLabel.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        
        // Botões
        JButton btnIniciar = new JButton("INICIAR SISTEMA");
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 16));
        btnIniciar.setBackground(new Color(100, 149, 237)); // Azul bonito
        btnIniciar.setForeground(Color.WHITE);

        JButton btnEncerrar = new JButton("ENCERRAR");
        btnEncerrar.setFont(new Font("Arial", Font.BOLD, 16));
        btnEncerrar.setBackground(new Color(220, 20, 60)); // Vermelho
        btnEncerrar.setForeground(Color.WHITE);

        // Ações dos Botões
        btnIniciar.addActionListener(e -> {
            new TelaFinal().setVisible(true); // Abre a tela principal
            dispose(); // Fecha a tela inicial
        });

        btnEncerrar.addActionListener(e -> System.exit(0)); // Fecha o programa

        painel.add(titulo);
        painel.add(btnIniciar);
        painel.add(btnEncerrar);

        add(painel);
    }
}

// --- CONEXÃO SQL SERVER ---
class ConexaoSimples {
    public static Connection get() throws SQLException {
        
        String url = "jdbc:sqlserver://localhost:1433;databaseName=academia;encrypt=true;trustServerCertificate=true;";
        return DriverManager.getConnection(url, "sa", "123");
    }
}

// --- MODELOS ---
class ModeloAluno {
    int id;
    String nome, cpf, nascimento, telefone, email;

    // --- Construtor do ModeloAluno ---
    public ModeloAluno(int id, String nome, String cpf, String nascimento, String telefone, String email) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.nascimento = nascimento;
        this.telefone = telefone;
        this.email = email;
    }

    public String toString() {
        return nome;
    }
}

// --- MODELO DE TREINO ---
class ModeloTreino {
    String tipo, descricao, inicio;
    int duracao;

    public ModeloTreino(String tipo, String descricao, int duracao, String inicio) {
        this.tipo = tipo;
        this.descricao = descricao;
        this.duracao = duracao;
        this.inicio = inicio;
    }
}

// --- DAOs COM NOMES NOVOS ---
class DaoAluno {
    public void salvar(ModeloAluno a) throws SQLException {
        String sql = "INSERT INTO alunos (nome, cpf, data_nascimento, telefone, email) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ConexaoSimples.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.nome);
            ps.setString(2, a.cpf);
            ps.setString(3, a.nascimento);
            ps.setString(4, a.telefone);
            ps.setString(5, a.email);
            ps.executeUpdate();
        }
    }

    // --- Excluir Aluno ---
    public void excluir(int id) throws SQLException {
        try (Connection c = ConexaoSimples.get();
                PreparedStatement ps = c.prepareStatement("DELETE FROM alunos WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // --- Lista Alunos ---
    public List<ModeloAluno> listar() throws SQLException {
        List<ModeloAluno> lista = new ArrayList<>();
        try (Connection c = ConexaoSimples.get();
                ResultSet rs = c.createStatement().executeQuery("SELECT * FROM alunos")) {
            while (rs.next()) {
                lista.add(new ModeloAluno(
                        rs.getInt("id"), rs.getString("nome"), rs.getString("cpf"),
                        rs.getString("data_nascimento"), rs.getString("telefone"), rs.getString("email")));
            }
        }
        return lista;
    }
}


// --- DAO DE TREINOS ---
class DaoTreino {
    public void salvar(int alunoId, ModeloTreino t) throws SQLException {
        String sql = "INSERT INTO treinos (aluno_id, tipo_treino, descricao, duracao_minutos, data_inicio) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ConexaoSimples.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, alunoId);
            ps.setString(2, t.tipo);
            ps.setString(3, t.descricao);
            ps.setInt(4, t.duracao);
            ps.setString(5, t.inicio);
            ps.executeUpdate();
        }
    }

    public List<ModeloTreino> listar(int alunoId) throws SQLException {
        List<ModeloTreino> lista = new ArrayList<>();
        String sql = "SELECT * FROM treinos WHERE aluno_id=" + alunoId;
        try (Connection c = ConexaoSimples.get(); ResultSet rs = c.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new ModeloTreino(
                        rs.getString("tipo_treino"), rs.getString("descricao"),
                        rs.getInt("duracao_minutos"), rs.getString("data_inicio")));
            }
        }
        return lista;
    }
}

// --- TELA FINAL ---
class TelaFinal extends JFrame {
    DaoAluno daoAluno = new DaoAluno();
    DaoTreino daoTreino = new DaoTreino();

    // Campos
    JTextField txtNome = new JTextField(), txtCpf = new JTextField();
    JTextField txtNasc = new JTextField(), txtTel = new JTextField(), txtEmail = new JTextField();
    DefaultTableModel modelAluno = new DefaultTableModel(new String[] { "ID", "Nome", "CPF", "Nasc" }, 0);
    JTable tabelaAluno = new JTable(modelAluno);

    JComboBox<ModeloAluno> cbAlunos = new JComboBox<>();
    JTextField txtTipo = new JTextField(), txtDesc = new JTextField();
    JTextField txtDuracao = new JTextField(), txtInicio = new JTextField();
    DefaultTableModel modelTreino = new DefaultTableModel(new String[] { "Tipo", "Desc", "Duração", "Início" }, 0);
    JTable tabelaTreino = new JTable(modelTreino);

    // --- Construtor da Tela ---
    public TelaFinal() {
        setTitle("Sistema Final A3");
        setSize(1000, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane abas = new JTabbedPane();
        abas.add("Alunos", painelAluno());
        abas.add("Treinos", painelTreino());
        add(abas);

        // Se der erro de conexão ao abrir, mostra aviso mas abre a tela
        try {
            atualizarListas();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao conectar banco: " + e.getMessage());
        }
    }

    // --- Painel de Alunos ---
    JPanel painelAluno() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(6, 2));

        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("CPF:"));
        form.add(txtCpf);
        form.add(new JLabel("Nascimento (AAAA-MM-DD):"));
        form.add(txtNasc);
        form.add(new JLabel("Telefone:"));
        form.add(txtTel);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);

        // --- Botões Salvar e Excluir Aluno ---
        JButton btnAdd = new JButton("Salvar Aluno"), btnDel = new JButton("Excluir");
        JPanel btns = new JPanel();
        btns.add(btnAdd);
        btns.add(btnDel);
        form.add(btns);

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelaAluno), BorderLayout.CENTER);

            // --- Botão Adicionar Aluno ---
        btnAdd.addActionListener(e -> {
            try {
                daoAluno.salvar(new ModeloAluno(0, txtNome.getText(), txtCpf.getText(), txtNasc.getText(),
                        txtTel.getText(), txtEmail.getText()));
                atualizarListas();
                limparAluno();
                JOptionPane.showMessageDialog(this, "Salvo!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
            }
        });

        // --- Botão Excluir Aluno ---
        btnDel.addActionListener(e -> {
            int row = tabelaAluno.getSelectedRow();
            if (row >= 0) {
                try {
                    daoAluno.excluir(Integer.parseInt(modelAluno.getValueAt(row, 0).toString()));
                    atualizarListas();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao excluir.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecione um aluno na tabela.");
            }
        });
        return p;
    }


// --- Painel de Treinos ---
    JPanel painelTreino() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(6, 2));

        form.add(new JLabel("Aluno:"));
        form.add(cbAlunos);
        form.add(new JLabel("Tipo Treino:"));
        form.add(txtTipo);
        form.add(new JLabel("Descrição:"));
        form.add(txtDesc);
        form.add(new JLabel("Duração (min):"));
        form.add(txtDuracao);
        form.add(new JLabel("Data Início:"));
        form.add(txtInicio);

        JButton btnAdd = new JButton("Adicionar Treino");
        form.add(btnAdd);

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelaTreino), BorderLayout.CENTER);

        cbAlunos.addActionListener(e -> carregarTreinos());

        btnAdd.addActionListener(e -> {
            ModeloAluno a = (ModeloAluno) cbAlunos.getSelectedItem();
            if (a != null) {
                try {
                    daoTreino.salvar(a.id, new ModeloTreino(txtTipo.getText(), txtDesc.getText(),
                            Integer.parseInt(txtDuracao.getText()), txtInicio.getText()));
                    carregarTreinos();
                    JOptionPane.showMessageDialog(this, "Treino adicionado!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
                }
            }
        });
        return p;
    }

    // --- Faz atualização das listas ---
    void atualizarListas() throws SQLException {
        modelAluno.setRowCount(0);
        cbAlunos.removeAllItems();
        for (ModeloAluno a : daoAluno.listar()) {
            modelAluno.addRow(new Object[] { a.id, a.nome, a.cpf, a.nascimento });
            cbAlunos.addItem(a);
        }
    }

    // --- Carrega os treinos do aluno selecionado ---
    void carregarTreinos() {
        modelTreino.setRowCount(0);
        ModeloAluno a = (ModeloAluno) cbAlunos.getSelectedItem();
        if (a != null) {
            try {
                for (ModeloTreino t : daoTreino.listar(a.id)) {
                    modelTreino.addRow(new Object[] { t.tipo, t.descricao, t.duracao, t.inicio });
                }
            } catch (Exception ex) {
            }
        }
    }

    // --- Limpa campos do aluno ---
    void limparAluno() {
        txtNome.setText("");
        txtCpf.setText("");
        txtNasc.setText("");
        txtTel.setText("");
        txtEmail.setText("");
    }
}
package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.bean.Emprestimo;
import model.bean.Livro;
import model.bean.Usuario;

/*
 * @author Aluno
 */
public class EmprestimoDAO {

    public static final String STATUS_EMPRESTADO = "Emprestado";
    public static final String STATUS_DEVOLVIDO = "Devolvido";

    private static final String SELECT_BASE
            = "SELECT e.id_Emprestimo, e.dataEmprestimo, e.dataDevolucao, e.status, "
            + "u.idUsuario, u.nomeUsuario "
            + "FROM emprestimo e "
            + "JOIN usuario u ON u.idUsuario = e.usuario_idUsuario";

    private static java.sql.Date toSql(java.util.Date d) {
        return d == null ? null : new java.sql.Date(d.getTime());
    }

    public boolean create(Emprestimo e) {
        Connection con = Conexao.getConexao();
        try {
            con.setAutoCommit(false);
            int id = -1;

            String query = "INSERT INTO emprestimo(dataEmprestimo, dataDevolucao, status, usuario_idUsuario) VALUES(?, ?, ?, ?)";
            try (PreparedStatement stmt = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setDate(1, toSql(e.getDataEmprestimo()));
                stmt.setDate(2, toSql(e.getDataDevolucao()));
                stmt.setString(3, e.getStatus());
                stmt.setInt(4, e.getUsuario().getIdUsuario());
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("Não foi possível obter o ID do empréstimo.");
                    }
                    id = rs.getInt(1);
                }
            }

            for (Livro l : e.getLivros()) {
                String vinculo = "INSERT INTO livro_has_emprestimo(livro_idLivro, emprestimo_idEmprestimo) VALUES(?, ?)";
                try (PreparedStatement stmt = con.prepareStatement(vinculo)) {
                    stmt.setInt(1, l.getIdLivro());
                    stmt.setInt(2, id);
                    stmt.executeUpdate();
                }
                if (STATUS_EMPRESTADO.equals(e.getStatus())) {
                    ajustarEstoque(con, l.getIdLivro(), -1);
                }
            }

            con.commit();
            JOptionPane.showMessageDialog(null, "Empréstimo cadastrado com sucesso!");
            return true;
        } catch (SQLException ex) {
            desfazer(con);
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar empréstimo. Erro: " + ex.getMessage());
            return false;
        } finally {
            Conexao.fecharConexao(con);
        }
    }

    public ArrayList<Emprestimo> read() {
        Connection con = Conexao.getConexao();
        ArrayList<Emprestimo> lista = new ArrayList<>();

        String query = SELECT_BASE + " ORDER BY e.id_Emprestimo DESC";
        try (PreparedStatement stmt = con.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(montar(rs));
            }
            for (Emprestimo e : lista) {
                e.setLivros(livrosDoEmprestimo(con, e.getIdEmprestimo()));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao listar empréstimos. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con);
        }
        return lista;
    }

    public Emprestimo read(int id) {
        Connection con = Conexao.getConexao();

        String query = SELECT_BASE + " WHERE e.id_Emprestimo = ?";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Emprestimo e = montar(rs);
                    e.setLivros(livrosDoEmprestimo(con, e.getIdEmprestimo()));
                    return e;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar empréstimo. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con);
        }
        return null;
    }

    public boolean update(Emprestimo e) {
        Connection con = Conexao.getConexao();
        try {
            con.setAutoCommit(false);
            String antigo = statusAtual(con, e.getIdEmprestimo());

            String query = "UPDATE emprestimo "
                    + "SET dataEmprestimo = ?, dataDevolucao = ?, status = ?, usuario_idUsuario = ? "
                    + "WHERE id_Emprestimo = ?";
            try (PreparedStatement stmt = con.prepareStatement(query)) {
                stmt.setDate(1, toSql(e.getDataEmprestimo()));
                stmt.setDate(2, toSql(e.getDataDevolucao()));
                stmt.setString(3, e.getStatus());
                stmt.setInt(4, e.getUsuario().getIdUsuario());
                stmt.setInt(5, e.getIdEmprestimo());
                stmt.executeUpdate();
            }

            boolean estavaEmprestado = STATUS_EMPRESTADO.equals(antigo);
            boolean ficaEmprestado = STATUS_EMPRESTADO.equals(e.getStatus());
            if (estavaEmprestado != ficaEmprestado) {
                int delta = ficaEmprestado ? -1 : 1;
                for (Livro l : livrosDoEmprestimo(con, e.getIdEmprestimo())) {
                    ajustarEstoque(con, l.getIdLivro(), delta);
                }
            }

            con.commit();
            JOptionPane.showMessageDialog(null, "Empréstimo editado com sucesso!");
            return true;
        } catch (SQLException ex) {
            desfazer(con);
            JOptionPane.showMessageDialog(null, "Falha ao editar empréstimo. Erro: " + ex.getMessage());
            return false;
        } finally {
            Conexao.fecharConexao(con);
        }
    }

    public boolean destroy(Emprestimo e) {
        Connection con = Conexao.getConexao();
        try {
            con.setAutoCommit(false);
            String antigo = statusAtual(con, e.getIdEmprestimo());

            if (STATUS_EMPRESTADO.equals(antigo)) {
                for (Livro l : livrosDoEmprestimo(con, e.getIdEmprestimo())) {
                    ajustarEstoque(con, l.getIdLivro(), 1);
                }
            }

            try (PreparedStatement stmt = con.prepareStatement("DELETE FROM livro_has_emprestimo WHERE emprestimo_idEmprestimo = ?")) {
                stmt.setInt(1, e.getIdEmprestimo());
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = con.prepareStatement("DELETE FROM emprestimo WHERE id_Emprestimo = ?")) {
                stmt.setInt(1, e.getIdEmprestimo());
                stmt.executeUpdate();
            }

            con.commit();
            JOptionPane.showMessageDialog(null, "Empréstimo deletado com sucesso!");
            return true;
        } catch (SQLException ex) {
            desfazer(con);
            JOptionPane.showMessageDialog(null, "Falha ao deletar empréstimo. Erro: " + ex.getMessage());
            return false;
        } finally {
            Conexao.fecharConexao(con);
        }
    }


    private Emprestimo montar(ResultSet rs) throws SQLException {
        Emprestimo e = new Emprestimo();
        e.setIdEmprestimo(rs.getInt("id_Emprestimo"));
        e.setDataEmprestimo(rs.getDate("dataEmprestimo"));
        e.setDataDevolucao(rs.getDate("dataDevolucao"));
        e.setStatus(rs.getString("status"));

        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("idUsuario"));
        u.setNomeUsuario(rs.getString("nomeUsuario"));
        e.setUsuario(u);
        return e;
    }

    // livros (só id e título) vinculados ao empréstimo
    private ArrayList<Livro> livrosDoEmprestimo(Connection con, int idEmprestimo) throws SQLException {
        ArrayList<Livro> livros = new ArrayList<>();
        String query = "SELECT l.idLivro, l.titulo "
                + "FROM livro_has_emprestimo h "
                + "JOIN livro l ON l.idLivro = h.livro_idLivro "
                + "WHERE h.emprestimo_idEmprestimo = ? "
                + "ORDER BY l.titulo";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, idEmprestimo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Livro l = new Livro();
                    l.setIdLivro(rs.getInt("idLivro"));
                    l.setTitulo(rs.getString("titulo"));
                    livros.add(l);
                }
            }
        }
        return livros;
    }

    private String statusAtual(Connection con, int idEmprestimo) throws SQLException {
        try (PreparedStatement stmt = con.prepareStatement("SELECT status FROM emprestimo WHERE id_Emprestimo = ? FOR UPDATE")) {
            stmt.setInt(1, idEmprestimo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status");
                }
            }
        }
        throw new SQLException("Empréstimo não encontrado (id " + idEmprestimo + ").");
    }

    private void ajustarEstoque(Connection con, int idLivro, int delta) throws SQLException {
        String query = delta < 0
                ? "UPDATE livro SET quantidade = quantidade - 1 WHERE idLivro = ? AND quantidade > 0"
                : "UPDATE livro SET quantidade = quantidade + 1 WHERE idLivro = ?";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, idLivro);
            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Livro sem exemplares disponíveis (id " + idLivro + ").");
            }
        }
    }

    private void desfazer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignored) {
        }
    }
}

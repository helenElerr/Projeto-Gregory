/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.bean.Autor;
import model.bean.Editora;
import model.bean.Livro;

/**
 *
 * @author Aluno
 */
public class LivroDAO {
   
    public void create(Livro l) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "INSERT INTO livro(titulo, anoPublicacao, quantidade, editora_idEditora, autor_idAutor) VALUES(?, ?, ?, ?, ?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, l.getTitulo());
            stmt.setInt(2, l.getAnoPublicacao());
            stmt.setInt(3, l.getQuantidade());
            stmt.setInt(4, l.getEditora().getIdEditora());
            stmt.setInt(5, l.getAutor().getIdAutor()); 

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Livro cadastrado com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar livro. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public ArrayList<Livro> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Livro> listaLivros = new ArrayList();

        try {
            String query = "SELECT   * FROM livro";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Livro l = new Livro();
                l.setIdLivro(rs.getInt("idLivro"));
                l.setTitulo(rs.getString("titulo"));
                l.setAnoPublicacao(rs.getInt("anoPublicacao"));
                l.setQuantidade(rs.getInt("quantidade"));
                
                EditoraDAO daoEditora = new EditoraDAO();
                Editora e = daoEditora.read(rs.getInt("editora_idEditora"));
                l.setEditora(e);

                AutorDAO daoAutor = new AutorDAO();
                Autor a = daoAutor.read(rs.getInt("autor_idAutor"));
                l.setAutor(a);
                
                listaLivros.add(l);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao listar livros. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        return listaLivros;
    }

    public Livro read(int id) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT   * FROM livro WHERE idLivro = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                Livro l = new Livro();
                l.setIdLivro(rs.getInt("idLivro"));
                l.setTitulo(rs.getString("titulo"));
                l.setAnoPublicacao(rs.getInt("anoPublicacao"));
                l.setQuantidade(rs.getInt("quantidade"));
                
                EditoraDAO daoEditora = new EditoraDAO();
                Editora e = daoEditora.read(rs.getInt("editora_idEditora"));
                l.setEditora(e);
                
                AutorDAO daoAutor = new AutorDAO();
                Autor a = daoAutor.read(rs.getInt("autor_idAutor"));
                l.setAutor(a);
                
                return l;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar livro. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        return null;
    }
   
    public void update(Livro l) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "UPDATE livro "
                    + "SET titulo = ?, anoPublicacao = ?, quantidade = ?, editora_idEditora = ?, autor_idAutor = ? "
                    + "WHERE idLivro = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, l.getTitulo());
            stmt.setInt(2, l.getAnoPublicacao());
            stmt.setInt(3, l.getQuantidade());
            stmt.setInt(4, l.getEditora().getIdEditora());
            stmt.setInt(5, l.getAutor().getIdAutor()); 
            stmt.setInt(6, l.getIdLivro());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Livro editado com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao editar livro. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
    
    public void destroy(Livro l){
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "DELETE FROM livro WHERE idLivro = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, l.getIdLivro());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Livro deletado com sucesso!");
        } 
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao deletar  livro. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
}

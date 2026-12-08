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

/**
 *
 * @author Aluno
 */
public class AutorDAO {

    public void create(Autor a) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "INSERT INTO autor(nomeAutor, nacionalidade) VALUES(?, ?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, a.getNomeAutor());
            stmt.setString(2, a.getNacionalidade());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Autor cadastrado com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar autor. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public ArrayList<Autor> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Autor> listaAutores = new ArrayList();

        try {
            String query = "SELECT   * FROM autor";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Autor a = new Autor();
                a.setIdAutor(rs.getInt("idAutor"));
                a.setNomeAutor(rs.getString("nomeAutor"));
                a.setNacionalidade(rs.getString("nacionalidade"));

                listaAutores.add(a);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao listar autores. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        return listaAutores;
    }

    public Autor read(int id) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT   * FROM autor WHERE idAutor = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                Autor a = new Autor();
                a.setIdAutor(rs.getInt("idAutor"));
                a.setNomeAutor(rs.getString("nomeAutor"));
                a.setNacionalidade(rs.getString("nacionalidade"));

                return a;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar autor. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        return null;
    }
    
    public void update(Autor a){
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "UPDATE autor "
                    + "SET nomeAutor = ?, nacionalidade = ? "
                    + "WHERE idAutor = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, a.getNomeAutor());
            stmt.setString(2, a.getNacionalidade());
            stmt.setInt(3, a.getIdAutor());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Autor editado com sucesso!");
        } 
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao editar autor. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public void destroy(Autor a){
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "DELETE FROM autor WHERE idAutor = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, a.getIdAutor());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Autor deletado com sucesso!");
        } 
        catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(null, "Não é possível excluir: existem livros vinculados a este autor.");
        }
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao deletar  autor. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
}



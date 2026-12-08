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
import model.bean.Editora;

/**
 *
 * @author Aluno
 */
public class EditoraDAO {
      public void create(Editora e) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "INSERT INTO editora(nomeEditora) VALUES(?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, e.getNomeEditora());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Editora cadastrado com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar editora. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public ArrayList<Editora> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Editora> listaEditoras = new ArrayList();

        try {
            String query = "SELECT   * FROM editora";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Editora e = new Editora();
                e.setIdEditora(rs.getInt("idEditora"));
                e.setNomeEditora(rs.getString("nomeEditora"));

                listaEditoras.add(e);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao listar editoras. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        return listaEditoras;
    }

    public Editora read(int id) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT   * FROM editora WHERE idEditora = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                Editora e = new Editora();
                e.setIdEditora(rs.getInt("idEditora"));
                e.setNomeEditora(rs.getString("nomeEditora"));

                return e;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar editora. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        return null;
    }
    
    public void update(Editora e){
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "UPDATE editora "
                    + "SET nomeEditora = ? "
                    + "WHERE idEditora = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, e.getNomeEditora());
            stmt.setInt(2, e.getIdEditora());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Editora editado com sucesso!");
        } 
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao editar editora. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public void destroy(Editora e){
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "DELETE FROM editora WHERE idEditora = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, e.getIdEditora());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Editora deletado com sucesso!");
        } 
        catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(null, "Não é possível excluir: existem livros vinculados a esta editora.");
        }
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao deletar  editora. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
}

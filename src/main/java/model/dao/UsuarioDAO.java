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
import model.bean.Usuario;

/**
 *
 * @author Aluno
 */
public class UsuarioDAO {

    public void create(Usuario u) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "INSERT INTO usuario(nomeUsuario, cpfUsuario, emailUsuario, telefoneUsuario) VALUES(?, ?, ?, ?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, u.getNomeUsuario());
            stmt.setInt(2, u.getCpfUsuario());
            stmt.setString(3, u.getEmailUsuario());
            stmt.setInt(4, u.getTelefoneUsuario());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Usuário cadastrado com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar usuário. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public ArrayList<Usuario> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Usuario> listaUsuarios = new ArrayList();

        try {
            String query = "SELECT   * FROM usuario";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("idUsuario"));
                u.setNomeUsuario(rs.getString("nomeUsuario"));
                u.setCpfUsuario(rs.getInt("cpfUsuario"));
                u.setEmailUsuario(rs.getString("emailUsuario"));
                u.setTelefoneUsuario(rs.getInt("telefoneUsuario"));

                listaUsuarios.add(u);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar usuário. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        return listaUsuarios;
    }

    public Usuario read(int id) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT   * FROM usuario WHERE idUsuario = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("idUsuario"));
                u.setNomeUsuario(rs.getString("nomeUsuario"));
                u.setCpfUsuario(rs.getInt("cpfUsuario"));
                u.setEmailUsuario(rs.getString("emailUsuario"));
                u.setTelefoneUsuario(rs.getInt("telefoneUsuario"));

                return u;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar usuário. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        return null;
    }
    
    public void update(Usuario u){
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "UPDATE usuario "
                    + "SET nomeUsuario = ?, cpfUsuario = ?, emailUsuario = ?, telefoneUsuario = ? "
                    + "WHERE idUsuario = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, u.getNomeUsuario());
            stmt.setInt(2, u.getCpfUsuario());
            stmt.setString(3, u.getEmailUsuario());
            stmt.setInt(4, u.getTelefoneUsuario());
            stmt.setInt(5, u.getIdUsuario());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Usuário editado com sucesso!");
        } 
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao editar usuário. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public void destroy(Usuario u){
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        try {
            String query = "DELETE FROM usuario WHERE idUsuario = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, u.getIdUsuario());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Usuário deletado com sucesso!");
        } 
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao deletar  usuário. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
}



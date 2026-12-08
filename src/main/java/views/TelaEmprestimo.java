/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package views;

import java.awt.Component;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.bean.Emprestimo;
import model.bean.Livro;
import model.bean.Usuario;
import model.dao.EmprestimoDAO;
import model.dao.LivroDAO;
import model.dao.UsuarioDAO;

/**
 * Novo empréstimo: escolhe usuário, datas e um ou mais livros (baixa o estoque).
 * Edição: altera usuário, datas e status (Emprestado/Devolvido); os livros de um
 * empréstimo já registrado ficam apenas visíveis.
 *
 * @author Aluno
 */
public class TelaEmprestimo extends javax.swing.JInternalFrame {
    private static final String FORMATO_DATA = "dd/MM/yyyy";
    private static final int DIAS_PRAZO = 7;

    private Emprestimo meuEmprestimo;
    private final DefaultListModel<Livro> modeloLivros = new DefaultListModel<>();

    /**
     * Creates new form TelaEmprestimo
     */
    public TelaEmprestimo() {
        initComponents();
        configurarLista();
        preencherComboUsuario();
        preencherTabela();
        limpar();
    }

    // modelo e aparência da lista de livros (mostra o estoque disponível)
    private void configurarLista() {
        lstLivros.setModel(modeloLivros);
        lstLivros.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Livro) {
                    Livro l = (Livro) value;
                    setText(l.getTitulo() + " (" + l.getQuantidade() + " disp.)");
                }
                return this;
            }
        });
    }

    //Metodo para limpar a tela
    public void limpar(){
        meuEmprestimo = null;

        if (cmbUsuario.getItemCount() > 0) {
            cmbUsuario.setSelectedIndex(0);
        }
        txtDataEmprestimo.setText(formatar(new Date()));
        txtDataDevolucao.setText(formatar(somarDias(new Date(), DIAS_PRAZO)));
        cmbStatus.setSelectedItem(EmprestimoDAO.STATUS_EMPRESTADO);
        cmbStatus.setEnabled(false);

        preencherListaLivros(); // recarrega (o estoque pode ter mudado)
        lstLivros.setEnabled(true);

        tblCadastrados.clearSelection();

        btnSalvar.setEnabled(true);
        btnEditar.setEnabled(false);
        btnExcluir.setEnabled(false);
    }

    public void preencherTabela(){
        DefaultTableModel dtm = (DefaultTableModel) tblCadastrados.getModel();
        dtm.setRowCount(0);
        EmprestimoDAO dao = new EmprestimoDAO();

        for(Emprestimo e : dao.read()) {
            StringBuilder titulos = new StringBuilder();
            for (Livro l : e.getLivros()) {
                if (titulos.length() > 0) {
                    titulos.append(", ");
                }
                titulos.append(l.getTitulo());
            }
            dtm.addRow(new Object[] {
                e.getIdEmprestimo(),
                e.getUsuario(),
                formatar(e.getDataEmprestimo()),
                formatar(e.getDataDevolucao()),
                e.getStatus(),
                titulos.toString()
            });
        }
    }

    //metodo para preencher o combobox de usuario
    public void preencherComboUsuario(){
        UsuarioDAO dao = new UsuarioDAO();

        for(Usuario u : dao.read()){
            cmbUsuario.addItem(u);
        }
    }

    public void preencherListaLivros(){
        modeloLivros.clear();
        LivroDAO dao = new LivroDAO();

        for(Livro l : dao.read()){
            modeloLivros.addElement(l);
        }
    }

    // ---------- datas ----------

    private SimpleDateFormat novoFormato() {
        SimpleDateFormat f = new SimpleDateFormat(FORMATO_DATA);
        f.setLenient(false);
        return f;
    }

    private String formatar(Date d) {
        return d == null ? "" : novoFormato().format(d);
    }

    private Date somarDias(Date d, int dias) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(d);
        cal.add(Calendar.DAY_OF_MONTH, dias);
        return cal.getTime();
    }

    // texto vazio vira null
    private Date lerData(String texto) throws ParseException {
        texto = texto.trim();
        if (texto.isEmpty()) {
            return null;
        }
        return novoFormato().parse(texto);
    }

    /**
     * Valida o formulário e preenche usuário, datas e status em "e".
     * Retorna false (mostrando a mensagem) se algo estiver inválido.
     */
    private boolean lerFormulario(Emprestimo e) {
        if (cmbUsuario.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Cadastre ao menos um usuário antes de registrar empréstimos.");
            return false;
        }
        Date emprestimo;
        Date devolucao;
        try {
            emprestimo = lerData(txtDataEmprestimo.getText());
            devolucao = lerData(txtDataDevolucao.getText());
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use o formato dd/mm/aaaa.");
            return false;
        }
        if (emprestimo == null) {
            JOptionPane.showMessageDialog(this, "Informe a data do empréstimo.");
            return false;
        }
        if (devolucao != null && devolucao.before(emprestimo)) {
            JOptionPane.showMessageDialog(this, "A data de devolução não pode ser anterior à do empréstimo.");
            return false;
        }

        e.setUsuario((Usuario) cmbUsuario.getSelectedItem());
        e.setDataEmprestimo(emprestimo);
        e.setDataDevolucao(devolucao);
        e.setStatus((String) cmbStatus.getSelectedItem());
        return true;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        cmbUsuario = new javax.swing.JComboBox<>();
        txtDataEmprestimo = new javax.swing.JTextField();
        txtDataDevolucao = new javax.swing.JTextField();
        cmbStatus = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        lstLivros = new javax.swing.JList<>();
        btnExcluir = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnSalvar = new javax.swing.JButton();
        btnLimpar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCadastrados = new javax.swing.JTable();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setTitle("Gerenciamento de Empréstimo");

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Formulário"));

        jLabel1.setText("Usuário");

        jLabel2.setText("Data empréstimo");

        jLabel3.setText("Data devolução");

        jLabel4.setText("Status");

        jLabel5.setText("Livros");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Emprestado", "Devolvido" }));

        jScrollPane2.setViewportView(lstLivros);

        btnExcluir.setText("Excluir");
        btnExcluir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcluirActionPerformed(evt);
            }
        });

        btnEditar.setText("Editar");
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });

        btnSalvar.setText("Salvar");
        btnSalvar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalvarActionPerformed(evt);
            }
        });

        btnLimpar.setText("Limpar");
        btnLimpar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimparActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbUsuario, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtDataEmprestimo)
                            .addComponent(txtDataDevolucao)
                            .addComponent(cmbStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane2)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnLimpar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSalvar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnEditar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnExcluir)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cmbUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtDataEmprestimo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtDataDevolucao, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnExcluir)
                    .addComponent(btnEditar)
                    .addComponent(btnSalvar)
                    .addComponent(btnLimpar))
                .addContainerGap())
        );

        tblCadastrados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Usuário", "Empréstimo", "Devolução", "Status", "Livros"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCadastrados.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblCadastradosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblCadastrados);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 640, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLimparActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimparActionPerformed
        limpar();
    }//GEN-LAST:event_btnLimparActionPerformed

    private void btnSalvarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalvarActionPerformed
        Emprestimo novo = new Emprestimo();
        if (!lerFormulario(novo)) {
            return;
        }
        if (lstLivros.getSelectedValuesList().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione ao menos um livro.");
            return;
        }
        for (Livro l : lstLivros.getSelectedValuesList()) {
            if (l.getQuantidade() <= 0) {
                JOptionPane.showMessageDialog(this, "O livro \"" + l.getTitulo() + "\" não tem exemplares disponíveis.");
                return;
            }
            novo.getLivros().add(l);
        }

        EmprestimoDAO dao = new EmprestimoDAO();
        if (dao.create(novo)) {
            limpar();
            preencherTabela();
        }
    }//GEN-LAST:event_btnSalvarActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        if (meuEmprestimo == null || !lerFormulario(meuEmprestimo)) {
            return;
        }

        EmprestimoDAO dao = new EmprestimoDAO();
        if (dao.update(meuEmprestimo)) {
            limpar();
            preencherTabela();
        }
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnExcluirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcluirActionPerformed
        if (meuEmprestimo == null) {
            return;
        }
        int opcao = JOptionPane.showConfirmDialog(null, "Tem certeza que deseja excluir esse empréstimo?");

        if(opcao == JOptionPane.YES_OPTION) {
            EmprestimoDAO dao = new EmprestimoDAO();
            if (dao.destroy(meuEmprestimo)) {
                limpar();
                preencherTabela();
            }
        }
    }//GEN-LAST:event_btnExcluirActionPerformed

    private void tblCadastradosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCadastradosMouseClicked
        int linha = tblCadastrados.getSelectedRow();

        if (linha != -1){
            String id = tblCadastrados.getValueAt(linha, 0).toString();

            EmprestimoDAO dao = new EmprestimoDAO();
            meuEmprestimo = dao.read(Integer.parseInt(id));
            if (meuEmprestimo == null) {
                return;
            }

            cmbUsuario.setSelectedItem(meuEmprestimo.getUsuario());
            txtDataEmprestimo.setText(formatar(meuEmprestimo.getDataEmprestimo()));
            txtDataDevolucao.setText(formatar(meuEmprestimo.getDataDevolucao()));
            cmbStatus.setSelectedItem(meuEmprestimo.getStatus());
            cmbStatus.setEnabled(true);

            preencherListaLivros();
            lstLivros.clearSelection();
            for (Livro doEmprestimo : meuEmprestimo.getLivros()) {
                for (int i = 0; i < modeloLivros.getSize(); i++) {
                    if (modeloLivros.get(i).getIdLivro() == doEmprestimo.getIdLivro()) {
                        lstLivros.addSelectionInterval(i, i);
                    }
                }
            }
            lstLivros.setEnabled(false);

            btnSalvar.setEnabled(false);
            btnEditar.setEnabled(true);
            btnExcluir.setEnabled(true);
        }
    }//GEN-LAST:event_tblCadastradosMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnExcluir;
    private javax.swing.JButton btnLimpar;
    private javax.swing.JButton btnSalvar;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<Usuario> cmbUsuario;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JList<Livro> lstLivros;
    private javax.swing.JTable tblCadastrados;
    private javax.swing.JTextField txtDataDevolucao;
    private javax.swing.JTextField txtDataEmprestimo;
    // End of variables declaration//GEN-END:variables
}

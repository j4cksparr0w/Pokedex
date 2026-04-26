package pokedexapp.gui;

import pokedexapp.util.MusicPlayer;
import pokedexapp.service.PokemonXMLService;
import pokedexapp.dao.PokemonDAO;
import pokedexapp.dao.AbilityDAO;
import pokedexapp.dao.TypeDAO;
import pokedexapp.dao.WeaknessDAO;
import pokedexapp.model.Pokemon;
import pokedexapp.model.User;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.table.DefaultTableCellRenderer;
import pokedexapp.util.RetroTheme;

public class PokemonListFrame extends javax.swing.JFrame {

    private User loggedUser;
    private PokemonDAO pokemonDAO = new PokemonDAO();
    private AbilityDAO abilityDAO = new AbilityDAO();
    private TypeDAO typeDAO = new TypeDAO();
    private WeaknessDAO weaknessDAO = new WeaknessDAO();
    private TableRowSorter<PokemonTableModel> sorter;
    private PokemonTableModel model;

    public PokemonListFrame() {
        initComponents();
        setupTable();
        setupSearchAndSorting();
        addOpenOnDoubleClick();
        loadPokemons();
        pokedexapp.util.RetroTheme.applyToFrame(this);
        pokedexapp.util.RetroTheme.styleDeleteButton(btnDelete);
        pokedexapp.util.RetroTheme.pad(panelBottom, 10, 14, 10, 14);
        MusicPlayer.playLoop("assets/music/pokemon.wav");
        setupMuteButton();

    }

    public PokemonListFrame(User user) {

        initComponents();
        this.loggedUser = user;
        pokedexapp.util.RetroTheme.applyToFrame(this);
        MusicPlayer.playLoop("assets/music/pokemon.wav");
        setupMuteButton();
        setupTable();
        tablePokemons.getColumnModel().getColumn(7).setCellRenderer(new ImageRenderer());
        tablePokemons.setRowHeight(80);
        setupSearchAndSorting();
        if (user != null && !user.getRole().equalsIgnoreCase("ADMIN")) {
            btnDelete.setVisible(false);
        }
        addOpenOnDoubleClick();
        loadPokemons();
    }

    private void setupMuteButton() {
        boolean muted = MusicPlayer.isMuted();
        tglMute.setSelected(muted);
        updateMuteButtonIcon();
    }

    private void updateMuteButtonIcon() {
        if (tglMute.isSelected()) {
            tglMute.setText("Music On");
            tglMute.setToolTipText("Unmute sound");
        } else {
            tglMute.setText("Music Off");
            tglMute.setToolTipText("Mute sound");
        }
    }

    private void loadPokemons() {
        java.util.List<pokedexapp.model.Pokemon> list = pokemonDAO.getAllPokemons();
        model.setRows(list);
        tablePokemons.revalidate();
        tablePokemons.repaint();
        applyColumnWidths();
        adjustRowHeightToImages();
        System.out.println("DEBUG rows loaded: " + model.getRowCount());

    }

    private void setupSearchAndSorting() {
        sorter = new TableRowSorter<>(model);
        tablePokemons.setRowSorter(sorter);
        if (txtSearch != null) {
            txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    applySearchFilter();
                }

                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    applySearchFilter();
                }

                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    applySearchFilter();
                }
            });
        }
    }

    private void applySearchFilter() {
        if (sorter == null) {
            return;
        }
        String q = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
        if (q.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }
        java.util.List<RowFilter<Object, Object>> orFilters = new ArrayList<>();
        int[] cols = {1, 2, 3, 4, 5, 6};
        String regex = "(?i)" + Pattern.quote(q);

        for (int c : cols) {
            orFilters.add(RowFilter.regexFilter(regex, c));
        }
        sorter.setRowFilter(RowFilter.orFilter(orFilters));
    }

    private void addOpenOnDoubleClick() {
        tablePokemons.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tablePokemons.getSelectedRow() != -1) {
                    if (loggedUser != null && "ADMIN".equalsIgnoreCase(loggedUser.getRole())) {
                        int viewRow = tablePokemons.getSelectedRow();
                        int modelRow = tablePokemons.convertRowIndexToModel(viewRow);
                        pokedexapp.model.Pokemon selected = model.getAt(modelRow);
                        new PokemonFormFrame(loggedUser, selected).setVisible(true);
                        dispose();
                    } else {
                        java.awt.Toolkit.getDefaultToolkit().beep();
                    }
                }
            }
        });
    }

    private void setupTable() {
        model = new PokemonTableModel();
        tablePokemons.setModel(model);
        tablePokemons.setDefaultEditor(Object.class, null);
        tablePokemons.setAutoCreateRowSorter(false);
        tablePokemons.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tablePokemons.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tablePokemons.setFillsViewportHeight(true);
        tablePokemons.getColumnModel().getColumn(7).setCellRenderer(new ImageRenderer());
        for (int i = 0; i < 7; i++) {
            tablePokemons.getColumnModel().getColumn(i).setCellRenderer(new TooltipTextRenderer());
        }
        applyColumnWidths();
        tablePokemons.setRowHeight(80);
    }

    private void applyColumnWidths() {

        int[] widths = {60, 170, 170, 170, 170, 220, 110, 110};
        for (int i = 0; i < widths.length; i++) {
            tablePokemons.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void adjustRowHeightToImages() {
        int imgCol = 7;
        int maxH = tablePokemons.getRowHeight();
        for (int r = 0; r < tablePokemons.getRowCount(); r++) {
            Object v = tablePokemons.getValueAt(r, imgCol);
            if (v instanceof ImageIcon icon) {
                maxH = Math.max(maxH, icon.getIconHeight() + 10);
            }
       }
        tablePokemons.setRowHeight(maxH);
    }

    static class TooltipTextRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String txt = value == null ? "" : value.toString();
            setToolTipText(txt);
            return c;
        }
    }

    static class ImageRenderer extends JLabel implements TableCellRenderer {

        public ImageRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
            setVerticalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(table.getBackground());
            }

            if (value instanceof ImageIcon icon) {
                setIcon(icon);
                setText("");
            } else {
                setIcon(null);
                setText("");
            }
            return this;
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollPokemons = new javax.swing.JScrollPane();
        tablePokemons = new javax.swing.JTable();
        panelBottom = new javax.swing.JPanel();
        btnExportXML = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSave = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        tglMute = new javax.swing.JToggleButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        tablePokemons.setAutoCreateRowSorter(true);
        tablePokemons.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Name", "Category", "Ability", "Type", "Weakness", "Legendary", "Image"
            }
        ));
        tablePokemons.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tablePokemons.setRowHeight(50);
        scrollPokemons.setViewportView(tablePokemons);

        panelBottom.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14));

        btnExportXML.setText("Export to XML");
        btnExportXML.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnExportXML.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportXMLActionPerformed(evt);
            }
        });

        jLabel1.setText("Search:");

        txtSearch.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });

        btnSave.setText("Save");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });

        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        tglMute.setText("Mute");
        tglMute.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tglMuteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelBottomLayout = new javax.swing.GroupLayout(panelBottom);
        panelBottom.setLayout(panelBottomLayout);
        panelBottomLayout.setHorizontalGroup(
            panelBottomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBottomLayout.createSequentialGroup()
                .addComponent(btnExportXML, javax.swing.GroupLayout.DEFAULT_SIZE, 167, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 79, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(txtSearch, javax.swing.GroupLayout.DEFAULT_SIZE, 271, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(btnSave, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(btnDelete, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(btnBack, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(tglMute, javax.swing.GroupLayout.DEFAULT_SIZE, 78, Short.MAX_VALUE)
                .addGap(17, 17, 17))
        );
        panelBottomLayout.setVerticalGroup(
            panelBottomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelBottomLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(panelBottomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnExportXML, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtSearch)
                    .addComponent(btnSave, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBack, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tglMute, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelBottom, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(scrollPokemons)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(scrollPokemons)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelBottom, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        MainFrame mainFrame = new MainFrame(loggedUser);
        mainFrame.setVisible(true);
        this.dispose();

    }//GEN-LAST:event_btnBackActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_SAVE);
        PokemonFormFrame addFrame = new PokemonFormFrame(loggedUser, null);
        addFrame.setVisible(true);
        this.dispose();

    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_DELETE);
        int viewRow = tablePokemons.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a Pokémon to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to delete the selected Pokémon?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int modelRow = tablePokemons.convertRowIndexToModel(viewRow);
        Pokemon p = model.getAt(modelRow);
        try {
            pokemonDAO.deletePokemon(p.getId());
            loadPokemons(); // refresh
            JOptionPane.showMessageDialog(this, "Pokémon deleted successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting Pokémon: " + ex.getMessage());
            ex.printStackTrace();
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_txtSearchActionPerformed

    private void btnExportXMLActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportXMLActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        PokemonXMLService xmlService = new PokemonXMLService();
        xmlService.exportToXML();
    }//GEN-LAST:event_btnExportXMLActionPerformed

    private void tglMuteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglMuteActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        boolean nowMuted = tglMute.isSelected();
        MusicPlayer.setMuted(nowMuted);
        updateMuteButtonIcon();

        if (!nowMuted) {
            MusicPlayer.playLoop("assets/music/pokemon.wav");
        }
    }//GEN-LAST:event_tglMuteActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PokemonListFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PokemonListFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PokemonListFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PokemonListFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PokemonListFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnExportXML;
    private javax.swing.JButton btnSave;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel panelBottom;
    private javax.swing.JScrollPane scrollPokemons;
    private javax.swing.JTable tablePokemons;
    private javax.swing.JToggleButton tglMute;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}

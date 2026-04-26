package pokedexapp.gui;
import pokedexapp.util.MusicPlayer;
import pokedexapp.model.User;
import pokedexapp.model.RssFeed;
import pokedexapp.dao.RssDAO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableCellRenderer;
import pokedexapp.gui.MainFrame;
import pokedexapp.util.RetroTheme;

public class RssFeedListFrame extends javax.swing.JFrame {

    private User loggedUser;
    private TableRowSorter<DefaultTableModel> sorter;

    public RssFeedListFrame(User user) {
        initComponents();
        this.loggedUser = user;
        setLocationRelativeTo(null);
        pokedexapp.util.RetroTheme.applyToFrame(this);
        pokedexapp.util.RetroTheme.pad(panelBottom, 10, 14, 10, 14);
        MusicPlayer.playLoop("assets/music/rss.wav");
        setupMuteButton();
        setupTable();
        setupSearch();
        loadData();
        addDoubleClickToOpen();
    }

    private void setupMuteButton() {
        boolean muted = MusicPlayer.isMuted();
        tglMute.setSelected(muted);
        updateMuteButtonIcon();
    }

    private void updateMuteButtonIcon() {
        if (tglMute.isSelected()) {
            tglMute.setText("Music ON");
            tglMute.setToolTipText("Unmute sound");
        } else {
            tglMute.setText("Music Off");
            tglMute.setToolTipText("Mute sound");
        }
    }

    public RssFeedListFrame() {
        this(null);
    }

    private void setupTable() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{},
                new String[]{"Title", "PubDate", "Image", "Link"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return c == 2 ? ImageIcon.class : String.class; // Image col
            }
        };
        tableRss.setModel(model);
        tableRss.setRowHeight(70);

        tableRss.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public void setValue(Object value) {
                if (value instanceof ImageIcon) {
                    setIcon((ImageIcon) value);
                    setText("");
                } else {
                    setIcon(null);
                    setText(value == null ? "" : value.toString());
                }
            }
        });
    }

    private void setupSearch() {
        sorter = new TableRowSorter<>((DefaultTableModel) tableRss.getModel());
        tableRss.setRowSorter(sorter);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            public void changedUpdate(DocumentEvent e) {
                filter();
            }

            private void filter() {
                String q = txtSearch.getText().trim();
                if (q.isEmpty()) {
                    sorter.setRowFilter(null);
                    return;
                }
                List<RowFilter<Object, Object>> or = new ArrayList<>();
                for (int col : new int[]{0, 1, 3}) {
                    or.add(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q), col));
                }
                sorter.setRowFilter(RowFilter.orFilter(or));
            }
        });
    }

    private void loadData() {
        DefaultTableModel m = (DefaultTableModel) tableRss.getModel();
        m.setRowCount(0);
        List<pokedexapp.model.RssFeed> feeds = new pokedexapp.dao.RssDAO().getAll();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (var f : feeds) {
            ImageIcon icon = null;
            String local = f.getLocalImagePath();
            try {
                if (local != null && !local.isBlank() && Files.exists(Paths.get(local))) {
                    ImageIcon raw = new ImageIcon(local);
                    Image scaled = raw.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
                    icon = new ImageIcon(scaled);
                }
            } catch (Exception ignore) {
            }

            m.addRow(new Object[]{
                f.getTitle(),
                f.getPubDate() == null ? "" : f.getPubDate().format(fmt),
                icon,
                f.getLink()
            });
        }
    }

    private String nz(String s) {
        return s == null ? "" : s;
    }

    static class ImageRenderer extends JLabel implements TableCellRenderer {

        ImageRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            if (v instanceof ImageIcon) {
                setIcon((ImageIcon) v);
                setText("");
            } else {
                setIcon(null);
                setText(v != null ? v.toString() : "");
            }
            return this;
        }
    }

    private void addDoubleClickToOpen() {
        tableRss.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tableRss.getSelectedRow() != -1) {
                    int viewRow = tableRss.getSelectedRow();
                    int row = tableRss.convertRowIndexToModel(viewRow);
                    String link = (String) tableRss.getModel().getValueAt(row, 3);
                    if (link != null && !link.isBlank()) {
                        try {
                            Desktop.getDesktop().browse(new URI(link));
                        } catch (Exception ex) {
                            Toolkit.getDefaultToolkit().beep();
                        }
                    }
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollRss = new javax.swing.JScrollPane();
        tableRss = new javax.swing.JTable();
        panelBottom = new javax.swing.JPanel();
        panelBottomLeft = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        panelBottomRight = new javax.swing.JPanel();
        btnBack = new javax.swing.JButton();
        tglMute = new javax.swing.JToggleButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        scrollRss.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableRssMouseClicked(evt);
            }
        });

        tableRss.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title", "PubDate", "Image", "Link"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollRss.setViewportView(tableRss);

        getContentPane().add(scrollRss, java.awt.BorderLayout.CENTER);

        lblSearch.setText("Search:");
        panelBottomLeft.add(lblSearch);

        txtSearch.setColumns(18);
        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });
        panelBottomLeft.add(txtSearch);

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
                .addComponent(panelBottomLeft, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 214, Short.MAX_VALUE)
                .addComponent(btnBack, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelBottomRight, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tglMute, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelBottomLayout.setVerticalGroup(
            panelBottomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBottomLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(panelBottomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelBottomLeft, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelBottomRight, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
            .addGroup(panelBottomLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelBottomLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBack, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tglMute, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(panelBottom, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        new MainFrame(loggedUser).setVisible(true);
        dispose();
    }//GEN-LAST:event_btnBackActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_txtSearchActionPerformed

    private void tableRssMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableRssMouseClicked
        if (evt.getClickCount() == 2 && tableRss.getSelectedRow() != -1) {
            int viewRow = tableRss.getSelectedRow();
            int row = tableRss.convertRowIndexToModel(viewRow);
            String link = (String) tableRss.getModel().getValueAt(row, 3);
            if (link != null && !link.isBlank()) {
                try {
                    Desktop.getDesktop().browse(URI.create(link));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Ne mogu otvoriti link.");
                }
            }
        }
    }//GEN-LAST:event_tableRssMouseClicked

    private void tglMuteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglMuteActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        boolean nowMuted = tglMute.isSelected();
        MusicPlayer.setMuted(nowMuted);
        updateMuteButtonIcon();
        if (!nowMuted) {
            MusicPlayer.playLoop("assets/music/rss.wav");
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
            java.util.logging.Logger.getLogger(RssFeedListFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RssFeedListFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RssFeedListFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RssFeedListFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RssFeedListFrame().setVisible(true);
            }
        });
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JPanel panelBottom;
    private javax.swing.JPanel panelBottomLeft;
    private javax.swing.JPanel panelBottomRight;
    private javax.swing.JScrollPane scrollRss;
    private javax.swing.JTable tableRss;
    private javax.swing.JToggleButton tglMute;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}

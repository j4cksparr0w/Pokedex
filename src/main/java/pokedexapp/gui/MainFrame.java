package pokedexapp.gui;

import pokedexapp.util.MusicPlayer;
import pokedexapp.model.User;
import javax.swing.JOptionPane;
import pokedexapp.dao.RssDAO;
import pokedexapp.model.Ability;
import pokedexapp.util.RetroTheme;

public class MainFrame extends javax.swing.JFrame {

    private User loggedUser;

    public MainFrame() {
        initComponents();
        applyUserContext(null);
        setLocationRelativeTo(null);
        pokedexapp.util.RetroTheme.applyToFrame(this);
        MusicPlayer.playLoop("assets/music/main_theme.wav");
        setupMuteButton();

    }

    public MainFrame(User user) {
        initComponents();
        applyUserContext(user);
        setLocationRelativeTo(null);
        pokedexapp.util.RetroTheme.applyToFrame(this);
        MusicPlayer.playLoop("assets/music/main_theme.wav");
        setupMuteButton();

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

    private void applyUserContext(User user) {
        this.loggedUser = user;

        String username = (user != null && user.getUsername() != null) ? user.getUsername() : "guest";
        setTitle("PokedexApp - " + username);
        if (lblUsername != null) {
            lblUsername.setText("Welcome, " + username + "!");
        }
        boolean isAdmin = user != null && "ADMIN".equalsIgnoreCase(user.getRole());
        if (menuItemAddPokemon != null) {
            menuItemAddPokemon.setVisible(isAdmin);
        }
        if (menuAdmin != null) {
            menuAdmin.setVisible(isAdmin);
        }
        if (menuDelete != null) {
            menuDelete.setVisible(isAdmin);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblUsername = new javax.swing.JLabel();
        tglMute = new javax.swing.JToggleButton();
        menuBar = new javax.swing.JMenuBar();
        menuAdmin = new javax.swing.JMenu();
        miLoadRss = new javax.swing.JMenuItem();
        miRssList = new javax.swing.JMenuItem();
        miDeleteAll = new javax.swing.JMenuItem();
        menuPokedex = new javax.swing.JMenu();
        menuItemPokemonList = new javax.swing.JMenuItem();
        menuItemAddPokemon = new javax.swing.JMenuItem();
        menuAbility = new javax.swing.JMenu();
        miAbilityList = new javax.swing.JMenuItem();
        miAddAbility = new javax.swing.JMenuItem();
        menuAccount = new javax.swing.JMenu();
        menuItemLogout = new javax.swing.JMenuItem();
        menuDelete = new javax.swing.JMenu();
        miDeleteAllData = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblUsername.setText("\"Welcome, [username]!\"");

        tglMute.setText("Mute");
        tglMute.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tglMuteActionPerformed(evt);
            }
        });

        menuAdmin.setText("Admin");

        miLoadRss.setText("Load from RSS");
        miLoadRss.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miLoadRssActionPerformed(evt);
            }
        });
        menuAdmin.add(miLoadRss);

        miRssList.setText("View Rss List");
        miRssList.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miRssListActionPerformed(evt);
            }
        });
        menuAdmin.add(miRssList);

        miDeleteAll.setText("Delete  RSS Feed");
        miDeleteAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miDeleteAllActionPerformed(evt);
            }
        });
        menuAdmin.add(miDeleteAll);

        menuBar.add(menuAdmin);

        menuPokedex.setText("Pokédex");

        menuItemPokemonList.setText("Pokémon List");
        menuItemPokemonList.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuItemPokemonListActionPerformed(evt);
            }
        });
        menuPokedex.add(menuItemPokemonList);

        menuItemAddPokemon.setText("Add Pokemon");
        menuItemAddPokemon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuItemAddPokemonActionPerformed(evt);
            }
        });
        menuPokedex.add(menuItemAddPokemon);

        menuBar.add(menuPokedex);

        menuAbility.setText("Ability");

        miAbilityList.setText("Ability List");
        miAbilityList.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miAbilityListActionPerformed(evt);
            }
        });
        menuAbility.add(miAbilityList);

        miAddAbility.setText("Add Ability");
        miAddAbility.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miAddAbilityActionPerformed(evt);
            }
        });
        menuAbility.add(miAddAbility);

        menuBar.add(menuAbility);

        menuAccount.setText("Account");

        menuItemLogout.setText("Logout");
        menuItemLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuItemLogoutActionPerformed(evt);
            }
        });
        menuAccount.add(menuItemLogout);

        menuBar.add(menuAccount);

        menuDelete.setText("Delete");

        miDeleteAllData.setText("Delete All Data ");
        miDeleteAllData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miDeleteAllDataActionPerformed(evt);
            }
        });
        menuDelete.add(miDeleteAllData);

        menuBar.add(menuDelete);

        setJMenuBar(menuBar);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap(265, Short.MAX_VALUE)
                        .addComponent(lblUsername, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(tglMute, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblUsername, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(232, 232, 232)
                .addComponent(tglMute, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void menuItemLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuItemLogoutActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        new LoginFrame().setVisible(true);
        this.dispose();

    }//GEN-LAST:event_menuItemLogoutActionPerformed

    private void menuItemPokemonListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuItemPokemonListActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        new PokemonListFrame(loggedUser).setVisible(true);
        this.dispose();

    }//GEN-LAST:event_menuItemPokemonListActionPerformed

    private void menuItemAddPokemonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuItemAddPokemonActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        new PokemonFormFrame(loggedUser, null).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_menuItemAddPokemonActionPerformed

    private void miDeleteAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miDeleteAllActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        int opt = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Delete ALL RSS data?",
                "Confirm",
                javax.swing.JOptionPane.YES_NO_OPTION
        );
        if (opt == javax.swing.JOptionPane.YES_OPTION) {
            try {
                int deleted = new pokedexapp.dao.RssDAO().deleteAll();
                javax.swing.JOptionPane.showMessageDialog(this, "Deleted " + deleted + " rows.");
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "Delete failed: " + ex.getMessage(),
                        "Error",
                        javax.swing.JOptionPane.ERROR_MESSAGE
                );
            }
        }

    }//GEN-LAST:event_miDeleteAllActionPerformed

    private void miLoadRssActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miLoadRssActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        new javax.swing.SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return new pokedexapp.service.RssService()
                        .fetchAndStore(pokedexapp.service.RssService.DEFAULT_FEED_URL);
            }

            @Override
            protected void done() {
                try {
                    int n = get();
                    javax.swing.JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "Loaded " + n + " items from RSS.");
                    new RssFeedListFrame(loggedUser).setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    javax.swing.JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "RSS load failed: " + ex.getMessage(),
                            "Error",
                            javax.swing.JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();

    }//GEN-LAST:event_miLoadRssActionPerformed

    private void miAbilityListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miAbilityListActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        AbilityListFrame f = new AbilityListFrame();
        f.setVisible(true);
        dispose();

    }//GEN-LAST:event_miAbilityListActionPerformed

    private void miAddAbilityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miAddAbilityActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        AbilityFormFrame f = new AbilityFormFrame(null);
        f.setVisible(true);
    }//GEN-LAST:event_miAddAbilityActionPerformed

    private void miRssListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miRssListActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        RssFeedListFrame f = new RssFeedListFrame(loggedUser);
        f.setVisible(true);
        dispose();
    }//GEN-LAST:event_miRssListActionPerformed

    private void miDeleteAllDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miDeleteAllDataActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        if (loggedUser == null || !"ADMIN".equalsIgnoreCase(loggedUser.getRole())) {
            java.awt.Toolkit.getDefaultToolkit().beep();
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Only ADMIN can delete all data.",
                    "Access denied",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int opt = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "This will PERMANENTLY delete ALL Pokémon data (Pokémon, abilities, types,\n"
                + "weaknesses, links between them) and ALL RSS feed items from the database.\n\n"
                + "This action cannot be undone.\n\n"
                + "Are you sure you want to continue?",
                "Delete ALL data",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE
        );

        if (opt != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        try {
            new pokedexapp.dao.RssDAO().deleteAllData();

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "All Pokémon and RSS data has been successfully deleted.",
                    "Delete ALL data",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Error while deleting all data:\n" + ex.getMessage(),
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_miDeleteAllDataActionPerformed

    private void tglMuteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglMuteActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        boolean nowMuted = tglMute.isSelected();
        MusicPlayer.setMuted(nowMuted);
        updateMuteButtonIcon();

        if (!nowMuted) {
            MusicPlayer.playLoop("assets/music/main_theme.wav");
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
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MainFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblUsername;
    private javax.swing.JMenu menuAbility;
    private javax.swing.JMenu menuAccount;
    private javax.swing.JMenu menuAdmin;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuDelete;
    private javax.swing.JMenuItem menuItemAddPokemon;
    private javax.swing.JMenuItem menuItemLogout;
    private javax.swing.JMenuItem menuItemPokemonList;
    private javax.swing.JMenu menuPokedex;
    private javax.swing.JMenuItem miAbilityList;
    private javax.swing.JMenuItem miAddAbility;
    private javax.swing.JMenuItem miDeleteAll;
    private javax.swing.JMenuItem miDeleteAllData;
    private javax.swing.JMenuItem miLoadRss;
    private javax.swing.JMenuItem miRssList;
    private javax.swing.JToggleButton tglMute;
    // End of variables declaration//GEN-END:variables
}

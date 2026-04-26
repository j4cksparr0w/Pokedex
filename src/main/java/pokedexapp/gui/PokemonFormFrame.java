package pokedexapp.gui;

import pokedexapp.util.MusicPlayer;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import pokedexapp.dao.PokemonDAO;
import pokedexapp.model.Pokemon;
import pokedexapp.model.User;
import pokedexapp.model.Ability;
import pokedexapp.model.Weakness;
import pokedexapp.model.PokeType;
import pokedexapp.dao.TypeDAO;
import pokedexapp.dao.WeaknessDAO;
import pokedexapp.dao.AbilityDAO;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.io.InputStream;
import java.nio.file.*;
import javax.swing.JOptionPane;
import javax.swing.TransferHandler;
import pokedexapp.util.RetroTheme;

public class PokemonFormFrame extends javax.swing.JFrame {

    private User loggedUser;
    private Pokemon editingPokemon;
    private String selectedImagePath;

    public PokemonFormFrame() {
        initComponents();
        fillComboBoxes();
        setupImageDnD();
        pokedexapp.util.RetroTheme.applyToFrame(this);
        MusicPlayer.playLoop("assets/music/pokemon.wav");
        setupMuteButton();
    }

    public PokemonFormFrame(User user, Pokemon pokemon) {
        initComponents();
        fillComboBoxes();
        setupImageDnD();
        this.loggedUser = user;
        this.editingPokemon = pokemon;
        pokedexapp.util.RetroTheme.applyToFrame(this);
        MusicPlayer.playLoop("assets/music/pokemon.wav");
        setupMuteButton();

        cmbType2.setVisible(false);
        cmbWeakness2.setVisible(false);
        cmbType2.setSelectedIndex(-1);
        cmbWeakness2.setSelectedIndex(-1);

        // Type1 listener
        cmbType1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                if (cmbType1.getSelectedIndex() != -1) {
                    cmbType2.setVisible(true);
                } else {
                    cmbType2.setVisible(false);
                    cmbType2.setSelectedIndex(-1);
                }
            }
        });

        cmbWeakness1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                if (cmbWeakness1.getSelectedIndex() != -1) {
                    cmbWeakness2.setVisible(true);
                } else {
                    cmbWeakness2.setVisible(false);
                    cmbWeakness2.setSelectedIndex(-1);
                }
            }
        });

        if (pokemon != null) {
            txtName.setText(pokemon.getName());
            txtCategory.setText(pokemon.getCategory());

            java.util.List<Integer> typeIds = pokemon.getTypeIds();
            if (typeIds != null && typeIds.size() > 0) {
                cmbType1.setSelectedItem(getTypeById(typeIds.get(0)));
                if (typeIds.size() > 1) {
                    cmbType2.setVisible(true);
                    cmbType2.setSelectedItem(getTypeById(typeIds.get(1)));
                } else {
                    cmbType2.setVisible(false);
                    cmbType2.setSelectedIndex(-1);
                }
            }

            java.util.List<Integer> weaknessIds = pokemon.getWeaknessIds();
            if (weaknessIds != null && weaknessIds.size() > 0) {
                cmbWeakness1.setSelectedItem(getWeaknessById(weaknessIds.get(0)));
                if (weaknessIds.size() > 1) {
                    cmbWeakness2.setVisible(true);
                    cmbWeakness2.setSelectedItem(getWeaknessById(weaknessIds.get(1)));
                } else {
                    cmbWeakness2.setVisible(false);
                    cmbWeakness2.setSelectedIndex(-1);
                }
            }

            java.util.List<Integer> abilityIds = pokemon.getAbilityIds();
            if (abilityIds != null && !abilityIds.isEmpty()) {
                cmbAbilities.setSelectedItem(getAbilityById(abilityIds.get(0)));
            } else {
                cmbAbilities.setSelectedIndex(-1);
            }

            chkLegendary.setSelected(pokemon.isLegendary());
            lblImagePath.setText(pokemon.getImagePath());
            if (pokemon.getImagePath() != null && !pokemon.getImagePath().isEmpty()) {
                showImagePreview(pokemon.getImagePath());
            }
        }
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

    private void fillComboBoxes() {

        cmbType1.removeAllItems();
        for (PokeType t : new TypeDAO().getAllTypes()) {
            cmbType1.addItem(t);
        }
        cmbType2.removeAllItems();
        for (PokeType t : new TypeDAO().getAllTypes()) {
            cmbType2.addItem(t);
        }

        cmbWeakness1.removeAllItems();
        for (Weakness w : new WeaknessDAO().getAllWeaknesses()) {
            cmbWeakness1.addItem(w);
        }

        cmbWeakness2.removeAllItems();
        for (Weakness w : new WeaknessDAO().getAllWeaknesses()) {
            cmbWeakness2.addItem(w);
        }

        cmbAbilities.removeAllItems();
        for (Ability a : new AbilityDAO().getAllAbilities()) {
            cmbAbilities.addItem(a);
        }

    }

    private PokeType getTypeById(Integer id) {
        for (int i = 0; i < cmbType1.getItemCount(); i++) {
            PokeType t = cmbType1.getItemAt(i);
            if (t != null && t.getId() != null && t.getId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    private Weakness getWeaknessById(Integer id) {
        for (int i = 0; i < cmbWeakness1.getItemCount(); i++) {
            Weakness w = cmbWeakness1.getItemAt(i);
            if (w != null && w.getId() != null && w.getId().equals(id)) {
                return w;
            }
        }
        return null;
    }

    private Ability getAbilityById(Integer id) {
        for (int i = 0; i < cmbAbilities.getItemCount(); i++) {
            Ability a = cmbAbilities.getItemAt(i);
            if (a != null && a.getId() != null && a.getId().equals(id)) {
                return a;
            }
        }
        return null;
    }

    private void showImagePreview(String imagePath) {
        ImageIcon icon = new ImageIcon(imagePath);
        Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        lblImagePreview.setIcon(new ImageIcon(img));
    }

    private void setupImageDnD() {
        lblImagePreview.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            @SuppressWarnings("unchecked")
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) {
                    return false;
                }
                try {
                    java.util.List<File> files
                            = (java.util.List<File>) support.getTransferable()
                                    .getTransferData(DataFlavor.javaFileListFlavor);
                    if (files == null || files.isEmpty()) {
                        return false;
                    }

                    File src = files.get(0);
                    if (!isImageFile(src)) {
                        JOptionPane.showMessageDialog(PokemonFormFrame.this,
                                "Please drop a PNG/JPG/GIF image.");
                        return false;
                    }

                    Path destDir = ensurePokemonImageDir();
                    String safeName = System.currentTimeMillis() + "_"
                            + src.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
                    Path absoluteCopy = destDir.resolve(safeName);

                    Files.copy(src.toPath(), absoluteCopy, StandardCopyOption.REPLACE_EXISTING);

                    Path rel = Paths.get("assets", "pokemon", safeName);
                    selectedImagePath = rel.toString().replace('\\', '/');

                    setPreviewImage(absoluteCopy.toFile());

                    try {
                        lblImagePath.setText(selectedImagePath);
                    } catch (Exception ignore) {
                    }

                    return true;
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(PokemonFormFrame.this,
                            "Import failed: " + ex.getMessage());
                    return false;
                }
            }
        });
    }

    private boolean isImageFile(File f) {
        String n = f.getName().toLowerCase();
        return n.endsWith(".png") || n.endsWith(".jpg")
                || n.endsWith(".jpeg") || n.endsWith(".gif");
    }

    private Path ensurePokemonImageDir() throws java.io.IOException {
        Path dir = Paths.get(System.getProperty("user.dir"), "assets", "pokemon");
        Files.createDirectories(dir);
        return dir;
    }

    private void setPreviewImage(File file) {
        int w = Math.max(64, lblImagePreview.getWidth());
        int h = Math.max(64, lblImagePreview.getHeight());
        ImageIcon raw = new ImageIcon(file.getAbsolutePath());
        Image scaled = raw.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        lblImagePreview.setIcon(new ImageIcon(scaled));
        lblImagePreview.setText("");
    }

    private String resolveImagePath() {
        if (selectedImagePath != null && !selectedImagePath.isBlank()) {
            return selectedImagePath;
        }
        String t = lblImagePath.getText();
        return (t != null && !t.isBlank()) ? t.trim() : null;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        txtCategory = new javax.swing.JTextField();
        cmbType1 = new javax.swing.JComboBox<>();
        cmbWeakness1 = new javax.swing.JComboBox<>();
        cmbAbilities = new javax.swing.JComboBox<>();
        chkLegendary = new javax.swing.JCheckBox();
        lblImagePath = new javax.swing.JLabel();
        btnChooseImage = new javax.swing.JButton();
        lblImagePreview = new javax.swing.JLabel();
        btnSave = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        cmbType2 = new javax.swing.JComboBox<>();
        cmbWeakness2 = new javax.swing.JComboBox<>();
        tglMute = new javax.swing.JToggleButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Name");

        jLabel2.setText("Category");

        jLabel3.setText("Type");

        jLabel4.setText("Weakness");

        jLabel5.setText("Ability");

        jLabel6.setText("Legendary");

        jLabel7.setText("Image");

        txtName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNameActionPerformed(evt);
            }
        });

        txtCategory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCategoryActionPerformed(evt);
            }
        });

        cmbType1.setModel(new javax.swing.DefaultComboBoxModel<>());
        cmbType1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbType1ActionPerformed(evt);
            }
        });

        cmbWeakness1.setModel(new javax.swing.DefaultComboBoxModel<>());
        cmbWeakness1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbWeakness1ActionPerformed(evt);
            }
        });

        cmbAbilities.setModel(new javax.swing.DefaultComboBoxModel<>());
        cmbAbilities.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAbilitiesActionPerformed(evt);
            }
        });

        chkLegendary.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkLegendaryActionPerformed(evt);
            }
        });

        btnChooseImage.setText("Choose Image");
        btnChooseImage.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChooseImageActionPerformed(evt);
            }
        });

        btnSave.setText("Save");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });

        btnCancel.setText("Cancel");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });

        cmbType2.setModel(new javax.swing.DefaultComboBoxModel<>());
        cmbType2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbType2ActionPerformed(evt);
            }
        });

        cmbWeakness2.setModel(new javax.swing.DefaultComboBoxModel<>());
        cmbWeakness2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbWeakness2ActionPerformed(evt);
            }
        });

        tglMute.setText("Mute");
        tglMute.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tglMuteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel5)
                            .addComponent(jLabel4)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(33, 33, 33)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(cmbAbilities, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(cmbWeakness1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(txtCategory, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                                            .addComponent(txtName, javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(cmbType1, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(cmbType2, 0, 192, Short.MAX_VALUE)
                                            .addComponent(cmbWeakness2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 221, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(chkLegendary)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(lblImagePath, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnChooseImage, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
                                        .addGap(26, 26, 26)))
                                .addComponent(lblImagePreview, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(tglMute, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(22, 22, 22))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtCategory, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbType1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbType2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbWeakness1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbWeakness2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbAbilities, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addGap(33, 33, 33))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(chkLegendary)
                                .addGap(54, 54, 54)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnChooseImage, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblImagePath, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblImagePreview, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(78, 78, 78)
                .addComponent(tglMute)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnChooseImageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChooseImageActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = fileChooser.getSelectedFile();
            lblImagePath.setText(selectedFile.getAbsolutePath());
            showImagePreview(selectedFile.getAbsolutePath());
        }
    }//GEN-LAST:event_btnChooseImageActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_SAVE);
        String name = txtName.getText().trim();
        String category = txtCategory.getText().trim();
        PokeType selectedType1 = (PokeType) cmbType1.getSelectedItem();
        PokeType selectedType2 = (PokeType) cmbType2.getSelectedItem();
        Weakness selectedWeakness1 = (Weakness) cmbWeakness1.getSelectedItem();
        Weakness selectedWeakness2 = (Weakness) cmbWeakness2.getSelectedItem();
        Ability selectedAbility = (Ability) cmbAbilities.getSelectedItem();
        boolean legendary = chkLegendary.isSelected();

        if (name.isEmpty() || category.isEmpty() || selectedType1 == null || selectedWeakness1 == null || selectedAbility == null) {
            JOptionPane.showMessageDialog(this, "All fields must be filled!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.util.ArrayList<Integer> typeIds = new java.util.ArrayList<>();
        typeIds.add(selectedType1.getId());
        if (cmbType2.isVisible() && selectedType2 != null && !selectedType2.equals(selectedType1)) {
            typeIds.add(selectedType2.getId());
        }

        java.util.ArrayList<Integer> weaknessIds = new java.util.ArrayList<>();
        weaknessIds.add(selectedWeakness1.getId());
        if (cmbWeakness2.isVisible() && selectedWeakness2 != null && !selectedWeakness2.equals(selectedWeakness1)) {
            weaknessIds.add(selectedWeakness2.getId());
        }

        java.util.ArrayList<Integer> abilityIds = new java.util.ArrayList<>();
        abilityIds.add(selectedAbility.getId());

        String finalImagePath = resolveImagePath();

        try {
            PokemonDAO dao = new PokemonDAO();

            if (editingPokemon == null) {
                Pokemon p = new Pokemon();
                p.setName(name);
                p.setCategory(category);
                p.setTypeIds(typeIds);
                p.setWeaknessIds(weaknessIds);
                p.setAbilityIds(abilityIds);
                p.setLegendary(legendary);
                p.setImagePath(finalImagePath);

                dao.insertPokemon(p);
                JOptionPane.showMessageDialog(this, "Pokémon added successfully!");
            } else {
                editingPokemon.setName(name);
                editingPokemon.setCategory(category);
                editingPokemon.setTypeIds(typeIds);
                editingPokemon.setWeaknessIds(weaknessIds);
                editingPokemon.setAbilityIds(abilityIds);
                editingPokemon.setLegendary(legendary);
                editingPokemon.setImagePath(finalImagePath);

                dao.updatePokemon(editingPokemon);
                JOptionPane.showMessageDialog(this, "Pokémon updated successfully!");
            }

            new PokemonListFrame(loggedUser).setVisible(true);
            this.dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving Pokémon: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }

    }//GEN-LAST:event_btnSaveActionPerformed

    private void txtNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNameActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_txtNameActionPerformed

    private void txtCategoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCategoryActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_txtCategoryActionPerformed

    private void cmbType1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbType1ActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_cmbType1ActionPerformed

    private void cmbWeakness1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbWeakness1ActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_cmbWeakness1ActionPerformed

    private void cmbAbilitiesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAbilitiesActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_cmbAbilitiesActionPerformed

    private void chkLegendaryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkLegendaryActionPerformed

        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_chkLegendaryActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
        new PokemonListFrame(loggedUser).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void cmbType2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbType2ActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_cmbType2ActionPerformed

    private void cmbWeakness2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbWeakness2ActionPerformed
        MusicPlayer.playEffect(MusicPlayer.SND_CLICK);
    }//GEN-LAST:event_cmbWeakness2ActionPerformed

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
            java.util.logging.Logger.getLogger(PokemonFormFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PokemonFormFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PokemonFormFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PokemonFormFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PokemonFormFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnChooseImage;
    private javax.swing.JButton btnSave;
    private javax.swing.JCheckBox chkLegendary;
    private javax.swing.JComboBox<pokedexapp.model.Ability> cmbAbilities;
    private javax.swing.JComboBox<pokedexapp.model.PokeType> cmbType1;
    private javax.swing.JComboBox<pokedexapp.model.PokeType> cmbType2;
    private javax.swing.JComboBox<pokedexapp.model.Weakness> cmbWeakness1;
    private javax.swing.JComboBox<pokedexapp.model.Weakness> cmbWeakness2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel lblImagePath;
    private javax.swing.JLabel lblImagePreview;
    private javax.swing.JToggleButton tglMute;
    private javax.swing.JTextField txtCategory;
    private javax.swing.JTextField txtName;
    // End of variables declaration//GEN-END:variables
}

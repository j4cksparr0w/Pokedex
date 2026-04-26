package pokedexapp.gui;

import pokedexapp.dao.AbilityDAO;
import pokedexapp.dao.TypeDAO;
import pokedexapp.dao.WeaknessDAO;
import pokedexapp.model.Pokemon;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class PokemonTableModel extends AbstractTableModel {

    private final String[] cols = {
        "ID", "Name", "Category", "Ability", "Type", "Weakness", "Legendary", "Image"
    };

    private final List<Pokemon> data = new ArrayList<>();
    private final AbilityDAO abilityDAO = new AbilityDAO();
    private final TypeDAO typeDAO = new TypeDAO();
    private final WeaknessDAO weaknessDAO = new WeaknessDAO();

    public void setRows(List<Pokemon> rows) {
        data.clear();
        if (rows != null) {
            data.addAll(rows);
        }
        fireTableDataChanged();
    }

    public Pokemon getAt(int row) {
        return data.get(row);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return cols.length;
    }

    @Override
    public String getColumnName(int c) {
        return cols[c];
    }

    @Override
    public boolean isCellEditable(int r, int c) {
        return false;
    }

    @Override
    public Class<?> getColumnClass(int c) {
        if (c == 0) {
            return Integer.class;
        }
        if (c == 7) {
            return ImageIcon.class;
        }
        return String.class;
    }

    @Override
    public Object getValueAt(int row, int col) {
        Pokemon p = data.get(row);
        switch (col) {
            case 0:
                return p.getId();
            case 1:
                return nz(p.getName());
            case 2:
                return nz(p.getCategory());
            case 3:
                return joinNames(p.getAbilityIds(), abilityDAO::getAbilityNameById);
            case 4:
                return joinNames(p.getTypeIds(), typeDAO::getTypeNameById);
            case 5:
                return joinNames(p.getWeaknessIds(), weaknessDAO::getWeaknessNameById);
            case 6:
                return p.isLegendary() ? "Yes" : "No";
            case 7:
                return buildIcon(p.getImagePath());
            default:
                return "";
        }
    }

    private String nz(String s) {
        return s == null ? "" : s;
    }

    private String joinNames(List<Integer> ids, Function<Integer, String> idToName) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Integer id : ids) {
            String n = idToName.apply(id);
            if (n != null && !n.isBlank()) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(n);
            }
        }
        return sb.toString();
    }

    private ImageIcon buildIcon(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        try {
            ImageIcon img = new ImageIcon(path);
            Image scaled = img.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception ignored) {
            return null;
        }
    }
}

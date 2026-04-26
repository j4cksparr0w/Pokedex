package pokedexapp.gui;

import javax.swing.table.AbstractTableModel;
import java.util.List;
import pokedexapp.model.Ability;

public class AbilityTableModel extends AbstractTableModel {

    private List<Ability> abilities;
    private final String[] columns = {"ID", "Name"};

    public void setAbilities(List<Ability> list) {
        this.abilities = list;
        fireTableDataChanged();
    }

    public Ability getAt(int row) {
        return abilities.get(row);
    }

    @Override
    public int getRowCount() {
        return abilities == null ? 0 : abilities.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Ability a = abilities.get(row);

        switch (column) {
            case 0:
                return a.getId();
            case 1:
                return a.getName();
        }
        return null;
    }
}

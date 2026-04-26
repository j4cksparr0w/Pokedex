package pokedexapp.dao;

import java.sql.*;
import java.util.*;
import pokedexapp.model.Weakness;
import pokedexapp.util.DBConnection;

public class WeaknessDAO {

    public List<Weakness> getAllWeaknesses() {
        List<Weakness> weaknesses = new ArrayList<>();
        String sql = "SELECT ID, WeaknessName FROM Weaknesses";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Weakness w = new Weakness();
                w.setId(rs.getInt("ID"));
                w.setName(rs.getString("WeaknessName"));
                weaknesses.add(w);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return weaknesses;
    }

    public String getWeaknessNameById(int id) {
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement("SELECT WeaknessName FROM Weaknesses WHERE ID = ?")) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("WeaknessName");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "";
    }

}

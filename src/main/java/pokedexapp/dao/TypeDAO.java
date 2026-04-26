package pokedexapp.dao;

import java.sql.*;
import java.util.*;
import pokedexapp.model.PokeType;
import pokedexapp.util.DBConnection;

public class TypeDAO {

    public List<PokeType> getAllTypes() {
        List<PokeType> types = new ArrayList<>();
        String sql = "SELECT ID, TypeName FROM Types";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                PokeType t = new PokeType();
                t.setId(rs.getInt("ID"));
                t.setName(rs.getString("TypeName"));
                types.add(t);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return types;
    }

    public String getTypeNameById(int id) {
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement("SELECT TypeName FROM Types WHERE ID = ?")) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("TypeName");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "";
    }

}

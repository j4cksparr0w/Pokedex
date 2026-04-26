package pokedexapp.dao;
import java.sql.*;
import java.util.*;
import pokedexapp.model.Ability;
import pokedexapp.util.DBConnection;

public class AbilityDAO {

    public List<Ability> getAllAbilities() {
        List<Ability> abilities = new ArrayList<>();
        String sql = "SELECT ID, AbilityName FROM Abilities";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Ability a = new Ability();
                a.setId(rs.getInt("ID"));
                a.setName(rs.getString("AbilityName"));
                abilities.add(a);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return abilities;
    }

    public Ability getAbilityById(int id) {
        String sql = "SELECT ID, AbilityName FROM Abilities WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Ability(rs.getInt("ID"), rs.getString("AbilityName"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void insertAbility(Ability a) throws Exception {
        String sql = "INSERT INTO Abilities (AbilityName) VALUES (?)";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, a.getName());
            stmt.executeUpdate();
        }
    }

    public void updateAbility(Ability a) throws Exception {
        String sql = "UPDATE Abilities SET AbilityName = ? WHERE ID = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, a.getName());
            stmt.setInt(2, a.getId());
            stmt.executeUpdate();
        }
    }

    public void deleteAbility(int id) {
        String sql = "DELETE FROM Abilities WHERE ID = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getAbilityNameById(Integer id) {
        if (id == null) {
            return null;
        }

        String sql = "SELECT AbilityName FROM Abilities WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("AbilityName");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}

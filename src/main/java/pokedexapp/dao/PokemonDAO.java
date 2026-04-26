package pokedexapp.dao;
import pokedexapp.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import pokedexapp.model.PokeType;
import pokedexapp.model.Weakness;
import pokedexapp.model.Ability;
import pokedexapp.model.Pokemon;

public class PokemonDAO {

    public List<Pokemon> getAllPokemons() {
        List<Pokemon> pokemons = new ArrayList<>();
        String sql = "SELECT * FROM Pokemons";
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Pokemon p = new Pokemon();
                int pokemonId = rs.getInt("ID");
                p.setId(pokemonId);
                p.setName(rs.getString("Name"));
                p.setCategory(rs.getString("Category"));
                p.setLegendary(rs.getBoolean("IsLegendary"));
                p.setImagePath(rs.getString("ImagePath"));
                p.setTypeIds(getTypeIdsForPokemon(pokemonId, conn));
                p.setWeaknessIds(getWeaknessIdsForPokemon(pokemonId, conn));
                p.setAbilityIds(getAbilityIdsForPokemon(pokemonId, conn));
                pokemons.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return pokemons;
    }

    private List<Integer> getTypeIdsForPokemon(int pokemonId, Connection conn) throws SQLException {
        List<Integer> typeIds = new ArrayList<>();
        String sql = "SELECT TypeID FROM PokemonTypes WHERE PokemonID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pokemonId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                typeIds.add(rs.getInt("TypeID"));
            }
            rs.close();
        }
        return typeIds;
    }

    private List<Integer> getWeaknessIdsForPokemon(int pokemonId, Connection conn) throws SQLException {
        List<Integer> weaknessIds = new ArrayList<>();
        String sql = "SELECT WeaknessID FROM PokemonWeaknesses WHERE PokemonID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pokemonId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                weaknessIds.add(rs.getInt("WeaknessID"));
            }
            rs.close();
        }
        return weaknessIds;
    }

    private List<Integer> getAbilityIdsForPokemon(int pokemonId, Connection conn) throws SQLException {
        List<Integer> abilityIds = new ArrayList<>();
        String sql = "SELECT AbilityID FROM PokemonAbilities WHERE PokemonID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pokemonId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                abilityIds.add(rs.getInt("AbilityID"));
            }
            rs.close();
        }
        return abilityIds;
    }

    public void insertPokemon(Pokemon pokemon) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            String sql = "INSERT INTO Pokemons (Name, Category, IsLegendary, ImagePath) VALUES (?, ?, ?, ?)";
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, pokemon.getName());
            stmt.setString(2, pokemon.getCategory());
            stmt.setBoolean(3, pokemon.isLegendary());
            stmt.setString(4, pokemon.getImagePath());
            stmt.executeUpdate();
            rs = stmt.getGeneratedKeys();
            int pokemonId = -1;
            if (rs.next()) {
                pokemonId = rs.getInt(1);
            }
            if (stmt != null) {
                stmt.close();
            }
            if (pokemon.getTypeIds() != null) {
                sql = "INSERT INTO PokemonTypes (PokemonID, TypeID) VALUES (?, ?)";
                stmt = conn.prepareStatement(sql);
                for (Integer typeId : pokemon.getTypeIds()) {
                    stmt.setInt(1, pokemonId);
                    stmt.setInt(2, typeId);
                    stmt.addBatch();
                }
                stmt.executeBatch();
                stmt.close();
            }
            if (pokemon.getWeaknessIds() != null) {
                sql = "INSERT INTO PokemonWeaknesses (PokemonID, WeaknessID) VALUES (?, ?)";
                stmt = conn.prepareStatement(sql);
                for (Integer weaknessId : pokemon.getWeaknessIds()) {
                    stmt.setInt(1, pokemonId);
                    stmt.setInt(2, weaknessId);
                    stmt.addBatch();
                }
                stmt.executeBatch();
                stmt.close();
            }
            if (pokemon.getAbilityIds() != null) {
                sql = "INSERT INTO PokemonAbilities (PokemonID, AbilityID) VALUES (?, ?)";
                stmt = conn.prepareStatement(sql);
                for (Integer abilityId : pokemon.getAbilityIds()) {
                    stmt.setInt(1, pokemonId);
                    stmt.setInt(2, abilityId);
                    stmt.addBatch();
                }
                stmt.executeBatch();
                stmt.close();
            }
            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            throw ex;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
            if (conn != null) {
                conn.close();
            }
        }
    }

    public void updatePokemon(Pokemon pokemon) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            String sql = "UPDATE Pokemons SET Name=?, Category=?, IsLegendary=?, ImagePath=? WHERE ID=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, pokemon.getName());
            stmt.setString(2, pokemon.getCategory());
            stmt.setBoolean(3, pokemon.isLegendary());
            stmt.setString(4, pokemon.getImagePath());
            stmt.setInt(5, pokemon.getId());
            stmt.executeUpdate();
            stmt.close();
            sql = "DELETE FROM PokemonTypes WHERE PokemonID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, pokemon.getId());
            stmt.executeUpdate();
            stmt.close();
            sql = "DELETE FROM PokemonWeaknesses WHERE PokemonID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, pokemon.getId());
            stmt.executeUpdate();
            stmt.close();
            sql = "DELETE FROM PokemonAbilities WHERE PokemonID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, pokemon.getId());
            stmt.executeUpdate();
            stmt.close();

            if (pokemon.getTypeIds() != null) {
                sql = "INSERT INTO PokemonTypes (PokemonID, TypeID) VALUES (?, ?)";
                stmt = conn.prepareStatement(sql);
                for (Integer typeId : pokemon.getTypeIds()) {
                    stmt.setInt(1, pokemon.getId());
                    stmt.setInt(2, typeId);
                    stmt.addBatch();
                }
                stmt.executeBatch();
                stmt.close();
            }
            if (pokemon.getWeaknessIds() != null) {
                sql = "INSERT INTO PokemonWeaknesses (PokemonID, WeaknessID) VALUES (?, ?)";
                stmt = conn.prepareStatement(sql);
                for (Integer weaknessId : pokemon.getWeaknessIds()) {
                    stmt.setInt(1, pokemon.getId());
                    stmt.setInt(2, weaknessId);
                    stmt.addBatch();
                }
                stmt.executeBatch();
                stmt.close();
            }
            if (pokemon.getAbilityIds() != null) {
                sql = "INSERT INTO PokemonAbilities (PokemonID, AbilityID) VALUES (?, ?)";
                stmt = conn.prepareStatement(sql);
                for (Integer abilityId : pokemon.getAbilityIds()) {
                    stmt.setInt(1, pokemon.getId());
                    stmt.setInt(2, abilityId);
                    stmt.addBatch();
                }
                stmt.executeBatch();
                stmt.close();
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            throw ex;
        } finally {
            if (stmt != null) {
                stmt.close();
            }
            if (conn != null) {
                conn.close();
            }
        }
    }

    public Pokemon getPokemonById(int id) {
        Pokemon pokemon = null;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Pokemons WHERE ID = ?")) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    pokemon = new Pokemon();
                    pokemon.setId(rs.getInt("ID"));
                    pokemon.setName(rs.getString("Name"));
                    pokemon.setCategory(rs.getString("Category"));
                    pokemon.setLegendary(rs.getBoolean("IsLegendary"));
                    pokemon.setImagePath(rs.getString("ImagePath"));
                    pokemon.setTypeIds(getTypeIdsForPokemon(id, conn));
                    pokemon.setWeaknessIds(getWeaknessIdsForPokemon(id, conn));
                    pokemon.setAbilityIds(getAbilityIdsForPokemon(id, conn));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return pokemon;
    }

    public List<PokeType> getAllTypes() {
        List<PokeType> list = new ArrayList<>();
        String sql = "SELECT ID, Name FROM Types";
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new PokeType(rs.getInt("ID"), rs.getString("Name")));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public List<Weakness> getAllWeaknesses() {
        List<Weakness> list = new ArrayList<>();
        String sql = "SELECT ID, Name FROM Weaknesses";
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Weakness(rs.getInt("ID"), rs.getString("Name")));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public List<Ability> getAllAbilities() {
        List<Ability> list = new ArrayList<>();
        String sql = "SELECT ID, AbilityName AS Name FROM Abilities";
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Ability(rs.getInt("ID"), rs.getString("Name")));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public void deletePokemon(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement("DELETE FROM Pokemons WHERE ID = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public void deleteAllPokemons() throws Exception {
        try (java.sql.Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (java.sql.Statement st = con.createStatement()) {

                st.executeUpdate("DELETE FROM Pokemon_Ability");
                st.executeUpdate("DELETE FROM Pokemon_Type");
                st.executeUpdate("DELETE FROM Pokemon_Weakness");

                st.executeUpdate("DELETE FROM Pokemon");
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

}

package pokedexapp.util;

import java.sql.Connection;

public class TestDB {

    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection();
            System.out.println("Successful connection to base!");
            conn.close();
        } catch (Exception e) {
            System.out.println("Base connection error!");
            e.printStackTrace();
        }
    }
}

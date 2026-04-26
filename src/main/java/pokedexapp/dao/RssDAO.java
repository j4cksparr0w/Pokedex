package pokedexapp.dao;
import pokedexapp.model.RssFeed;
import pokedexapp.util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class RssDAO {

    public void insertRssFeed(RssFeed f) throws SQLException {
        try (Connection con = DBConnection.getConnection(); CallableStatement cs = con.prepareCall("{ call InsertRSSFeed(?, ?, ?, ?, ?) }")) {
            cs.setString(1, f.getTitle());
            cs.setString(2, f.getLink());
            cs.setTimestamp(3, Timestamp.valueOf(f.getPubDate() != null ? f.getPubDate() : LocalDateTime.now()));
            cs.setString(4, f.getImageUrl());
            cs.setString(5, f.getLocalImagePath());
            cs.executeUpdate();
        }
    }

    public List<RssFeed> getAll() {
        List<RssFeed> out = new ArrayList<>();
        String sql = "{ call GetAllRSSFeeds() }";
        try (Connection con = DBConnection.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            boolean has = cs.execute();
            if (has) {
                try (ResultSet rs = cs.getResultSet()) {
                    while (rs.next()) {
                        RssFeed f = new RssFeed();
                        f.setId(rs.getInt("ID"));
                        f.setTitle(rs.getString("Title"));
                        f.setLink(rs.getString("Link"));
                        Timestamp ts = rs.getTimestamp("PubDate");
                        if (ts != null) {
                            f.setPubDate(ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
                        }
                        f.setImageUrl(rs.getString("ImageUrl"));
                        f.setLocalImagePath(rs.getString("LocalImagePath"));
                        out.add(f);
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return out;
    }

    public void deleteAllData() throws SQLException {
        try (Connection con = DBConnection.getConnection(); CallableStatement cs = con.prepareCall("{ call DeleteAllData() }")) {
            cs.executeUpdate();
        }
    }

    public int deleteAll() throws Exception {
        try (var con = DBConnection.getConnection(); var ps = con.prepareStatement("DELETE FROM RSSFeeds")) {
            return ps.executeUpdate();
        }

    }

}

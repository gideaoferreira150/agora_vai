import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlbumRepository {

    public void adicionar(Album album) {
        String sql = "INSERT INTO albums (titulo, artista, capa, ano) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, album.getTitulo());
            stmt.setString(2, album.getArtista());
            stmt.setString(3, album.getCaminhoCapa());
            stmt.setInt(4, album.getAno());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    // 🔥 Atualiza o objeto em memória
                    album.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Album> listar() {
        List<Album> albuns = new ArrayList<>();
        String sql = "SELECT * FROM albums";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Album album = new Album(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("artista"),
                        rs.getString("capa"),
                        rs.getInt("ano")
                );
                albuns.add(album);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return albuns;
    }

    public Album buscarPorId(int id) {
        String sql = "SELECT * FROM albums WHERE id = ?";
        Album album = null;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                album = new Album(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("artista"),
                        rs.getString("capa"),
                        rs.getInt("ano")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return album;
    }

    public void remover(int id) {
        String sql = "DELETE FROM albums WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

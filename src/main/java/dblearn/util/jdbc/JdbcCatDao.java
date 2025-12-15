package dblearn.util.jdbc;

import dblearn.entities.Cat;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcCatDao {

    private static Connection getConnection() throws SQLException {
        return DataSources.getH2DataSource().getConnection();
    }

    // 1. Получить кота по ID
    public static Cat getCatById(int id) {
        String sql = "SELECT * FROM CAT WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении кота по ID", e);
        }
        return null;
    }

    // 2. Получить всех котов
    public static List<Cat> getAllCats() {
        String sql = "SELECT * FROM CAT";
        List<Cat> list = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении всех котов", e);
        }

        return list;
    }

    // 3. Добавить кота
    public static int insertCat(Cat cat) {
        String sql = "INSERT INTO CAT (NAME, AGE, COLOR) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cat.getName());
            ps.setInt(2, cat.getAge());
            ps.setString(3, cat.getColor());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при добавлении кота", e);
        }

        return -1;
    }

    // 4. Обновить кота
    public static void updateCat(Cat cat) {
        String sql = "UPDATE CAT SET NAME = ?, AGE = ?, COLOR = ? WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cat.getName());
            ps.setInt(2, cat.getAge());
            ps.setString(3, cat.getColor());
            ps.setInt(4, cat.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при обновлении кота", e);
        }
    }

    // 5. Удалить кота
    public static void deleteCat(int id) {
        String sql = "DELETE FROM CAT WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при удалении кота", e);
        }
    }

    // 6. Количество строк
    public static int getCount() {
        String sql = "SELECT COUNT(*) FROM CAT";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении количества котов", e);
        }

        return 0;
    }

    // Маппинг строки ResultSet → Cat
    private static Cat mapRow(ResultSet rs) throws SQLException {
        return new Cat()
                .setId(rs.getInt("ID"))
                .setName(rs.getString("NAME"))
                .setAge(rs.getInt("AGE"))
                .setColor(rs.getString("COLOR"));
    }
}
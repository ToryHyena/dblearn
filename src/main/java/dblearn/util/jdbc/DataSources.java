package dblearn;

import dblearn.entities.Cat;
import dblearn.util.jdbc.DataSources;
import dblearn.util.jdbc.JdbcCatDao;
import lombok.SneakyThrows;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;

public class Main {

    public static void main(String[] args) {
        initDatabase();

        System.out.println("===== Работа с CAT =====");

        // 1. Получить кота с ID = 2
        System.out.println("\nКот с ID = 2:");
        System.out.println(JdbcCatDao.getCatById(2));

        // 2. Получить всех котов
        var cats = JdbcCatDao.getAllCats();
        System.out.println("\nВсе коты:");
        cats.forEach(System.out::println);

        int initialCount = JdbcCatDao.getCount();
        System.out.println("\nКоличество записей в CAT: " + initialCount);

        // 3. Добавить кота
        Cat newCat = new Cat()
                .setName("Мурзик")
                .setAge(3)
                .setColor("Серый");

        int newId = JdbcCatDao.insertCat(newCat);
        System.out.println("\nДобавлен кот (ID = " + newId + "):");
        System.out.println(JdbcCatDao.getCatById(newId));

        // 4. Обновить кота
        newCat.setId(newId).setName("Обновленный Мурзик");
        JdbcCatDao.updateCat(newCat);

        System.out.println("\nПосле обновления:");
        System.out.println(JdbcCatDao.getCatById(newId));

        // 5. Удалить кота
        JdbcCatDao.deleteCat(newId);

        System.out.println("\nПосле удаления количество записей: " + JdbcCatDao.getCount());
        System.out.println("Ожидалось: " + initialCount);
    }

    @SneakyThrows
    private static void initDatabase()  {
        try (var is = Main.class.getClassLoader().getResourceAsStream("scripts.sql")) {

            if (is == null) {
                throw new RuntimeException("Файл scripts.sql не найден в resources");
            }

            String script = new String(is.readAllBytes());

            try (Connection conn = DataSources.getH2DataSource().getConnection();
                 Statement stmt = conn.createStatement()) {

                stmt.execute(script);
            }
        }
    }
}
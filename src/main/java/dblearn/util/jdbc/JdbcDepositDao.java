package dblearn.util.jdbc;

import dblearn.entities.Deposit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * В данном классе используется JDBC для взаимодействия с БД (операции с депозитами)
 */
public class JdbcDepositDao {

    public static Deposit getFirstDeposit() {
        try (Connection connection = DataSources.getH2DataSource().getConnection()) {
            try (ResultSet resultSet = connection.createStatement().executeQuery("SELECT * FROM TB_DEPOSIT")) {
                if (resultSet.next()) {
                    Integer id = resultSet.getInt("ID");
                    String name = resultSet.getString("NAME");
                    String accountNumber = resultSet.getString("ACCOUNTNO");
                    Timestamp dateOpen = resultSet.getTimestamp("DEAL_DATE");
                    String customerId = resultSet.getString("CUSTOMERNO");
                    return new Deposit()
                            .id(id)
                            .name(name)
                            .accountNumber(accountNumber)
                            .dateOpen(dateOpen)
                            .customerId(customerId);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Deposit getDepositByCustomerId(String customerId) {
//        Получение соединения. Соединение всегда необходимо закрывать, т.к. у БД есть ограничение на их количество
        try (Connection connection = DataSources.getH2DataSource().getConnection()) {
//        Подготовка к отправке запроса, здесь ? - это параметр запроса
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM TB_DEPOSIT WHERE CUSTOMERNO = ?");
//        Установка значений параметров. Нумерация начинается с 1
            statement.setString(1, customerId);
//        Получение объекта ResultSet. Его тоже необходимо вовремя закрывать, т.к. у БД есть ограничение на количество курсоров
            try (ResultSet resultSet = statement.executeQuery()) {
//        Установка курсора на первую строку результата запроса
                if (resultSet.next()) {
//        Получение значения текущей строки по названия колонки (в данном случа "NAME"). Важно учитывать тип данных
                    String name = resultSet.getString("name");
//        Можно также получить значение по индексу колонки. Индекс колонки ACCOUNTNO - 3
                    String accountNumber = resultSet.getString(3);
                    Timestamp dateOpen = resultSet.getTimestamp("DEAL_DATE");
//        Создание объекта результата на основе полученных данных
                    return new Deposit()
                            .name(name)
                            .accountNumber(accountNumber)
                            .dateOpen(dateOpen);
                }
//        Большая часть методов классов Connection, Statement и ResultSet могут генерировать исключение SQLException, которое необходимо обрабатывать
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static List<Deposit> getDepositsByCustomerNumberAndCurrency(String customerNumber, String currencyCode) {
        Connection connection = null;
        try {
            connection = DataSources.getH2DataSource().getConnection();
            PreparedStatement statement = connection.prepareStatement("SELECT NAME, DEAL_DATE, ACCOUNTNO FROM TB_DEPOSIT WHERE CUSTOMERNO = ? AND CCY = ?");
            statement.setString(1, customerNumber);
            statement.setString(2, currencyCode);
            ResultSet resultSet = null;
            try {
                List<Deposit> depositList = new ArrayList<>();
                resultSet = statement.executeQuery();
                while (resultSet.next()) {
                    String name = resultSet.getString("NAME");
                    String accountNumber = resultSet.getString(3);
                    Timestamp dateOpen = resultSet.getTimestamp("DEAL_DATE");
                    Deposit deposit = new Deposit()
                            .name(name)
                            .accountNumber(accountNumber)
                            .dateOpen(dateOpen);
                    depositList.add(deposit);
                }
                return depositList;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
//                Закрытие ResultSet
                resultSet.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
//                Закрытие соединения
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static void updateDeposit(Deposit deposit) {
        try (Connection connection = DataSources.getH2DataSource().getConnection()) {
            PreparedStatement statement = connection
                    .prepareStatement("UPDATE TB_DEPOSIT SET NAME = ?, ACCOUNTNO = ?, DEAL_DATE = ? WHERE CUSTOMERNO = ?");
            statement.setString(1, deposit.name());
            statement.setString(2, deposit.accountNumber());
            statement.setTimestamp(3, deposit.dateOpen());
            statement.setString(4, deposit.customerId());
//            Возвращает количество измененных записей в таблице
            int rowsCount = statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

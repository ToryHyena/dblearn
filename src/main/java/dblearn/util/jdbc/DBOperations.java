package dblearn.util.jdbc;

import dblearn.entities.User;

import java.sql.*;

public class DBOperations {

    /**
     * Устанавливает тип подписания - скретч-коды, меняя поля в двух таблицах
     * @param user пользователь, для которого нужно установить новый тип подписания
     */
    public static void setScratchCodeSignType(User user) {
        try (Connection connection = DataSources.getH2DataSource().getConnection()) {
//            Первый запрос
            PreparedStatement updateRemUserChangeStatement =
                    connection.prepareStatement("UPDATE REMUSERCHANGE SET SIGNTYPE = 2 WHERE CUSTID = ?");
//            Второй запрос
            PreparedStatement updateRemoteUserStatement =
                    connection.prepareStatement("UPDATE REMOTEUSER SET SIGNDOCTYPEID = 2 WHERE LOGINNAME = ?");
            updateRemUserChangeStatement.setString(1, user.customerId());
            updateRemoteUserStatement.setString(1, user.username());
//            Отключение режима автокоммита
            connection.setAutoCommit(false);
            try {
                updateRemUserChangeStatement.executeUpdate();
                updateRemoteUserStatement.executeUpdate();
//                Сохранение изменений
                connection.commit();
            } catch (SQLException e) {
//                Откат изменений при изменении ошибок
                connection.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Вызывает процедуру, которая сбрасывает пароль пользователя на 1 и устанавливает 2FA - скретч-коды
     * @param login логин пользователя
     */
    public static void resetScratchCodes(String login) {
        try (Connection connection = DataSources.getEnterBssConnection()) {
            CallableStatement statement =
                    connection.prepareCall("{CALL RESET_TANKEYS_111111_PSW_1_by_LOGINNAME (?, ?)}");
            statement.setString(1, login);
            statement.setInt(2, 256);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Вызывает функцию, которая меняет аттрибут карты (например ее статус)
     * @param cardSerNo номер карты
     * @param attributeName имя аттрибута
     * @param attributeValue значение аттрибута
     * @return статус операции (например 'Card not found')
     */
    public static String changeCardStatus(int cardSerNo, String attributeName, String attributeValue) {
        try (Connection connection = DataSources.getEnterBssConnection()) {
//            Так вызывается функция В Oracle DB
            PreparedStatement statement =
                    connection.prepareStatement("SELECT AUTOTEST_CHANGECARD(?, ?, ?) FROM DUAL");
            statement.setInt(1, cardSerNo);
            statement.setString(2, attributeName);
            statement.setString(3, attributeValue);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Вызывает процедуру, возвращающую статус пользователя
     * @param customerId id пользователя (IN параметр процедуры)
     * @return статус пользователя (OUT параметр процедуры)
     */
    public static String getUserStatus(int customerId) {
        try (Connection connection = DataSources.getEnterBssConnection()) {
            CallableStatement statement =
                    connection.prepareCall("{CALL GET_USER_STATUS(?, ?)}");
            statement.setInt(1, customerId);
//            Таким образом регистрируются OUT (возвращаемые) параметры процедуры
            statement.registerOutParameter(2, Types.VARCHAR);
            statement.execute();
//            А так получаются значения этих OUT параметров.
//            Индекс должен быть тем же, что и порядковый номер параметра
            return statement.getString(2);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

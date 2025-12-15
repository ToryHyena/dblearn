package dblearn.util.jdbi;

import dblearn.entities.Deposit;
import dblearn.util.jdbc.DataSources;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * В данном классе используется JDBI для взаимодействия с БД (операции с депозитами)
 */
public class JdbiDepositDao {

    public static Deposit getDepositByCustomerId(int customerId) {
        DataSource dataSource = DataSources.getH2DataSource();
//        Создание экземпляра Jdbi, через этот объект ведется дальнейшая работа с БД
        Jdbi jdbi = Jdbi.create(dataSource);
//        Handle является оберткой над jdbc Connection
        try (Handle handle = jdbi.open()) {
            Map<String, Object> resultMap = handle.createQuery("SELECT * FROM TB_DEPOSIT WHERE CUSTOMERNO = ?")
//                    Установка параметров запроса (нумерация идет с 0, в отличие от jdbc, где нумерация идет с 1)
                    .bind(0, customerId)
                    .mapToMap()
                    .first();
            return new Deposit()
                    .name(resultMap.get("name").toString())
                    .accountNumber(resultMap.get("accountno").toString())
                    .dateOpen(Timestamp.valueOf(resultMap.get("deal_date").toString()));
        }
    }

    public static List<Deposit> getDepositsByCustomerNumberAndCurrency(int customerId, String currencyCode) {
        List<Deposit> depositList = new ArrayList<>();
        try (Handle handle = JdbiUtil.getH2Handle()) {
            List<Map<String, Object>> resultMapList = handle.createQuery("SELECT * FROM TB_DEPOSIT WHERE CUSTOMERNO = ?  AND CCY = ?")
                    .bind(0, customerId)
                    .bind(1, currencyCode)
                    .mapToMap()
                    .list();
            for (Map<String, Object> resultMap : resultMapList) {
                Deposit deposit = new Deposit()
                        .name(resultMap.get("name").toString())
                        .accountNumber(resultMap.get("accountno").toString())
                        .dateOpen(Timestamp.valueOf(resultMap.get("deal_date").toString()));
                depositList.add(deposit);
            }
            return depositList;
        }
    }

    public static void updateDeposit(Deposit deposit) {
        try (Handle handle = JdbiUtil.getH2Handle()) {
            handle.useTransaction(h -> {
                h.execute("UPDATE DEPOSIT SET NAME = ?, ACCOUNT_NO = ?, DEAL_DATE = ? WHERE CUSTOMERNO = ?", deposit.name(), deposit.customerId());
                h.commit();
            });
        }
    }
}

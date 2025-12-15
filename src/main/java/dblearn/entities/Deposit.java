package dblearn.entities;

import lombok.Data;
import lombok.experimental.Accessors;
import java.sql.Timestamp;

@Data
@Accessors(fluent = true)
public class Deposit {
    private Integer id;
    private String name;
    private String accountNumber;
    private String customerId;
    private String dealRef;
    private Timestamp dateOpen;
    private Timestamp maturityDate;
}

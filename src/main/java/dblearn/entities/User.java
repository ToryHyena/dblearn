package dblearn.entities;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(fluent = true)
public class User {
    private String username;
    private String password;
    private String customerId;
    private String absCustomerId;
}

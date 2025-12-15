package dblearn.util.jdbi;

import dblearn.util.jdbc.DataSources;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;

public class JdbiUtil {
    private static Jdbi h2Jdbi;

    public static Jdbi getH2Jdbi() {
        if (h2Jdbi == null) {
            h2Jdbi = Jdbi.create(DataSources.getH2DataSource());
        }
        return h2Jdbi;
    }

    public static Handle getH2Handle() {
        return getH2Jdbi().open();
    }
}

package smartappliance.db;

import java.sql.SQLException;

/** Unchecked wrapper so UI code stays readable. */
public class DbException extends RuntimeException {
    private final int code;

    public DbException(SQLException cause) {
        super(cause.getMessage(), cause);
        this.code = cause.getErrorCode();
    }

    public boolean isDuplicate() { return code == 1062; }
    public boolean isForeignKey() { return code == 1451 || code == 1452; }
}

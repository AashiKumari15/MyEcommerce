package com.ecommerce.dao;

import java.sql.SQLException;

public class PersistenceFailure extends RuntimeException {
    public PersistenceFailure(SQLException cause) {
        super("Database operation failed", cause);
    }
}

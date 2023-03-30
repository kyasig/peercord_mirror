package database;

import exception.ServerException;

public class DatabaseWrapperFactory {
    public static DatabaseWrapper getDatabaseWrapper() throws ServerException {
        // postgres is data-BASED
        // todo: multiple connections
        return PostgresWrapper.getInstance();
    }
}

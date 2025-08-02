package utilsDatabase;

import com.jcraft.jsch.JSchException;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;
import com.mongodb.client.MongoDatabase;
import utilities.Base;
import utilities.TestUtilities;

import java.util.Objects;

public class ConnectionManagerMongo {
    private static final ThreadLocal<String> dbHost = new ThreadLocal<>();
    private static final ThreadLocal<String> dbUser = new ThreadLocal<>();
    private static final ThreadLocal<String> dbPassword = new ThreadLocal<>();
    private static final ThreadLocal<String> dbName = new ThreadLocal<>();
    private static final ThreadLocal<Integer> dbPort = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> isLocalRun = new ThreadLocal<>();
    private static final ThreadLocal<MongoClient> mongoClient = new ThreadLocal<>();
    private static final ThreadLocal<MongoDatabase> database = new ThreadLocal<>();

    public static void setDbHost(String value) { dbHost.set(value); }
    public static String getDbHost() { return dbHost.get(); }
    public static void setDbUser(String value) { dbUser.set(value); }
    public static String getDbUser() { return dbUser.get(); }
    public static void setDbPassword(String value) { dbPassword.set(value); }
    public static String getDbPassword() { return dbPassword.get(); }
    public static void setDbName(String value) { dbName.set(value); }
    public static String getDbName() { return dbName.get(); }
    public static void setDbPort(Integer value) { dbPort.set(value); }
    public static Integer getDbPort() { return dbPort.get(); }
    public static void setIsLocalRun(Boolean value) { isLocalRun.set(value); }
    public static Boolean getIsLocalRun() { return isLocalRun.get(); }

    public static void connectToMongoDatabase() throws JSchException {
        setIsLocalRun(Boolean.valueOf(Base.getProperty().getProperty("isLocalRunMongo")));
        setDbHost(Base.getProperty().getProperty("mongo_Host"));
        setDbPort(Integer.valueOf(Base.getProperty().getProperty("mongo_Port")));
        setDbName(Base.getProperty().getProperty("mongo_DatabaseName"));
        setDbUser(Base.getProperty().getProperty("mongo_User"));
        setDbPassword(Base.getProperty().getProperty("mongo_Password"));
        connectToDatabaseMongo();
    }

    private static void connectToDatabaseMongo() {
        try {
            String connectionString = "mongodb://" + getDbUser() + ":" + getDbPassword() + "@" + getDbHost() + ":" + getDbPort() + "/" + getDbName();
            mongoClient.set(new MongoClient(new MongoClientURI(connectionString)));
            database.set(mongoClient.get().getDatabase(dbName.get()));
            Base.logger.info("Connected to MongoDB successfully!");
        } catch (Exception e) {
            Base.logger.error("Error connecting to Mongo Database: ", e);
        }
    }

    public static void closeMongoConnection() {
        try {
            if (!Objects.isNull(mongoClient.get())) {
                mongoClient.get().close();
                Base.logger.info("Closed the Mongo database connection");
            }
        } catch (Exception e) {
            Base.logger.warn("Error occurred while closing the Mongo database connection: ", e);
        }
    }

    public static void main(String[] args){
        try {
            Base.setProperty(TestUtilities.loadConfigProperties());
            connectToMongoDatabase();
        } catch (JSchException e) {
            Base.logger.error(e.getMessage());
        } finally {
            closeMongoConnection();
        }
    }
}

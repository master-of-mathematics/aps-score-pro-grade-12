/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package itpat.v4.backend.database;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * This class is a modified version of the DB.java class available from the following link:
 * https://drive.google.com/drive/folders/1aRajVScNk55U0t9vtN3FWUO-L9IQFMr7
 * 
 * This class (originally written by Delia Kench) establishes a connection with the APSScorePro database (MS Access).
 * It contains helpful methods to query and update the database.
 * I have also added a method so that the query will return a 2d array of Objects, for later processing in the program.
 * @author Delia Kench (Original)
 * @author Jethro Karusseit (This version)
 * @version 3.0
 * @since 2025
 */
public class Database {
    /**
     * JDBC connection URL for the APSScorePro MS Access database.
     * Points to the database file located in the resources directory.
     */
    private final String URL = "jdbc:ucanaccess://resources//APSScorePro.accdb";

    /**
     * Active database connection established at object instantiation.
     * May be null if connection fails.
     */
    private final Connection conn = getConnection();
    
    /**
     * PreparedStatement used for executing SQL queries and updates.
     * Reused across multiple database operations.
     */
    private PreparedStatement stmnt;
    
    /**
     * ResultSet containing the results of the most recent query execution.
     * Contains rows and columns returned from SELECT statements.
     */
    private ResultSet resultSet;

    /**
     * A method to execute SQL statements that will query the contents of the
     * database (SELECT).
     * 
     * @param stmt The statement to be executed on the database.
     * @return ResultSet containing the results of the query.
     * @throws SQLException
     */
    public ResultSet query(String stmt) throws SQLException
    {
        stmnt = conn.prepareStatement(stmt);
        resultSet = stmnt.executeQuery();
        return resultSet;
    }

    /**
     * This method takes a ResultSet from query() and processes it into a useful
     * 2D array of objects that can be read from to obtain actual data.
     * 
     * @param rs The ResultSet to extract the data from.
     * @throws SQLException
     * @return Object[][] A 2D Array of results.
     */
    public Object[][] processResultSet(ResultSet rs) throws SQLException {
        Object[][] resultFull;
        ResultSetMetaData meta = rs.getMetaData();
        resultFull = new Object[200][meta.getColumnCount()];
        int numRows = 0;
        while (rs.next()) {
            for (int indexOfCells = 0; indexOfCells < resultFull[numRows].length; indexOfCells++) {
                Object value = rs.getObject(indexOfCells + 1);               
                resultFull[numRows][indexOfCells] = value;
            }
            numRows++;
        }
        
        Object[][] result = new Object[numRows][meta.getColumnCount()];
        
        for (int i = 0; i < numRows; i++) {
            result[i] = resultFull[i]; 
        }
        
        return result;
    }
    
    /**
     * This method reruns the database connection in the form of a Connection 
     * object. This may be helpful when executing more advanced updates in 
     * specific circumstances that need a specific PreparedStatement.
     * 
     * @return Connection The connection to the database for more advanced queries.
     */
    public Connection getConnection() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException ex) {
            Logger.getLogger(Database.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

    /**
     * Returns a String representation of this database.
     * 
     * @return String A String representation of this database.
     */
    @Override
    public String toString() {
        return "Database{" + "conn=" + conn + ", statement=" + stmnt + ", resultSet=" + resultSet + '}';
    }
}

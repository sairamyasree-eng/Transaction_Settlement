package com.iispl.connectionpool;

import java.beans.PropertyVetoException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import com.mchange.v2.c3p0.ComboPooledDataSource;

public class ConnectionPool {
	private static ComboPooledDataSource dataSource;
	static {
		try {
			dataSource = new ComboPooledDataSource();
			
			//loading properties file
			// reading my input file called db.properties from the resources
			InputStream inputStream = new FileInputStream("resources/db.properties");
			
			//properties need to be called and to be loaded
			Properties properties = new Properties();
			properties.load(inputStream);
			
			// we are getting the details and setting the details
			dataSource.setDriverClass(properties.getProperty("DRIVER_CLASS"));
			dataSource.setJdbcUrl(properties.getProperty("URL"));
			dataSource.setUser(properties.getProperty("USER"));
			dataSource.setPassword(properties.getProperty("PASSWORD"));
			
			//Optional settings
			//c3p0 can work with defaults
			dataSource.setInitialPoolSize(5);
			dataSource.setMaxPoolSize(5);
			dataSource.setMinPoolSize(5);
			dataSource.setAcquireIncrement(5);
		} catch (IOException |PropertyVetoException e) {
			e.printStackTrace();
		}
	}
	
	public static javax.sql.DataSource getDataSource(){
		return dataSource;
	}

}

package com.parameters;
import java.io.InputStream;
import java.util.Properties;
public class PropertyReader {
    private Properties properties;
    public PropertyReader() {
        try {
            properties = new Properties();
            InputStream input = getClass().getClassLoader().getResourceAsStream("PropertyFiles/APIURI.properties");
            if (input == null) {
                throw new RuntimeException(
                        "APIURI.properties not found in src/test/resources/PropertyFiles"
                );
            }
            properties.load(input);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load properties file", e);
        }
    }
    public String getProperty(String key) {
        return properties.getProperty(key);
    }
 
}
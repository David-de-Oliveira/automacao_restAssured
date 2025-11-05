
package com.example.boleto.services;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.Properties;
public class ApiService {
    private static String baseUrl = "https://postman-echo.com";
    private static String path = "/post";
    static {
        try {
            InputStream is = ApiService.class.getClassLoader().getResourceAsStream("config.properties");
            if (is != null) {
                Properties p = new Properties();
                p.load(is);
                baseUrl = p.getProperty("endpoint.baseUrl", baseUrl);
                path = p.getProperty("endpoint.path", path);
            }
        } catch (Exception e) {
            System.out.println("Could not load config.properties, using defaults.");
        }
    }
    public static Response post(String endpointPath, JSONObject body) {
        String finalPath = (endpointPath == null || endpointPath.isEmpty()) ? path : endpointPath;
        return RestAssured.given().baseUri(baseUrl).basePath(finalPath).contentType(ContentType.JSON).body(body.toString()).post();
    }
}

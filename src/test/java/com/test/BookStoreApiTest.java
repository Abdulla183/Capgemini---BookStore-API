package com.test;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import com.parameters.DataProviderClass;
import com.parameters.PropertyReader;
import com.setup.Hooks;
import io.restassured.RestAssured;
import static io.restassured.RestAssured.*;
public class BookStoreApiTest extends Hooks {
    static String token;
    static String userId;
    static String dynamicUserName;
    PropertyReader prop = new PropertyReader();

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = prop.getProperty("base.uri");
        RestAssured.useRelaxedHTTPSValidation();
    }
   /* ================= TEST CASE 1 : Create User ================= 
     Test Case: 1
	 * Created By: Abdulla Kathwal
	 * Reviewed By: Deepali Dhole
	 * SME : Aiyathurai, Anbuchezhian
	 * Description/ Motive:To Create The USER
	 */    
    
    @Test(priority = 1,dataProvider = "bookStoreData",dataProviderClass = DataProviderClass.class)
    public void createUser(Map<String, String> data) {
        dynamicUserName = "user_" + System.currentTimeMillis();
        String body = String.format(
                "{ \"userName\":\"%s\", \"password\":\"%s\" }",
                dynamicUserName,
                data.get("password").trim()
        );
        res = given()
                .contentType("application/json")
                .body(body)
            .when()
                .post(prop.getProperty("create.user.endpoint"));
        Assert.assertEquals(res.statusCode(), 201);
        userId = res.jsonPath().getString("userID");
        Assert.assertNotNull(userId);
    }

    /* ================= TEST CASE 2 : Generate Token ================= 
     *      Test Case: 2
	 * Created By: Abdulla Kathwal
	 * Reviewed By: Deepali Dhole
	 * SME : Aiyathurai, Anbuchezhian
	 * Description/ Motive:To Log in the user and generate an authentication token
     */
    @Test(priority = 2,dataProvider = "bookStoreData",dataProviderClass = DataProviderClass.class)
    public void generateToken(Map<String, String> data) {
        String body = String.format(
                "{ \"userName\":\"%s\", \"password\":\"%s\" }",
                dynamicUserName,
                data.get("password").trim()
        );
        res = given()
                .contentType("application/json")
                .body(body)
            .when()
                .post(prop.getProperty("generate.token.endpoint"));
        Assert.assertEquals(res.statusCode(), 200);
        token = res.jsonPath().getString("token");
        Assert.assertNotNull(token);
    }

    /* ================= TEST CASE 3 : Authorize User ================= 
     * Test Case: 3
	 * Created By: Abdulla Kathwal
	 * Reviewed By: Deepali Dhole
	 * SME : Aiyathurai, Anbuchezhian
	 * Description/ Motive:To Verify that the user credentials are valid and authorized
     */
    @Test(priority = 3,dataProvider = "bookStoreData",dataProviderClass = DataProviderClass.class)
    public void authorizeUser(Map<String, String> data) {

        String body = String.format(
                "{ \"userName\":\"%s\", \"password\":\"%s\" }",
                dynamicUserName,
                data.get("password").trim()
        );
        res = given()
                .contentType("application/json")
                .body(body)
            .when()
                .post(prop.getProperty("authorized.endpoint"));

        Assert.assertEquals(res.statusCode(), 200);
        Assert.assertEquals(res.asString(), "true");
    }
    
    /* =================    TEST CASE 4 : Get User      ================= 
     *      * Test Case: 4
	 * Created By: Abdulla Kathwal
	 * Reviewed By: Deepali Dhole
	 * SME : Aiyathurai, Anbuchezhian
	 * Description/ Motive:To Add books to the created user 
	 */

@Test(priority = 4,dataProvider = "bookStoreData",dataProviderClass = DataProviderClass.class)

public void getUser(Map<String, String> data) {
    String endpoint = prop.getProperty("get.user.endpoint")
                         .replace("{userId}", userId);
    res = given()
            .header("Authorization", "Bearer " + token)
        .when()
            .get(endpoint);
    Assert.assertEquals(res.statusCode(), 200);
    Assert.assertEquals(res.jsonPath().getString("userId"), userId);
    test.info("Fetched User Details → Status: " + res.statusCode());

}
    /* ================= TEST CASE 5 : Add Books (ONE BY ONE ) ================= 
     *      * Test Case: 5
	 * Created By: Abdulla Kathwal
	 * Reviewed By: Deepali Dhole
	 * SME : Aiyathurai, Anbuchezhian
	 * Description/ Motive:To Add books to the created user 
     */
	@Test(priority = 5, dataProvider = "bookStoreData", dataProviderClass = DataProviderClass.class)
	public void addThreeBooks(Map<String, String> data) {
		String[] isbns = { data.get("isbn1").trim(), data.get("isbn2").trim(), data.get("isbn3").trim() };
		for (String isbn : isbns) {
			String body = String.format("{ \"userId\":\"%s\", \"collectionOfIsbns\":[{\"isbn\":\"%s\"}] }", userId,
					isbn);
			res = given().header("Authorization", "Bearer " + token).contentType("application/json").body(body).when()
					.post(prop.getProperty("add.book.endpoint"));
			test.info("Added Book ISBN: " + isbn + " → Status: " + res.statusCode());
			Assert.assertEquals(res.statusCode(), 201);
		}
		test.pass(" All 3 books added successfully");
	}

    /* ================= TEST CASE 6 : Delete Books ================= 
     *      * Test Case: 6
	 * Created By: Abdulla Kathwal
	 * Reviewed By: Deepali Dhole
	 * SME : Aiyathurai, Anbuchezhian
	 * Description/ Motive:To Delete The Books 
     */
    @Test(priority = 6,dataProvider = "bookStoreData",dataProviderClass = DataProviderClass.class)
    	public void deleteThreeBooks(Map<String, String> data) {
    	    String[] isbns = {
    	        data.get("isbn1").trim(),
    	        data.get("isbn2").trim(),
    	        data.get("isbn3").trim()
    	    };
    	    for (String isbn : isbns) {
    	        String body = String.format(
    	            "{ \"userId\":\"%s\", \"isbn\":\"%s\" }",
    	            userId,
    	            isbn
    	        );
    	        res = given()
    	                .header("Authorization", "Bearer " + token)
    	                .contentType("application/json")
    	                .body(body)
    	                .when()
    	                .delete(prop.getProperty("delete.book.endpoint"));
    	        test.info("Deleted Book ISBN: " + isbn + " → Status: " + res.statusCode());
    	        Assert.assertEquals(res.statusCode(), 204);
    	    }
    	    test.pass(" All 3 books deleted successfully");
    	}
}

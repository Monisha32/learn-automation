package tests;

import framework.api.ApiSpecs;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ApiTests {

    @Test(priority = 1, description = "Verify GET request to fetch all posts")
    public void testGetAllPosts() {
        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .extract()
                .response();

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertTrue(response.jsonPath().getList("$").size() > 0, "Posts list should not be empty");
    }

    @Test(priority = 2, description = "Verify GET request to fetch a specific post")
    public void testGetSinglePost() {
        int postId = 1;

        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .when()
                .get("/posts/" + postId)
                .then()
                .statusCode(200)
                .body("id", equalTo(postId))
                .body("userId", notNullValue())
                .body("title", notNullValue())
                .body("body", notNullValue())
                .extract()
                .response();

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertEquals(response.jsonPath().getInt("id"), postId, "Post ID should match");
    }

    @Test(priority = 3, description = "Verify POST request to create a new post")
    public void testCreatePost() {
        String requestBody = "{\n" +
                "  \"title\": \"Test Post from Automation\",\n" +
                "  \"body\": \"This is a test post created via API automation\",\n" +
                "  \"userId\": 1\n" +
                "}";

        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .body(requestBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .body("title", equalTo("Test Post from Automation"))
                .body("body", equalTo("This is a test post created via API automation"))
                .body("userId", equalTo(1))
                .body("id", notNullValue())
                .extract()
                .response();

        Assert.assertEquals(response.getStatusCode(), 201, "Status code should be 201 for created resource");
        Assert.assertNotNull(response.jsonPath().get("id"), "Created post should have an ID");
    }

    @Test(priority = 4, description = "Verify PUT request to update a post")
    public void testUpdatePost() {
        int postId = 1;
        String requestBody = "{\n" +
                "  \"id\": " + postId + ",\n" +
                "  \"title\": \"Updated Test Post\",\n" +
                "  \"body\": \"This post has been updated via PUT request\",\n" +
                "  \"userId\": 1\n" +
                "}";

        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .body(requestBody)
                .when()
                .put("/posts/" + postId)
                .then()
                .statusCode(200)
                .body("id", equalTo(postId))
                .body("title", equalTo("Updated Test Post"))
                .body("body", equalTo("This post has been updated via PUT request"))
                .extract()
                .response();

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200 for updated resource");
    }

    @Test(priority = 5, description = "Verify PATCH request to partially update a post")
    public void testPartialUpdatePost() {
        int postId = 1;
        String requestBody = "{\n" +
                "  \"title\": \"Partially Updated Title\"\n" +
                "}";

        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .body(requestBody)
                .when()
                .patch("/posts/" + postId)
                .then()
                .statusCode(200)
                .body("id", equalTo(postId))
                .body("title", equalTo("Partially Updated Title"))
                .extract()
                .response();

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200 for patched resource");
    }

    @Test(priority = 6, description = "Verify DELETE request to delete a post")
    public void testDeletePost() {
        int postId = 1;

        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .when()
                .delete("/posts/" + postId)
                .then()
                .statusCode(200)
                .extract()
                .response();

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200 for deleted resource");
    }

    @Test(priority = 7, description = "Verify GET request for non-existent post returns 404")
    public void testGetNonExistentPost() {
        int nonExistentPostId = 99999;

        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .when()
                .get("/posts/" + nonExistentPostId)
                .then()
                .statusCode(404)
                .extract()
                .response();

        Assert.assertEquals(response.getStatusCode(), 404, "Status code should be 404 for non-existent resource");
    }

    @Test(priority = 8, description = "Verify GET request with query parameters")
    public void testGetPostsByUserId() {
        int userId = 1;

        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .queryParam("userId", userId)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("userId", everyItem(equalTo(userId)))
                .extract()
                .response();

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertTrue(response.jsonPath().getList("$").size() > 0, "Should return posts for user " + userId);
    }

    @Test(priority = 9, description = "Verify response time is acceptable")
    public void testResponseTime() {
        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .when()
                .get("/posts/1")
                .then()
                .statusCode(200)
                .time(lessThan(3000L))
                .extract()
                .response();

        long responseTime = response.getTime();
        Assert.assertTrue(responseTime < 3000, "Response time should be less than 3000ms, but was: " + responseTime + "ms");
    }

    @Test(priority = 10, description = "Verify response headers")
    public void testResponseHeaders() {
        Response response = given()
                .spec(ApiSpecs.getRequestSpec())
                .when()
                .get("/posts/1")
                .then()
                .statusCode(200)
                .header("Content-Type", containsString("application/json"))
                .extract()
                .response();

        String contentType = response.getHeader("Content-Type");
        Assert.assertTrue(contentType.contains("application/json"),
                "Content-Type header should contain 'application/json'");
    }
}

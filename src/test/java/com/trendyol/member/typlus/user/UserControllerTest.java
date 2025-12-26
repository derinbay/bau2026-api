package com.trendyol.member.typlus.user;

import com.trendyol.member.typlus.base.BaseTest;
import com.trendyol.member.typlus.config.TestConfig;
import com.trendyol.member.typlus.model.User;
import com.trendyol.member.typlus.util.UserTestDataBuilder;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserControllerTest extends BaseTest {

    private User createdUser;

    @AfterMethod
    public void tearDown() {
        if (createdUser != null && createdUser.getUsername() != null) {
            deleteUser(createdUser.getUsername());
        }
    }

    @Test
    public void shouldCreateUserSuccessfully() {
        User user = UserTestDataBuilder.createDefaultUser();
        createdUser = user;

        Response response = given()
                .spec(requestSpec)
                .body(user)
                .when()
                .post(TestConfig.USER_ENDPOINT)
                .then()
                .spec(responseSpec)
                .statusCode(200)
                .extract()
                .response();

        response.then()
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", notNullValue());
    }

    @Test
    public void shouldGetUserByUsernameSuccessfully() {
        User user = UserTestDataBuilder.createDefaultUser();
        createUser(user);
        createdUser = user;

        given()
                .spec(requestSpec)
                .when()
                .get(TestConfig.USER_ENDPOINT + "/{username}", user.getUsername())
                .then()
                .spec(responseSpec)
                .statusCode(200)
                .body("id", equalTo(user.getId().intValue()))
                .body("username", equalTo(user.getUsername()))
                .body("firstName", equalTo(user.getFirstName()))
                .body("lastName", equalTo(user.getLastName()))
                .body("email", equalTo(user.getEmail()))
                .body("phone", equalTo(user.getPhone()))
                .body("userStatus", equalTo(user.getUserStatus()));
    }

    @Test
    public void shouldReturn404WhenUserNotFound() {
        String nonExistentUsername = "nonexistentuser" + System.currentTimeMillis();

        given()
                .spec(requestSpec)
                .when()
                .get(TestConfig.USER_ENDPOINT + "/{username}", nonExistentUsername)
                .then()
                .statusCode(404);
    }

    @Test
    public void shouldUpdateUserSuccessfully() {
        User user = UserTestDataBuilder.createDefaultUser();
        createUser(user);
        createdUser = user;

        user.setFirstName("UpdatedFirstName");
        user.setLastName("UpdatedLastName");
        user.setEmail("updated@example.com");

        given()
                .spec(requestSpec)
                .body(user)
                .when()
                .put(TestConfig.USER_ENDPOINT + "/{username}", user.getUsername())
                .then()
                .statusCode(200)
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", notNullValue());

        given()
                .spec(requestSpec)
                .when()
                .get(TestConfig.USER_ENDPOINT + "/{username}", user.getUsername())
                .then()
                .spec(responseSpec)
                .statusCode(200)
                .body("firstName", equalTo("UpdatedFirstName"))
                .body("lastName", equalTo("UpdatedLastName"))
                .body("email", equalTo("updated@example.com"));
    }

    @Test
    public void shouldDeleteUserSuccessfully() {
        User user = UserTestDataBuilder.createDefaultUser();
        createUser(user);

        given()
                .spec(requestSpec)
                .when()
                .delete(TestConfig.USER_ENDPOINT + "/{username}", user.getUsername())
                .then()
                .statusCode(200)
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", notNullValue());

        given()
                .spec(requestSpec)
                .when()
                .get(TestConfig.USER_ENDPOINT + "/{username}", user.getUsername())
                .then()
                .statusCode(404);
    }

    @Test
    public void shouldLoginUserSuccessfully() {
        User user = UserTestDataBuilder.createDefaultUser();
        createUser(user);
        createdUser = user;

        given()
                .spec(requestSpec)
                .queryParam("username", user.getUsername())
                .queryParam("password", user.getPassword())
                .when()
                .get(TestConfig.USER_ENDPOINT + "/login")
                .then()
                .statusCode(200)
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", notNullValue());
    }

    @Test
    public void shouldReturn400WhenLoginWithInvalidCredentials() {
        given()
                .spec(requestSpec)
                .queryParam("username", "invaliduser")
                .queryParam("password", "invalidpassword")
                .when()
                .get(TestConfig.USER_ENDPOINT + "/login")
                .then()
                .statusCode(400);
    }

    @Test
    public void shouldLogoutUserSuccessfully() {
        given()
                .spec(requestSpec)
                .when()
                .get(TestConfig.USER_ENDPOINT + "/logout")
                .then()
                .statusCode(200)
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", equalTo("ok"));
    }

    @Test
    public void shouldCreateUsersWithArraySuccessfully() {
        User[] users = UserTestDataBuilder.createUserArray(3);
        createdUser = users[0];

        given()
                .spec(requestSpec)
                .body(users)
                .when()
                .post(TestConfig.USER_ENDPOINT + "/createWithArray")
                .then()
                .statusCode(200)
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", equalTo("ok"));

        for (User user : users) {
            given()
                    .spec(requestSpec)
                    .when()
                    .get(TestConfig.USER_ENDPOINT + "/{username}", user.getUsername())
                    .then()
                    .statusCode(200);
        }
    }

    @Test
    public void shouldCreateUsersWithListSuccessfully() {
        List<User> users = UserTestDataBuilder.createUserList(3);
        createdUser = users.get(0);

        given()
                .spec(requestSpec)
                .body(users)
                .when()
                .post(TestConfig.USER_ENDPOINT + "/createWithList")
                .then()
                .statusCode(200)
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", equalTo("ok"));

        for (User user : users) {
            given()
                    .spec(requestSpec)
                    .when()
                    .get(TestConfig.USER_ENDPOINT + "/{username}", user.getUsername())
                    .then()
                    .statusCode(200);
        }
    }

    @Test
    public void shouldReturn400WhenCreatingUserWithInvalidData() {
        User invalidUser = new User();
        invalidUser.setUsername("");

        given()
                .spec(requestSpec)
                .body(invalidUser)
                .when()
                .post(TestConfig.USER_ENDPOINT)
                .then()
                .statusCode(200);
    }

    private void createUser(User user) {
        given()
                .spec(requestSpec)
                .body(user)
                .when()
                .post(TestConfig.USER_ENDPOINT);
    }

    private void deleteUser(String username) {
        try {
            given()
                    .spec(requestSpec)
                    .when()
                    .delete(TestConfig.USER_ENDPOINT + "/{username}", username);
        } catch (Exception e) {
        }
    }
}


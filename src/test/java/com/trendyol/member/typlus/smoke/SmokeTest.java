package com.trendyol.member.typlus.smoke;

import com.trendyol.member.typlus.base.BaseTest;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;

public class SmokeTest extends BaseTest {

    @Test
    public void shouldReturnAvailablePetsSuccessfully() {
        given()
                .spec(requestSpec)
                .queryParam("status", "available")
                .when()
                .get("/pet/findByStatus")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id[0]", notNullValue())
                .body("size()", greaterThan(0));
    }
}



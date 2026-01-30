import io.restassured.response.Response;
import model.Courier;
import model.CourierCredentials;
import model.Order;

import static io.restassured.RestAssured.given;

public class ApiClient {

    public Response createCourier(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post("/courier");
    }

    public Response loginCourier(CourierCredentials credentials) {
        return given()
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post("/courier/login");
    }

    public Response deleteCourier(String id) {
        return given()
                .header("Content-type", "application/json")
                .when()
                .delete("/courier/" + id);
    }

    public Response createOrder(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post("/orders");
    }

    public Response getOrdersList() {
        return given()
                .header("Content-type", "application/json")
                .when()
                .get("/orders");
    }

    public Response getOrderByTrack(int track) {
        return given()
                .header("Content-type", "application/json")
                .queryParam("t", track)
                .when()
                .get("/orders/track");
    }

    public Response acceptOrder(int orderId, int courierId) {
        return given()
                .header("Content-type", "application/json")
                .queryParam("courierId", courierId)
                .when()
                .put("/orders/accept/" + orderId);
    }
}
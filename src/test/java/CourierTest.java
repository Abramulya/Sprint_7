import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import io.restassured.response.Response;
import model.Courier;
import model.CourierCredentials;

import static org.hamcrest.Matchers.*;

@RunWith(Parameterized.class)
@DisplayName("Тесты API курьера")
public class CourierTest extends BaseTest {
    private final String login;
    private final String password;
    private final String firstName;

    public CourierTest(String login, String password, String firstName) {
        this.login = login;
        this.password = password;
        this.firstName = firstName;
    }



    @Parameterized.Parameters(name = "Логин: {0}, Пароль: {1}, Имя: {2}")
    public static Object[][] getTestData() {
        return new Object[][] {
                {"test_courier_" + System.currentTimeMillis(), "password123", "Иван"},
                {"courier_" + System.currentTimeMillis(), "qwerty", "Анна"}
        };
    }

    @Test
    @DisplayName("Курьера можно создать")
    public void testCreateCourierSuccess() {
        Courier courier = new Courier(login, password, firstName);
        Response response = apiClient.createCourier(courier);

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    public void testCreateDuplicateCourier() {
        Courier courier = new Courier(login, password, firstName);
        apiClient.createCourier(courier);

        Response response = apiClient.createCourier(courier);

        response.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Создание курьера без логина")
    public void testCreateCourierWithoutLogin() {
        Courier courier = new Courier(null, password, firstName);
        Response response = apiClient.createCourier(courier);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без пароля")
    public void testCreateCourierWithoutPassword() {
        Courier courier = new Courier(login, null, firstName);
        Response response = apiClient.createCourier(courier);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Курьер может авторизоваться")
    public void testLoginCourierSuccess() {
        Courier courier = new Courier(login, password, firstName);
        apiClient.createCourier(courier);

        CourierCredentials credentials = new CourierCredentials(login, password);
        Response response = apiClient.loginCourier(credentials);

        response.then()
                .statusCode(200)
                .body("id", notNullValue());

        courierId = response.then().extract().path("id").toString();
    }

    @Test
    @DisplayName("Авторизация с неверным паролем")
    public void testLoginWithWrongPassword() {
        Courier courier = new Courier(login, password, firstName);
        apiClient.createCourier(courier);

        CourierCredentials credentials = new CourierCredentials(login, "wrong_password");
        Response response = apiClient.loginCourier(credentials);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));

        CourierCredentials correctCredentials = new CourierCredentials(login, password);
        Response loginResponse = apiClient.loginCourier(correctCredentials);
        String id = loginResponse.then().extract().path("id").toString();
        apiClient.deleteCourier(id);
    }

    @Test
    @DisplayName("Авторизация с несуществующим логином")
    public void testLoginWithNonExistentLogin() {
        CourierCredentials credentials = new CourierCredentials("nonexistent_login_" + System.currentTimeMillis(), "password");
        Response response = apiClient.loginCourier(credentials);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация без логина")
    public void testLoginWithoutLogin() {
        CourierCredentials credentials = new CourierCredentials(null, password);
        Response response = apiClient.loginCourier(credentials);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация без пароля")
    public void testLoginWithoutPassword() {
        CourierCredentials credentials = new CourierCredentials(login, null);
        Response response = apiClient.loginCourier(credentials);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }
}
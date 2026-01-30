import io.restassured.RestAssured;
import org.junit.After;
import org.junit.Before;

public class BaseTest {
    protected ApiClient apiClient;
    protected String courierId;

    @Before
    public void setUp() {
        apiClient = new ApiClient();
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru/api/v1";
    }

    @After
    public void tearDown() {
        if (courierId != null) {
            apiClient.deleteCourier(courierId);
        }
    }
}
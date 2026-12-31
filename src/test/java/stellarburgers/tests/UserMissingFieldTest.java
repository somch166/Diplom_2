package stellarburgers.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import stellarburgers.api.UserApi;
import stellarburgers.models.User;

import java.util.Arrays;
import java.util.Collection;

import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.*;

@Epic("Stellar Burgers API")
@Feature("Создание пользователя")
@RunWith(Parameterized.class)
public class UserMissingFieldTest {

    private final String email;
    private final String password;
    private final String name;

    public UserMissingFieldTest(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    @Parameterized.Parameters(name = "email={0}, password={1}, name={2}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {null, "password", "Username"},
                {"test@yandex.ru", null, "Username"},
                {"test@yandex.ru", "password", null}
        });
    }

    @Test
    @Story("Создание пользователя без обязательного поля")
    @Description("При незаполненном обязательном поле возвращается 403 и сообщение об обязательных полях")
    public void createUserWithMissingFieldFail() {
        UserApi userApi = new UserApi();
        User user = new User(email, password, name);

        Response response = userApi.createUser(user);

        assertEquals(SC_FORBIDDEN, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Email, password and name are required fields",
                response.jsonPath().getString("message"));
    }
}
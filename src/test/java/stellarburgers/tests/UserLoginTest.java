package stellarburgers.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import stellarburgers.api.UserApi;
import stellarburgers.models.User;

import java.util.UUID;

import static org.junit.Assert.*;

@Epic("Stellar Burgers API")
@Feature("Логин пользователя")
public class UserLoginTest {

    private UserApi userApi;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userApi = new UserApi();
        String unique = UUID.randomUUID().toString();
        user = new User("login_" + unique + "@yandex.ru", "pass_" + unique, "Login_" + unique);
        Response createResponse = userApi.createUser(user);
        accessToken = createResponse.jsonPath().getString("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userApi.deleteUser(accessToken);
        }
    }

    @Test
    @Story("Вход под существующим пользователем")
    @Description("POST /api/auth/login возвращает 200, success=true, токены и данные пользователя")
    public void loginExistingUserSuccess() {
        Response response = userApi.loginUser(user);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(user.getEmail(), response.jsonPath().getString("user.email"));
        assertEquals(user.getName(), response.jsonPath().getString("user.name"));
        String token = response.jsonPath().getString("accessToken");
        assertNotNull(token);
        assertTrue(token.startsWith("Bearer "));
        assertNotNull(response.jsonPath().getString("refreshToken"));
    }

    @Test
    @Story("Вход с неверным логином и паролем")
    @Description("POST /api/auth/login с неверными данными возвращает 401 и сообщение об ошибке")
    public void loginWithWrongCredentialsFail() {
        User wrongUser = new User(user.getEmail(), "wrong_password", user.getName());

        Response response = userApi.loginUser(wrongUser);

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("email or password are incorrect", response.jsonPath().getString("message"));
    }
}
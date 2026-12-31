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

import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.*;

@Epic("Stellar Burgers API")
@Feature("Создание пользователя")
public class UserRegistrationTest {

    private UserApi userApi;
    private User createdUser;
    private String createdToken;

    @Before
    public void setUp() {
        userApi = new UserApi();
    }

    @After
    public void tearDown() {
        if (createdToken != null) {
            userApi.deleteUser(createdToken);
        }
    }

    private User generateUser() {
        String unique = UUID.randomUUID().toString();
        return new User("user_" + unique + "@yandex.ru", "pass_" + unique, "Name_" + unique);
    }

    @Test
    @Story("Успешное создание уникального пользователя")
    @Description("POST /api/auth/register возвращает 200, success=true, токены и данные пользователя")
    public void createUniqueUserSuccess() {
        createdUser = generateUser();

        Response response = userApi.createUser(createdUser);

        assertEquals(SC_OK, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(createdUser.getEmail(), response.jsonPath().getString("user.email"));
        assertEquals(createdUser.getName(), response.jsonPath().getString("user.name"));
        createdToken = response.jsonPath().getString("accessToken");
        assertNotNull(createdToken);
        assertTrue(createdToken.startsWith("Bearer "));
        assertNotNull(response.jsonPath().getString("refreshToken"));
    }

    @Test
    @Story("Создание уже зарегистрированного пользователя")
    @Description("Повторная регистрация возвращает 403 и сообщение User already exists")
    public void createDuplicateUserFail() {
        createdUser = generateUser();
        Response firstResponse = userApi.createUser(createdUser);
        createdToken = firstResponse.jsonPath().getString("accessToken");

        Response secondResponse = userApi.createUser(createdUser);

        assertEquals(SC_FORBIDDEN, secondResponse.statusCode());
        assertFalse(secondResponse.jsonPath().getBoolean("success"));
        assertEquals("User already exists", secondResponse.jsonPath().getString("message"));
    }
}
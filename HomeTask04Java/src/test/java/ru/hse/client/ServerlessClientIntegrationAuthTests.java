package ru.hse.client;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hse.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ServerlessClientIntegrationAuthTests {
    @Mock
    IAuthorizationSource authSource;
    @Mock
    IAccountDataSource dataSource;
    Client client;
    @BeforeEach
    public void beforeTest(){
        // ...
    }
    @Test
    public void clientLoginCorrectSuccess() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        client = new Client(authSource, dataSource);

        //act
        Account a = client.login(correctLogin, correctPassword);

        //assert(tends to be 2 tests btw)
        assertNotNull(a,"Account is null after succeed login");
        assertEquals(sessionId, a.activeSession, "Active session incorrect after correct login");
    }
    @ValueSource(ints = { OperationResponse.CONNECTION_ERROR, OperationResponse.NO_USER_INCORRECT_PASSWORD, OperationResponse.ALREADY_LOGGED })
    @ParameterizedTest
    public void clientLoginExceptions(int exceptionCode) throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(exceptionCode, exceptionCode == OperationResponse.ALREADY_LOGGED ? sessionId : null));

        client = new Client(authSource, dataSource);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> client.login(correctLogin, correctPassword),
                        "Exception not thrown after some server code("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        //assert
        assertEquals(exceptionCode, exc.response.code, "Exception code is not relevant to server answer");
    }
    @Test
    public void clientLogoutLoginCorrectSuccess() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        client.logout(a);

        //act
        a = client.login(correctLogin, correctPassword);

        //assert
        assertNotNull(a,"Login - logout - login sequence needs to be succeed but it is not");
    }
    @Test
    public void clientLoginLoginAlreadyLogged() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId))
                .thenReturn(new OperationResponse(OperationResponse.ALREADY_LOGGED, sessionId));

        //arrange 2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> client.login(correctLogin, correctPassword),
                        "Exception not thrown for login after some server code("+OperationResponse.codeToErrorMessage(OperationResponse.ALREADY_LOGGED)+")");

        //assert
        assertEquals(OperationResponse.ALREADY_LOGGED, exc.response.code,"Logout failed after succeed local login");
    }
    @Test
    public void clientLogoutNotLoggedRemote() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.NOT_LOGGED_RESPONSE);

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin,correctPassword);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class,() -> client.logout(a));

        //assert
        assertNotNull(exc, "server returned not logged logout is not resulted by non-empty exeption");
        assertNotNull(exc.response, "server returned not logged logout causes null response");
        assertEquals(OperationResponse.NOT_LOGGED, exc.response.code, "server returned not logged logout causes non NOT LOGGER return code");
    }
    @Test
    public void clientLogoutNotLoggedLocal() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        client = new Client(authSource, dataSource);
        Account a = new Account(correctLogin);//white box :( why :(?
        a.activeSession = sessionId;
        a.initDataStorage(dataSource);

        //act
        OperationException exc =
            Assertions.assertThrows(OperationException.class,() -> client.logout(a));

        //assert
        assertNotNull(exc, "not logged logout is not resulted by non-empty exeption");
        assertNotNull(exc.response, "not logged logout causes null response");
        assertEquals(OperationResponse.NOT_LOGGED, exc.response.code, "not logged logout causes non NOT LOGGER return code");
    }
    @Test
    public void clientLogoutLoggedSuccess() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);

        //act
        boolean result = client.logout(a);

        //assert
        Assertions.assertTrue(result, "Logout not succeed but it tends to be so");
    }

    @ValueSource(ints = { OperationResponse.CONNECTION_ERROR, OperationResponse.UNDEFINED_ERROR })
    @ParameterizedTest
    public void clientLogoutExceptions(int exceptionCode) throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(new OperationResponse(exceptionCode, null));

        //arrange
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> client.logout(a),
                        "Exception not thrown for logout after some server code("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        //assert
        assertNotNull(exc.response, "Exception responce object is null after incorrect login");
        assertEquals(exceptionCode, exc.response.code, "Exception code is not relevant to server answer");
    }
    @Test
    public void clientDoubleLogoutLoggedSuccess() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE)
                .thenReturn(OperationResponse.NOT_LOGGED_RESPONSE);

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        client.logout(a);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class,() -> client.logout(a));

        //assert
        assertNotNull(exc, "second attempt logout is not resulted by non-empty exeption");
        assertNotNull(exc.response, "second attempt logout causes null response");
        assertEquals(OperationResponse.NOT_LOGGED, exc.response.code, "second attempt logout causes non NOT LOGGER return code");
    }
}

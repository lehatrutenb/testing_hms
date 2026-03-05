package ru.hse.client;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hse.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ServerlessAccountManagerAuthTests {
    @Mock
    IAccountDataSource dataSource;
    @Mock
    IAuthorizationSource authSource;

    AccountManager accountManager;
    @BeforeEach
    public void beforeTest(){
        // ... ?
    }
    @Test
    public void testLoginSuccess() throws OperationException {
        //arrange
        String correctLogin = "user";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        Long correctSession = 1L;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, correctSession));

        //arrange_2
        accountManager = new AccountManager(authSource, dataSource);

        //act
        Account account = accountManager.login(correctLogin, correctPassword);

        //assert
        assertNotNull(account, "Account is null after succeed login");
        assertEquals(correctSession, account.activeSession, "Account session is not as it expected to be after succeed login");
        assertEquals(0, accountManager.getExceptions().size(), "Account manager contains exceptions after succeed login");

    }

    @Test
    public void testCallLoginInvalidCredentials() throws OperationException {
        //arrange
        String correctLogin = "user";
        String incorrectPassword = "somePassword";
        String encodedIncorrect = AccountManager.getEncodedPassword(incorrectPassword);
        Long correctSession = 1L;

        //record
        // ...
        when(authSource.login(correctLogin, encodedIncorrect))
                .thenReturn(OperationResponse.NO_USER_INCORRECT_PASSWORD_RESPONSE);

        //arrange_2
        accountManager = new AccountManager(authSource, dataSource);

        //act
        Account account = accountManager.login(correctLogin, incorrectPassword);
        OperationException exc = accountManager.getExceptions().iterator().next();

        //assert
        assertNull(account, "Account is not null after login with invalid credentials");
        assertEquals(1, accountManager.getExceptions().size(), "AccountManager contains 0 or >1 exceptions after incorrect credentials login");
        assertNotNull(exc.response, "Response is null after incorrect credentials call of login");
        assertNull(exc.response.body, "Response body is not null after incorrect credentials call of login");
        assertEquals(OperationResponse.NO_USER_INCORRECT_PASSWORD, exc.response.code, "Response code is not INCORRECT CREDENTIALS after incorrect credentials call for login");
    }
    @Test
    public void testCallLoginAlreadyLoggedRemote() throws OperationException {
        //arrange
        String correctLogin = "user";
        String incorrectPassword = "somePassword";
        String encodedIncorrect = AccountManager.getEncodedPassword(incorrectPassword);
        Long correctSession = 1L;

        //record
        // ...
        when(authSource.login(correctLogin, encodedIncorrect))
                .thenReturn(new OperationResponse(OperationResponse.ALREADY_LOGGED, correctSession));

        //arrange_2
        accountManager = new AccountManager(authSource, dataSource);

        //act
        Account account = accountManager.login(correctLogin, incorrectPassword);
        OperationException exc = accountManager.getExceptions().iterator().next();

        //assert
        assertNull(account, "Account is not null after already logged state from server for login");
        assertEquals(1, accountManager.getExceptions().size(), "AccountManager contains 0 or >1 errors after already logged state from server for login");
        assertNotNull(exc.response, "Response is null after already logged state from server for login");
        assertEquals(correctSession, exc.response.body, "Response body is an active session for already logged respond from server during login");
        assertEquals(OperationResponse.ALREADY_LOGGED, exc.response.code, "Response code is not ALREADY LOGGED after already logged state from server for login");
    }

    @Test
    public void testCallLoginAlreadyLoggedLocal() throws OperationException {
        //arrange
        String correctLogin = "user";
        String incorrectPassword = "somePassword";
        String encodedIncorrect = AccountManager.getEncodedPassword(incorrectPassword);
        Long correctSession = 1L;

        //record
        // ...
        when(authSource.login(correctLogin, encodedIncorrect))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, correctSession));

        //arrange_2
        accountManager = new AccountManager(authSource, dataSource);
        accountManager.login(correctLogin, incorrectPassword);

        //act
        Account account = accountManager.login(correctLogin, incorrectPassword);
        OperationException exc = accountManager.getExceptions().iterator().next();

        //assert
        assertNull(account, "Account is not null after already logged state from local cache for login");
        assertEquals(1, accountManager.getExceptions().size(), "AccountManager contains 0 or >1 errors after already logged state from local cache for login");
        assertNotNull(exc.response, "Response is null after already logged state from local cache for login");
        assertEquals(correctSession, exc.response.body, "Response body is equal to already logged session after already logged state from local cache for login");
        assertEquals(OperationResponse.ALREADY_LOGGED, exc.response.code, "Response code is not ALREADY LOGGED after already logged state from local cache for login");
    }

    @Test
    public void testLogoutSuccess() throws OperationException {
        //arrange
        String correctLogin = "user";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        Long correctSession = 1L;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, correctSession));

        when(authSource.logout(correctLogin, correctSession))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        //arrange_2
        accountManager = new AccountManager(authSource, dataSource);
        Account account = accountManager.login(correctLogin, correctPassword);

        //act
        boolean logoutResult = accountManager.logout(account);

        //assert
        assertTrue(logoutResult, "False returned after succeed call of logout on correct state and credentials");
        assertEquals(0, accountManager.getExceptions().size(), "Exceptions happens during succeed call of logout on correct state and credentials");
    }
    @Test
    public void testLogoutNotLoggedRemote() throws OperationException {
        //arrange
        String correctLogin = "user";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        Long correctSession = 1L;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, correctSession));

        when(authSource.logout(correctLogin, correctSession))
                .thenReturn(OperationResponse.NOT_LOGGED_RESPONSE);

        //arrange_2
        accountManager = new AccountManager(authSource, dataSource);
        Account account = accountManager.login(correctLogin, correctPassword);

        //act
        boolean logoutResult = accountManager.logout(account);
        OperationException exc = accountManager.getExceptions().iterator().next();

        //assert
        assertFalse(logoutResult, "Logout result is true for not_logged code from remote server during logout");
        assertEquals(1, accountManager.getExceptions().size(), "There are 0 or >1 exceptions for not_logged code from remote server during logout");
        assertNotNull(exc.response, "Response is null for not_logged code from remote server during logout");
        assertNull(exc.response.body, "Response body is null for NOT LOGGED not_logged code from remote server during logout");
        assertEquals(OperationResponse.NOT_LOGGED, exc.response.code, "Response code is not NOT LOGGED not_logged code from remote server during logout");
    }
    @Test
    public void testLogoutNotLoggedLocal() throws OperationException {
        //arrange
        String correctLogin = "user";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        Long correctSession = 1L;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, correctSession));
        when(authSource.logout(correctLogin, correctSession))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE)
                .thenReturn(OperationResponse.NOT_LOGGED_RESPONSE);

        //arrange_2
        accountManager = new AccountManager(authSource, dataSource);
        Account account = accountManager.login(correctLogin, correctPassword);
        accountManager.logout(account);

        //act
        boolean logoutResult = accountManager.logout(account);
        OperationException exc = accountManager.getExceptions().iterator().next();

        //assert
        assertFalse(logoutResult, "Logout result is true for logout call with no account in cache");
        assertEquals(1, accountManager.getExceptions().size(), "There are 0 or >1 exceptions for logout call with no account in cache");
        assertNotNull(exc.response, "Response is null for logout call with no account in cache");
        assertNull(exc.response.body, "Response body is not null for logout call with no account in cache");
        assertEquals(OperationResponse.NOT_LOGGED, exc.response.code, "Response code is not NOT LOGGED for logout call with no account in cache");
    }

    @Test
    public void accountManagerInitNullArgumentFirst() {
        //arrange
        AccountManager manager;

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> new AccountManager(null, dataSource),
                        "Exception not thrown for first null arg on manager init");

        //assert
        assertNotNull(exc, "Exception is null after account manager init with first null argument");
        assertNotNull(exc.response, "Exception response is null after account manager init with first null argument");
        assertEquals(OperationResponse.NULL_ARGUMENT, exc.response.code, "Exception response code is not NULL ARGUMENT after account manager init with first null argument");
        assertNull(exc.response.body, "Exception response body is not null after account manager init with first null argument");
    }

    @Test
    public void accountManagerInitNullArgumentSecond() {
        //arrange
        AccountManager manager;

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> new AccountManager(authSource, null),
                        "Exception not thrown for second null arg on manager init");

        //assert
        assertNotNull(exc, "Exception is null after account manager init with second null argument");
        assertNotNull(exc.response, "Exception response is null after account manager init with second null argument");
        assertEquals(OperationResponse.NULL_ARGUMENT, exc.response.code, "Exception response code is not NULL ARGUMENT after account manager init with second null argument");
        assertNull(exc.response.body, "Exception response body is not null after account manager init with second null argument");
    }
    @Test
    public void accountManagerInitNullArgumentBoth() {
        //arrange
        AccountManager manager;

        //art
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> new AccountManager(null, null),
                        "Exception not thrown for both null arg on manager init");

        //assert
        assertNotNull(exc, "Exception is null after account manager init with both null arguments");
        assertNotNull(exc.response, "Exception response is null after account manager init with both null arguments");
        assertEquals(OperationResponse.NULL_ARGUMENT, exc.response.code, "Exception response code is not NULL ARGUMENT after account manager init with both null arguments");
        assertNull(exc.response.body, "Exception response body is not null after account manager init with both null arguments");
    }

    @Test
    public void testLoginNullArgumentFirst() throws OperationException {
        //arrange
        accountManager = new AccountManager(authSource, dataSource);

        //act
        Account account = accountManager.login(null, "password");;
        OperationException exc = accountManager.getExceptions().iterator().next();

        //assert
        assertNull(account, "Account is not null after login call with first null argument");
        assertEquals(1, accountManager.getExceptions().size(), "There are 0 or >1 exceptions after login call with first null argument");
        assertNotNull(exc.response, "Exception response is null after login call with first null argument");
        assertEquals(OperationResponse.NULL_ARGUMENT, exc.response.code, "Exception response code is not NULL ARGUMENT after login call with first null argument");
        assertNull(exc.response.body, "Exception response body is not null after login call with first null argument");
    }

    @Test
    public void testLoginNullArgumentSecond() throws OperationException {
        //arrange
        accountManager = new AccountManager(authSource, dataSource);

        //act
        Account account = accountManager.login("user1", null);
        OperationException exc = accountManager.getExceptions().iterator().next();

        //assert
        assertNull(account, "Account is not null after login call with second null argument");
        assertEquals(1, accountManager.getExceptions().size(), "There are 0 or >1 exceptions after login call with second null argument");
        assertNotNull(exc.response, "Exception response is null after login call with second null argument");
        assertEquals(OperationResponse.NULL_ARGUMENT, exc.response.code, "Exception response code is not NULL ARGUMENT after login call with second null argument");
        assertNull(exc.response.body, "Exception response body is not null after login call with second null argument");
    }

    @Test
    public void testLogoutNullAccount() throws OperationException {
        //arrange
        accountManager = new AccountManager(authSource, dataSource);

        //act
        boolean logoutResult = accountManager.logout(null);
        OperationException exc = accountManager.getExceptions().iterator().next();

        //assert
        assertFalse(logoutResult, "Logout result is true after logout call with null argument");
        assertEquals(1, accountManager.getExceptions().size(), "There are 0 or >1 exceptions after logout call with null argument");
        assertNotNull(exc.response, "Exception response is null after logout call with null argument");
        assertEquals(OperationResponse.NULL_ARGUMENT, exc.response.code, "Exception response code is not NULL ARGUMENT after logout call with null argument");
        assertNull(exc.response.body, "Exception response body is not null after logout call with null argument");
    }


    @Test
    public void testLogoutIncorrectSession() throws OperationException {
        //arrange
        String correctLogin = "user";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        Long correctSession = 1L;
        Long incorrectSession = 9L;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, correctSession));

        when(authSource.logout(correctLogin, incorrectSession))
                .thenReturn(OperationResponse.INCORRECT_SESSION_RESPONSE);

        //arrange_2
        accountManager = new AccountManager(authSource, dataSource);
        Account account = accountManager.login(correctLogin, correctPassword);
        account.activeSession = incorrectSession;

        //act
        boolean logoutResult = accountManager.logout(account);
        OperationException exc = accountManager.getExceptions().iterator().next();

        //assert
        assertFalse(logoutResult, "logout result is true for logout call with server answer INCORRECT SESSION");
        assertEquals(1, accountManager.getExceptions().size(), "There are 0 or >1 exceptions for logout call with server answer INCORRECT SESSION");
        assertNotNull(exc.response, "Exception response is null for logout call with server answer INCORRECT SESSION");
        assertEquals(OperationResponse.INCORRECT_SESSION, exc.response.code, "Exception response code is not INCORRECT SESSION for logout call with server answer INCORRECT SESSION");
        assertNull(exc.response.body, "Exception response body is not null for logout call with server answer INCORRECT SESSION");
    }
}

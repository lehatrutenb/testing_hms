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

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ServerlessClientIntegrationDataTests {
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
    public void clientGetBalanceCorrectSuccess() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(dataSource.getBalance(correctLogin, sessionId))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, startBalance));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);

        //act
        double retBalance = Client.getBalance(a);

        //assert
        Assertions.assertEquals(startBalance, retBalance, "Start balance not equal to expected one");
    }

    @Test
    public void clientGetBalanceLocalNotLoggedExceptions() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        when(dataSource.getBalance(correctLogin, sessionId))
                .thenReturn(new OperationResponse(OperationResponse.NOT_LOGGED, null));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        client.logout(a);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> Client.getBalance(a),
                        "Exception not thrown for getBalance after some server code("+OperationResponse.codeToErrorMessage(OperationResponse.NOT_LOGGED)+")");
        //assert
        Assertions.assertNotNull(exc.response, "Exception responce is null during incorrect getBalance");
        Assertions.assertEquals(OperationResponse.NOT_LOGGED, exc.response.code, "Exception code is not relevant to server answer during incorrect getBalance");
    }
    @ValueSource(ints = {OperationResponse.NOT_LOGGED,  OperationResponse.CONNECTION_ERROR, OperationResponse.UNDEFINED_ERROR })
    @ParameterizedTest
    public void clientGetBalanceExceptions(int exceptionCode) throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(dataSource.getBalance(correctLogin, sessionId))
                .thenReturn(new OperationResponse(exceptionCode, null));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> Client.getBalance(a),
                        "Exception not thrown for getBalance after some server code("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        //assert
        Assertions.assertNotNull(exc.response, "Exception responce is null during exceptio("+OperationResponse.codeToErrorMessage(exceptionCode)+") on getBalance");
        Assertions.assertEquals(exceptionCode, exc.response.code, "Exception code is not relevant to server answer during exceptio("+OperationResponse.codeToErrorMessage(exceptionCode)+") on getBalance");
    }
    @Test
    public void clientDepositCorrectSuccess() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(dataSource.deposit(correctLogin, sessionId, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, deltaCorrectDeposit));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);

        //act
        double retBalance = Client.deposit(a, deltaCorrectDeposit);

        //assert
        Assertions.assertEquals(deltaCorrectDeposit, retBalance, "returned balance after correct deposit not equal to expected one");
    }

    @Test
    public void clientDepositCorrectGetBalanceTestSuccess() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(dataSource.deposit(correctLogin, sessionId, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, deltaCorrectDeposit));

        when(dataSource.getBalance(correctLogin, sessionId))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, deltaCorrectDeposit));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        Client.deposit(a, deltaCorrectDeposit);

        //act
        double retBalance = Client.getBalance(a);

        //assert
        Assertions.assertEquals(deltaCorrectDeposit, retBalance, "getBalance after correct deposit not equal to expected one");
    }
    @Test
    public void clientDepositLocalNotLoggedException() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        when(dataSource.deposit(correctLogin, sessionId, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(OperationResponse.NOT_LOGGED, null));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        client.logout(a);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> Client.deposit(a, deltaCorrectDeposit),
                        "Exception not thrown for deposit after some server code("+OperationResponse.codeToErrorMessage(OperationResponse.NOT_LOGGED)+")");

        //assert
        Assertions.assertNotNull(exc.response, "Exception responce is null for exception on incorrect deposit");
        Assertions.assertEquals(OperationResponse.NOT_LOGGED, exc.response.code, "Exception code is not relevant to server answer for exception on incorrect deposit");
    }
    @Test
    public void clientDepositNotLoggedExceptionGetBalance() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        when(dataSource.deposit(correctLogin, sessionId, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(OperationResponse.NOT_LOGGED, null));

        when(dataSource.getBalance(correctLogin, sessionId))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED,startBalance));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        client.logout(a);
        try{
            Client.deposit(a, deltaCorrectDeposit);
        }catch(OperationException _){}
        a = client.login(correctLogin, correctPassword);

        //act
        double balanceAfter = Client.getBalance(a);

        //assert
        Assertions.assertEquals(startBalance, balanceAfter, "After not logged deposit balance was changed");
    }
    @ValueSource(ints = { OperationResponse.NOT_LOGGED, OperationResponse.CONNECTION_ERROR, OperationResponse.UNDEFINED_ERROR })
    @ParameterizedTest
    public void clientDepositExceptions(int exceptionCode) throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(dataSource.deposit(correctLogin, sessionId, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(exceptionCode, null));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> Client.deposit(a, deltaCorrectDeposit),
                        "Exception not thrown for deposit after some server code("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        //assert
        Assertions.assertEquals(exceptionCode, exc.response.code, "Exception code is not relevant to server answer");
    }
    @ValueSource(ints = { OperationResponse.NOT_LOGGED, OperationResponse.CONNECTION_ERROR, OperationResponse.UNDEFINED_ERROR })
    @ParameterizedTest
    public void clientDepositExceptionsGetBalance(int exceptionCode) throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        when(dataSource.deposit(correctLogin, sessionId, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(exceptionCode, null));

        when(dataSource.getBalance(correctLogin, sessionId))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, startBalance));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        client.logout(a);
        try{
            Client.deposit(a, deltaCorrectDeposit);
        }catch (OperationException _){}
        a = client.login(correctLogin, correctPassword);

        //act
        double balanceAfterDeposit = Client.getBalance(a);

        //assert
        Assertions.assertEquals(startBalance, balanceAfterDeposit, "After unsucceed not logged deposit balance was changed");
    }

    @Test
    public void clientWithdrawNoMoney() throws OperationException {
        //assert
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double moreBalanceWithdraw = 100d;
        double initBalance = 50d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(dataSource.withdraw(correctLogin, sessionId, moreBalanceWithdraw))
                .thenReturn(new OperationResponse(OperationResponse.NO_MONEY, initBalance));


        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> Client.withdraw(a, moreBalanceWithdraw));

        //assert
        Assertions.assertNotNull(exc.response, "Response is null for no-money call of withdraw");
        Assertions.assertEquals(OperationResponse.NO_MONEY, exc.response.code, "Return code is not NO MONEY for no-money call of withdraw");
        Assertions.assertEquals(initBalance, exc.response.body, "Response body does not contain initial balance for no-money call of withdraw");
    }
    @Test
    public void clientWithdrawCorrectSuccess() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double deltaCorrectWithdraw = 100d;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(dataSource.deposit(correctLogin, sessionId, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, deltaCorrectDeposit));

        when(dataSource.withdraw(correctLogin, sessionId, deltaCorrectWithdraw))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, deltaCorrectDeposit - deltaCorrectWithdraw));


        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        Client.deposit(a, deltaCorrectDeposit);

        //act
        double retBalance = Client.withdraw(a, deltaCorrectWithdraw);

        //assert
        Assertions.assertEquals(deltaCorrectDeposit-deltaCorrectWithdraw, retBalance, "returned balance after correct withdraw not equal to expected one");
    }

    @Test
    public void clientWithdrawCorrectGetBalanceTestSuccess() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;
        double deltaCorrectWithdraw = 100d;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(dataSource.deposit(correctLogin, sessionId, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, deltaCorrectDeposit));

        when(dataSource.withdraw(correctLogin, sessionId, deltaCorrectWithdraw))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, deltaCorrectDeposit - deltaCorrectWithdraw));

        when(dataSource.getBalance(correctLogin, sessionId))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, deltaCorrectDeposit - deltaCorrectWithdraw));


        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        Client.deposit(a, deltaCorrectDeposit);
        Client.withdraw(a, deltaCorrectWithdraw);

        //act
        double retBalance = Client.getBalance(a);

        //assert
        Assertions.assertEquals(deltaCorrectDeposit-deltaCorrectWithdraw, retBalance, "getBalance after correct withdraw not equal to expected one");
    }
    @Test
    public void clientWithdrawLocalNotLoggedException() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double deltaCorrectWithdraw = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        when(dataSource.withdraw(correctLogin, sessionId, deltaCorrectWithdraw))
                .thenReturn(new OperationResponse(OperationResponse.NOT_LOGGED, null));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        client.logout(a);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> Client.withdraw(a, deltaCorrectWithdraw),
                        "Exception not thrown for withdraw after some server code("+OperationResponse.codeToErrorMessage(OperationResponse.NOT_LOGGED)+")");

        //assert
        Assertions.assertNotNull(exc.response, "Exception responce is null after exception(\"+OperationResponse.codeToErrorMessage(OperationResponse.NOT_LOGGED)+\") for withdraw");
        Assertions.assertEquals(OperationResponse.NOT_LOGGED, exc.response.code, "Exception code is not relevant to server answer after exception(\"+OperationResponse.codeToErrorMessage(OperationResponse.NOT_LOGGED)+\") for withdraw");
    }
    @Test
    public void clientWithdrawNotLoggedExceptionGetBalance() throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;
        double deltaCorrectWithdraw = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        when(dataSource.withdraw(correctLogin, sessionId, deltaCorrectWithdraw))
                .thenReturn(new OperationResponse(OperationResponse.NOT_LOGGED, null));

        when(dataSource.getBalance(correctLogin, sessionId))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, startBalance));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        client.logout(a);
        try{
            Client.withdraw(a, deltaCorrectWithdraw);
        }catch(OperationException _){}
        a = client.login(correctLogin, correctPassword);

        //act
        double balanceAfter = Client.getBalance(a);

        //assert
        Assertions.assertEquals(startBalance, balanceAfter, "After not logged withdraw balance was changed");
    }
    @ValueSource(ints = { OperationResponse.NOT_LOGGED, OperationResponse.CONNECTION_ERROR, OperationResponse.UNDEFINED_ERROR })
    @ParameterizedTest
    public void clientWithdrawExceptions(int exceptionCode) throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;
        double deltaCorrectWithdraw = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(dataSource.withdraw(correctLogin, sessionId, deltaCorrectWithdraw))
                .thenReturn(new OperationResponse(exceptionCode, exceptionCode == OperationResponse.NO_MONEY ? startBalance : null));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);

        //act
        OperationException exc =
                Assertions.assertThrows(OperationException.class, () -> Client.withdraw(a, deltaCorrectWithdraw),
                        "Exception not thrown for deposit after some server code("+OperationResponse.codeToErrorMessage(exceptionCode)+")");

        //assert
        Assertions.assertNotNull(exc.response, "Exception responce is null for withdraw after server code(\"+OperationResponse.codeToErrorMessage(exceptionCode)+\")");
        Assertions.assertEquals(exceptionCode, exc.response.code, "Exception code is not relevant to server answer for withdraw after server code(\"+OperationResponse.codeToErrorMessage(exceptionCode)+\")");
    }
    @ValueSource(ints = { OperationResponse.NOT_LOGGED, OperationResponse.CONNECTION_ERROR, OperationResponse.UNDEFINED_ERROR })
    @ParameterizedTest
    public void clientWithdrawExceptionsGetBalance(int exceptionCode) throws OperationException {
        //arrange
        String correctLogin = "someLogin";
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        long sessionId = 1;
        double startBalance = 0d;
        double deltaCorrectWithdraw = 100d;

        //record
        // ...
        when(authSource.login(correctLogin, encodedPassword))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, sessionId));

        when(authSource.logout(correctLogin, sessionId))
                .thenReturn(OperationResponse.SUCCEED_RESPONSE);

        when(dataSource.withdraw(correctLogin, sessionId, deltaCorrectWithdraw))
                .thenReturn(new OperationResponse(exceptionCode, exceptionCode == OperationResponse.NO_MONEY ? startBalance : null));

        when(dataSource.getBalance(correctLogin, sessionId))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, startBalance));

        //arrange_2
        client = new Client(authSource, dataSource);
        Account a = client.login(correctLogin, correctPassword);
        client.logout(a);
        try{
            Client.withdraw(a, deltaCorrectWithdraw);
        }catch (OperationException _){}
        a = client.login(correctLogin, correctPassword);

        //act
        double balanceAfterWithdraw = Client.getBalance(a);

        //assert
        Assertions.assertEquals(startBalance, balanceAfterWithdraw, "After not logged withdraw the balance was changed");
    }
}

package ru.hse.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hse.Account;
import ru.hse.IAccountDataSource;
import ru.hse.OperationResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ServerlessAccountModuleDataTests {
    @Mock
    IAccountDataSource dataSource;
    Account account;

    @BeforeEach
    public void beforeTest(){
        // ...
    }

    @Test
    public void testDepositNoSource() {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        double deltaCorrectDeposit = 100d;
        account = new Account(correctLogin);
        account.activeSession = correctSession;

        //act
        // ...
        OperationResponse response = account.deposit(deltaCorrectDeposit);

        //assert
        assertNotNull(response, "Deposit function return is null for connection error deposit");
        assertEquals(OperationResponse.CONNECTION_ERROR, response.code, "Error code is incorrect for connection error during deposit");
        assertNull(response.body, "Response is not null for connection error during deposit");
    }
    @Test
    public void testDepositSuccess() {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(dataSource.deposit(correctLogin, correctSession, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, deltaCorrectDeposit));

        //arrange_2
        account = new Account(correctLogin);
        account.initDataStorage(dataSource);
        account.activeSession = correctSession;

        //act
        OperationResponse response = account.deposit(deltaCorrectDeposit);

        //assert
        assertNotNull(response, "Response is null for correct deposit");
        assertEquals(OperationResponse.SUCCEED, response.code, "Response code is not succeed for correct deposit");
        assertNotNull(response.body, "Response data field is null for correct deposit");
        assertInstanceOf(Double.class, response.body, "Response data field value has incorrect type for correct deposit");
        assertEquals(deltaCorrectDeposit, (Double) response.body, 0.001, "Returned balance after correct deposit is not equal to value added by deposit");
    }

    @ValueSource(ints = { OperationResponse.NOT_LOGGED, OperationResponse.CONNECTION_ERROR, OperationResponse.UNDEFINED_ERROR })
    @ParameterizedTest
    public void testDepositExceptions(int exceptionCode) {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        double initBalance = 50d;
        double deltaCorrectDeposit = 100d;

        //record
        // ...
        when(dataSource.deposit(correctLogin, correctSession, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(exceptionCode, null));

        //arrange_2
        account = new Account(correctLogin);
        account.initDataStorage(dataSource);
        account.activeSession = correctSession;

        //act
        OperationResponse response = account.deposit(deltaCorrectDeposit);

        //assert
        assertNotNull(response, "Response is null on deposit with system code("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        assertEquals(exceptionCode, response.code, "Response return value is not expected system code for incorrect deposit("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        assertNull(response.body, "Reponse data field is not null for server code where it needs to be so("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
    }
    @Test
    public void testWithdrawNoSource() {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        double deltaCorrectWithdraw = 100d;
        account = new Account(correctLogin);
        account.activeSession = correctSession;

        //act
        OperationResponse response = account.withdraw(deltaCorrectWithdraw);

        //assert
        assertNotNull(response, "Response is not null for withdraw on not connected account");
        assertEquals(OperationResponse.CONNECTION_ERROR, response.code, "Response code is not connection error for not connected account and withdraw call");
        assertNull(response.body, "Response code is not null for withdraw on not connected account");
    }
    @Test
    public void testWithdrawNoMoney() {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        double initBalance = 50d;
        double deltaTooMuchWithdraw = 100d;

        //record
        // ...
        when(dataSource.withdraw(correctLogin, correctSession, deltaTooMuchWithdraw))
                .thenReturn(new OperationResponse(OperationResponse.NO_MONEY, initBalance));

        //arrange_2
        account = new Account(correctLogin);
        account.initDataStorage(dataSource);
        account.activeSession = correctSession;

        //act
        OperationResponse response = account.withdraw(deltaTooMuchWithdraw);

        //assert
        assertNotNull (response, "Response is null for too-much call on withdraw");
        assertEquals(OperationResponse.NO_MONEY, response.code, "Response code is not NO_MONEY for too-much withdraw call");
        assertEquals(initBalance, response.body, "Response data is not a start balance for NO_MONEY  on too-much withdraw");
    }

    @Test
    public void testWithdrawSuccess() {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        double initBalance = 100d; // Just ignore ? as i undertand not to change code not in ... - yes
        double deltaCorrectDeposit = 100d;
        double deltaCorrectWithdraw = 100d;

        //record
        // ...
        when(dataSource.deposit(correctLogin, correctSession, deltaCorrectDeposit))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED,  deltaCorrectDeposit));

        when(dataSource.withdraw(correctLogin, correctSession, deltaCorrectWithdraw))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED,    deltaCorrectDeposit - deltaCorrectWithdraw));

        //arrange_2
        account = new Account(correctLogin);
        account.initDataStorage(dataSource);
        account.activeSession = correctSession;
        account.deposit(deltaCorrectDeposit);

        //act
        OperationResponse response = account.withdraw(deltaCorrectWithdraw);

        //assert
        assertNotNull(response, "Response is null for correct withdraw");
        assertEquals(OperationResponse.SUCCEED, response.code, "Response code is not Succeed for correct withdraw");
        assertNotNull(response.body, "Response data is null when it is needs to be not-null for correct withdraw");
        assertInstanceOf(Double.class, response.body, "Response data type is not Double as it expected to be for correct withdraw");
        assertEquals(deltaCorrectDeposit-deltaCorrectWithdraw, (Double) response.body, 0.001, "Withdraw result is not equal to deposit-withdraw for correct withdraw");
    }


    @ValueSource(ints = { OperationResponse.NOT_LOGGED, OperationResponse.CONNECTION_ERROR, OperationResponse.UNDEFINED_ERROR })
    @ParameterizedTest
    public void testWithdrawExceptions(int exceptionCode) {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        double initBalance = 50d;
        double deltaCorrectWithdraw = 100d;

        //record
        // ...
        when(dataSource.withdraw(correctLogin, correctSession, deltaCorrectWithdraw))
                .thenReturn(new OperationResponse(exceptionCode, null));

        //arrange_2
        account = new Account(correctLogin);
        account.initDataStorage(dataSource);
        account.activeSession = correctSession;

        //act
        OperationResponse response = account.withdraw(deltaCorrectWithdraw);

        //assert
        assertNotNull(response, "Response is null for withdraw with server code ("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        assertEquals(exceptionCode, response.code, "Response code is not equal to server code for withdraw with server code("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        assertNull(response.body, "Withdraw result is not null for server code ("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
    }


    @Test
    public void testGetBalanceNoSource() {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        account = new Account(correctLogin);
        account.activeSession = correctSession;

        //act
        OperationResponse response = account.getBalance();

        //assert
        assertNotNull(response, "Response is null for getBalance on not connected account");
        assertEquals(OperationResponse.CONNECTION_ERROR, response.code, "Response code is not Connection error for getBalance on not connected account");
        assertNull(response.body, "Response data is not null for getBalance on not connected account");
    }
    @Test
    public void testGetBalanceSuccess() {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        double initBalance = 50d;

        //record
        // ...
        when(dataSource.getBalance(correctLogin, correctSession))
                .thenReturn(new OperationResponse(OperationResponse.SUCCEED, initBalance));

        //arrange_2
        account = new Account(correctLogin);
        account.initDataStorage(dataSource);
        account.activeSession = correctSession;

        //act
        OperationResponse response = account.getBalance();

        //assert
        assertNotNull(response, "Response is null for correct getBalance");
        assertEquals(OperationResponse.SUCCEED, response.code, "Response code is not succeed for correct getBalance");
        assertNotNull(response.body, "Response data is null where it needs to be not null for correct getBalance");
        assertInstanceOf(Double.class, response.body, "Response data have incorrect type for correct getBalance");
        assertEquals(initBalance, (Double) response.body, 0.001, "Response data is not equal to balance according to correct getBalance");
    }

    @ValueSource(ints = { OperationResponse.NOT_LOGGED, OperationResponse.CONNECTION_ERROR, OperationResponse.UNDEFINED_ERROR })
    @ParameterizedTest
    public void testGetBalanceExceptions(int exceptionCode) {
        //arrange
        String correctLogin = "user";
        Long correctSession = 1L;
        double initBalance = 50d;

        //record
        // ...
        when(dataSource.getBalance(correctLogin, correctSession))
                .thenReturn(new OperationResponse(exceptionCode, null));

        //arrange_2
        account = new Account(correctLogin);
        account.initDataStorage(dataSource);
        account.activeSession = correctSession;

        //act
        OperationResponse response = account.getBalance();

        assertNotNull(response, "Response is null for getBalance with server code ("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        assertEquals(exceptionCode, response.code, "Response code is not equal to server code for getBalance with server code ("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
        assertNull(response.body, "Response data is not null for getBalance with server code ("+OperationResponse.codeToErrorMessage(exceptionCode)+")");
    }

    @Test
    public void testGetLogin() {
        //arrange
        String correctLogin = "user";

        //act
        account = new Account(correctLogin);

        //assert
        assertEquals(correctLogin, account.getLogin(), "account login is not equal to passed throw constructor");
    }
}

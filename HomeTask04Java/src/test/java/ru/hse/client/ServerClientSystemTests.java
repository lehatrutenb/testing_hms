package ru.hse.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hse.*;
//import ru.hse.server.Server;

import java.util.Random;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
// @WireMockTest(httpPort = 7002) no idea why that not works
public class ServerClientSystemTests {
    Client client;
    static Thread serverThread = null;
    private static WireMockServer wireMockServer;

    @BeforeAll
    public static void initServer() throws InterruptedException {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().port(7002));
        wireMockServer.start();

        // Конечно лучше бы адекватно эти строки писать - но там внутри какая-то работа с raw представлением - пока пусть так
        wireMockServer.stubFor(post(urlPathMatching("/register")).willReturn(ok().withBody("0|2|rO0ABXNyAA5qYXZhLmxhbmcuTG9uZzuL5JDMjyPfAgABSgAFdmFsdWV4cgAQamF2YS5sYW5nLk51bWJlcoaslR0LlOCLAgAAeHAAAAAAAAAAAA==")));
        wireMockServer.stubFor(post(urlPathMatching("/login")).willReturn(ok().withBody("0|2|rO0ABXNyAA5qYXZhLmxhbmcuTG9uZzuL5JDMjyPfAgABSgAFdmFsdWV4cgAQamF2YS5sYW5nLk51bWJlcoaslR0LlOCLAgAAeHAAAAAAAAAAAw==")));
        wireMockServer.stubFor(post("/account/logout").willReturn(ok().withBody("0")));
        // serverThread ну совсем лажа - а зачем просто?
    }
    @AfterAll
    public static void stopServer() {
        //...
    }
    @BeforeEach
    public void init() throws OperationException {
        client = new Client("http://localhost:7002"); // Just let it be 7002, i cant stop my tool on 7000 and 7001
    }
    private Random rand = new Random();
    @Test
    public void clientRegisterSuccess() throws OperationException {
        //arrange
        String correctLogin = "loginRegisterCorrect_"+rand.nextInt(2000);
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);

        //act
        Account a = client.register(correctLogin, correctPassword);

        //assert
        assertNotNull(a);
        assertNotNull(a.activeSession);
        client.logout(a);
    }
    @Test
    public void clientLoginSuccess() throws OperationException {
        //arrange
        String correctLogin = "loginCorrectForRelogin_"+rand.nextInt(2000);
        String correctPassword = "somePassword";
        String encodedPassword = AccountManager.getEncodedPassword(correctPassword);
        Account a = client.register(correctLogin, correctPassword);
        client.logout(a);

        //act
        a = client.login(correctLogin, correctPassword);

        //assert
        assertNotNull(a);
        assertNotNull(a.activeSession);
        client.logout(a);
    }
}

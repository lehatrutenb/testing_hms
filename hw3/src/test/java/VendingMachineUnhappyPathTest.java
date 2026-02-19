import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import root.vending.VendingMachine;

import static org.assertj.core.api.Assertions.assertThat;

public class VendingMachineUnhappyPathTest {

    @Test
    @DisplayName("Вход в режим админа при внесённых средствах")
    void enterAdminModeHasClientCoins1() {
        var machine = new VendingMachine();

        machine.putCoin1();

        assertThat(machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID))
                .isEqualTo(VendingMachine.Response.CANNOT_PERFORM);
    }

    @Test
    @DisplayName("Вход в режим админа при внесённых средствах")
    void enterAdminModeHasClientCoins2() {
        var machine = new VendingMachine();

        machine.putCoin2();

        assertThat(machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID))
                .isEqualTo(VendingMachine.Response.CANNOT_PERFORM);
    }

    @Test
    @DisplayName("Вход в режим админа с некорректным кодом")
    void enterAdminModeInvalidCode() {
        var machine = new VendingMachine();

        assertThat(machine.enterAdminMode(Long.MAX_VALUE - VendingMachineHappyPathTest.ADMIN_ID))
                .isEqualTo(VendingMachine.Response.INVALID_PARAM);
    }

    @Test
    @DisplayName("Cтоимость продукта меняется не в админ режиме")
    void manageProductsCostInvalidMode() {
        var machine = new VendingMachine();

        assertThat(machine.setPrices(10)).isEqualTo(VendingMachine.Response.ILLEGAL_OPERATION);
    }

    @ParameterizedTest
    @DisplayName("Cтоимость продукта меняется на некорректную")
    @ValueSource(ints={0, -1})
    void manageProductsNegativeCost(int newPrice) {
        var machine = new VendingMachine();
        machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID);

        assertThat(machine.setPrices(newPrice)).isEqualTo(VendingMachine.Response.INVALID_PARAM);
    }

    @Test
    @DisplayName("Пополнение монет в режиме отладки")
    void fillCoinsAdminMode() {
        var machine = new VendingMachine();
        machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID);

        assertThat(machine.putCoin1()).isEqualTo(VendingMachine.Response.ILLEGAL_OPERATION);
        assertThat(machine.putCoin2()).isEqualTo(VendingMachine.Response.ILLEGAL_OPERATION);
    }

    @Test
    @DisplayName("Пополнение монет в заполненный автомат")
    void fillCoinsFullMachine() {
        var machine = new VendingMachine();
        machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID);
        machine.fillCoins(VendingMachineHappyPathTest.MAX_COINS_AMT, VendingMachineHappyPathTest.MAX_COINS_AMT);
        machine.exitAdminMode();

        assertThat(machine.putCoin1()).isEqualTo(VendingMachine.Response.CANNOT_PERFORM);
        assertThat(machine.putCoin2()).isEqualTo(VendingMachine.Response.CANNOT_PERFORM);
    }

    @Test
    @DisplayName("Установка монет в операционном режиме")
    void setCoinsOperationalMode() {
        var machine = new VendingMachine();

        assertThat(machine.fillCoins(1, 1)).isEqualTo(VendingMachine.Response.ILLEGAL_OPERATION);
    }

    @ParameterizedTest
    @DisplayName("Установка некорректного количества монет")
    @ValueSource(ints = {-1, 0, VendingMachineHappyPathTest.MAX_COINS_AMT + 1})
    void setCoinsInvalidAmount(int setAmt) {
        var machine = new VendingMachine();
        machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID);

        assertThat(machine.fillCoins(setAmt, setAmt)).isEqualTo(VendingMachine.Response.INVALID_PARAM);
        assertThat(machine.fillCoins(1, setAmt)).isEqualTo(VendingMachine.Response.INVALID_PARAM);
        assertThat(machine.fillCoins(setAmt, 1)).isEqualTo(VendingMachine.Response.INVALID_PARAM);
    }

    @ParameterizedTest
    @DisplayName("Попытка купить некорректное число продукта")
    @ValueSource(ints = {-1, 0})
    void getProductsInvalidAmount(int getProductAmt) {
        var machine = new VendingMachine();
        machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID);
        machine.fillProducts();
        machine.exitAdminMode();

        assertThat(machine.giveProduct(getProductAmt)).isEqualTo(VendingMachine.Response.INVALID_PARAM);
    }

    @Test
    @DisplayName("Попытка купить больше товаров, чем доступно")
    void getProductsMoreThanMachineHas() {
        var machine = new VendingMachine();

        assertThat(machine.giveProduct(1)).isEqualTo(VendingMachine.Response.INSUFFICIENT_PRODUCT);
    }

    @Test
    @DisplayName("Попытка купить товар, при недостаточном балансе")
    void getProductsWithNotEnoughBalance() {
        var machine = new VendingMachine();
        machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID);
        machine.fillProducts();
        machine.exitAdminMode();

        assertThat(machine.giveProduct(1)).isEqualTo(VendingMachine.Response.INSUFFICIENT_MONEY);
    }

    @Test
    @DisplayName("Покупка купить товар, когда в автомате достаточный баланс, но сдачу выдать невозможно")
    void buyProductWithUnableToReturnChange() {
        var machine = new VendingMachine();

        machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID);
        machine.fillProducts();
        machine.setPrices(VendingMachine.coinval1);
        machine.exitAdminMode();
        var response1 = machine.putCoin2();

        assertThat(machine.giveProduct(1)).isEqualTo(VendingMachine.Response.UNSUITABLE_CHANGE);
        assertThat(response1).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Покупка слишком большого числа товара")
    void giveTooMuchProducts() {
        var machine = new VendingMachine();

        assertThat(machine.giveProduct(Integer.MAX_VALUE)).isEqualTo(VendingMachine.Response.INVALID_PARAM);
    }

    @Test
    @DisplayName("Покупка товара в режиме администрирования")
    void giveProductInAdminMode() {
        var machine = new VendingMachine();

        machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID);

        assertThat(machine.giveProduct(1)).isEqualTo(VendingMachine.Response.ILLEGAL_OPERATION);
    }

    @Test
    @DisplayName("Заполнение товара вне режима администрирования")
    void fillProductInOperationMode() {
        var machine = new VendingMachine();

        assertThat(machine.fillProducts()).isEqualTo(VendingMachine.Response.ILLEGAL_OPERATION);
    }

    @Test
    @DisplayName("Попытка вернуть деньги из машины в режиме администрирования")
    void returnMoneyInAdminMode() {
        var machine = new VendingMachine();

        machine.enterAdminMode(VendingMachineHappyPathTest.ADMIN_ID);

        assertThat(machine.returnMoney()).isEqualTo(VendingMachine.Response.ILLEGAL_OPERATION);
    }

    @Test
    @DisplayName("Покупка вернуть больше денег, чем есть в машине")
    void returnMoreMoneyThanMachineOwns() {
        var machine = new VendingMachine();

        VendingMachine.coinval2 = 4;
        machine.putCoin2();
        VendingMachine.coinval2 = 2;

        assertThat(machine.returnMoney()).isEqualTo(VendingMachine.Response.TOO_BIG_CHANGE);
    }

    @Test
    @DisplayName("Попытка вернуть деньги при невозможности собрать такую сдачу")
    void returnUnsutableChangeWithBasicallyEnoughMoney() {
        var machine = new VendingMachine();

        machine.putCoin2();
        VendingMachine.coinval2 = 3;

        assertThat(machine.returnMoney()).isEqualTo(VendingMachine.Response.UNSUITABLE_CHANGE);
    }
}

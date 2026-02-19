import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import root.vending.VendingMachine;

import static org.assertj.core.api.Assertions.assertThat;

public class VendingMachineHappyPathTest {
    public static final long ADMIN_ID = 117345294655382L;
    public static final int DEFAULT_PRODUCT_COST = 5;
    public static final int MAX_PRODUCT_AMT = 40;
    public static final int MAX_COINS_AMT = 50;

    @Test
    @DisplayName("Вход в админ режим")
    void enterAdminModeOk() {
        var machine = new VendingMachine();

        var response = machine.enterAdminMode(ADMIN_ID);

        assertThat(machine.getCurrentMode()).isEqualTo(VendingMachine.Mode.ADMINISTERING);
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Корректный переход между режимами")
    void enterExitAdminModeOk() {
        var machine = new VendingMachine();

        var response = machine.enterAdminMode(ADMIN_ID);
        machine.exitAdminMode();

        assertThat(machine.getCurrentMode()).isEqualTo(VendingMachine.Mode.OPERATION);
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Стандартный режим работы")
    void standardModeOperation() {
        var machine = new VendingMachine();

        assertThat(machine.getCurrentMode()).isEqualTo(VendingMachine.Mode.OPERATION);
    }

    @Test
    @DisplayName("Начальное количество продукта = 0")
    void initialProductCountZero() {
        var machine = new VendingMachine();

        assertThat(machine.getNumberOfProduct()).isZero();
    }

    @Test
    @DisplayName("Заполнение продуктов")
    void fillProductsOk() {
        var machine = new VendingMachine();
        machine.enterAdminMode(ADMIN_ID);

        var response = machine.fillProducts();

        assertThat(machine.getNumberOfProduct()).isEqualTo(MAX_PRODUCT_AMT);
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Начальная стоимость продукта из тз")
    void initialProductsCost() {
        var machine = new VendingMachine();

        assertThat(machine.getPrice()).isEqualTo(DEFAULT_PRODUCT_COST);
    }

    @Test
    @DisplayName("Cтоимость продукта корректно меняется")
    void manageProductsCostOk() {
        var machine = new VendingMachine();
        machine.enterAdminMode(ADMIN_ID);

        var response = machine.setPrices(10);

        assertThat(machine.getPrice()).isEqualTo(10);
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Начальное количество монет = 0")
    void initialCoinsCountZero() {
        var machine = new VendingMachine();

        assertThat(machine.getCoins1()).isZero();
        assertThat(machine.getCoins2()).isZero();
    }

    @Test
    @DisplayName("Пополнение пользователем монет")
    void fillCoins() {
        var machine = new VendingMachine();

        var response1 = machine.putCoin1();
        var response2 = machine.putCoin1();
        var response3 = machine.putCoin1();
        var response4 = machine.putCoin2();
        var response5 = machine.putCoin2();

        assertThat(machine.getCurrentBalance()).isEqualTo(VendingMachine.coinval1 * 3 + VendingMachine.coinval2 * 2);
        assertThat(response1).isEqualTo(VendingMachine.Response.OK);
        assertThat(response2).isEqualTo(VendingMachine.Response.OK);
        assertThat(response3).isEqualTo(VendingMachine.Response.OK);
        assertThat(response4).isEqualTo(VendingMachine.Response.OK);
        assertThat(response5).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Пополнение пользователем монеты 1 вида")
    void fillCoins1() {
        var machine = new VendingMachine();

        var response = machine.putCoin1();

        assertThat(machine.getCurrentBalance()).isEqualTo(VendingMachine.coinval1);
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Пополнение пользователем монеты 2 вида")
    void fillCoins2() {
        var machine = new VendingMachine();

        var response = machine.putCoin2();

        assertThat(machine.getCurrentBalance()).isEqualTo(VendingMachine.coinval2);
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("В операционном режиме методы режима отладки возвращают 0")
    void zeroedResponsesOnAdminsMethodInOperationalMode() {
        var machine = new VendingMachine();

        machine.putCoin1();
        machine.putCoin2();

        assertThat(machine.getCurrentSum()).isZero();
        assertThat(machine.getCoins1()).isZero();
        assertThat(machine.getCoins2()).isZero();
    }

    @Test
    @DisplayName("Снятие монет c пустого счета пользователем")
    void returnFromEmptyBalanceRequested() {
        var machine = new VendingMachine();

        var response = machine.returnMoney();

        machine.enterAdminMode(ADMIN_ID);
        assertThat(machine.getCurrentSum()).isZero();
        assertThat(machine.getCurrentBalance()).isZero();
        assertThat(machine.getCoins2()).isZero();
        assertThat(machine.getCoins1()).isZero();
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Снятие монет 2 вида со счёта пользователя")
    void return2TypeCoins() {
        var machine = new VendingMachine();

        machine.putCoin2();
        var response = machine.returnMoney();

        machine.enterAdminMode(ADMIN_ID);
        assertThat(machine.getCurrentSum()).isZero();
        assertThat(machine.getCurrentBalance()).isZero();
        assertThat(machine.getCoins2()).isZero();
        assertThat(machine.getCoins1()).isZero();
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Снятие монет 1 вида со счёта пользователя")
    void return1TypeCoins() {
        var machine = new VendingMachine();

        machine.putCoin1();
        machine.putCoin2();
        var response = machine.returnMoney();

        machine.enterAdminMode(ADMIN_ID);
        assertThat(machine.getCurrentSum()).isZero();
        assertThat(machine.getCurrentBalance()).isZero();
        assertThat(machine.getCoins2()).isZero();
        assertThat(machine.getCoins1()).isZero();
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Снятие монет обоих видов со счёта пользователя")
    void returnBothCoinsTypes() {
        var machine = new VendingMachine();

        machine.enterAdminMode(ADMIN_ID);
        machine.fillCoins(MAX_COINS_AMT - 2, MAX_COINS_AMT - 2);
        machine.exitAdminMode();
        machine.putCoin1();
        machine.putCoin2();
        var response = machine.returnMoney();

        assertThat(machine.getCurrentBalance()).isZero();
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @Timeout(value=1)
    @DisplayName("Покупка продукта")
    void buyProduct() {
        var machine = createMachineWithExactlyClientBalanceToBuy(1);

        var response = machine.giveProduct(1);

        machine.enterAdminMode(ADMIN_ID);
        assertThat(machine.getCurrentSum()).isZero();
        assertThat(machine.getCurrentBalance()).isZero();
        assertThat(machine.getCoins2()).isZero();
        assertThat(machine.getCoins1()).isZero();
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Покупка продукта за монеты первого вида")
    void buyProductForFirstTypeCoins() {
        var machine = new VendingMachine();
        machine.enterAdminMode(ADMIN_ID);
        machine.setPrices(VendingMachine.coinval1);
        machine.fillProducts();
        machine.exitAdminMode();

        var response1 = machine.putCoin1();
        var response2 = machine.putCoin2();
        var response3 = machine.giveProduct(1);

        assertThat(machine.getCurrentBalance()).isEqualTo(VendingMachine.coinval2);
        assertThat(response1).isEqualTo(VendingMachine.Response.OK);
        assertThat(response2).isEqualTo(VendingMachine.Response.OK);
        assertThat(response3).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Покупка продукта за монеты второго вида")
    void buyProductForSecondTypeCoins() {
        var machine = new VendingMachine();
        machine.enterAdminMode(ADMIN_ID);
        machine.setPrices(VendingMachine.coinval2);
        machine.fillProducts();
        machine.exitAdminMode();

        var response1 = machine.putCoin2();
        var response2 = machine.putCoin1();
        var response3 = machine.giveProduct(1);

        assertThat(machine.getCurrentBalance()).isEqualTo(VendingMachine.coinval1);
        assertThat(response1).isEqualTo(VendingMachine.Response.OK);
        assertThat(response2).isEqualTo(VendingMachine.Response.OK);
        assertThat(response3).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @Timeout(value=1)
    @DisplayName("Покупка продукта со сдачей")
    void buyProductWithReturn() {
        var machine = createMachineWithExactlyClientBalanceToBuy(1);

        machine.putCoin1();
        machine.putCoin2();
        var response = machine.giveProduct(1);

        assertThat(machine.getCurrentBalance()).isEqualTo(3);
        assertThat(response).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @Timeout(value=1)
    @DisplayName("Покупка продукта со взятием сдачи")
    void buyProductWithReturnRequested() {
        var machine = createMachineWithExactlyClientBalanceToBuy(1);

        machine.putCoin1();
        machine.putCoin2();
        var response1 = machine.giveProduct(1);
        var response2 = machine.returnMoney();

        machine.enterAdminMode(ADMIN_ID);
        assertThat(machine.getCurrentSum()).isZero();
        assertThat(machine.getCurrentBalance()).isZero();
        assertThat(machine.getCoins2()).isZero();
        assertThat(machine.getCoins1()).isZero();
        assertThat(response1).isEqualTo(VendingMachine.Response.OK);
        assertThat(response2).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Покупка продукта с сменой цены")
    void buyProductWithPriceChanged() {
        var machine = new VendingMachine();

        machine.enterAdminMode(ADMIN_ID);
        machine.fillProducts();
        machine.setPrices(2);
        machine.exitAdminMode();
        var response1 = machine.putCoin2();
        var response2 = machine.giveProduct(1);

        machine.enterAdminMode(ADMIN_ID);
        assertThat(machine.getCurrentSum()).isZero();
        assertThat(machine.getCurrentBalance()).isZero();
        assertThat(machine.getCoins2()).isZero();
        assertThat(machine.getCoins1()).isZero();
        assertThat(response1).isEqualTo(VendingMachine.Response.OK);
        assertThat(response2).isEqualTo(VendingMachine.Response.OK);
    }

    @Test
    @DisplayName("Покупка 3х продуктов с сменой цены")
    void buy3ProductsWithPriceChanged() {
        var machine = new VendingMachine();

        machine.enterAdminMode(ADMIN_ID);
        machine.fillProducts();
        machine.setPrices(VendingMachine.coinval1);
        machine.exitAdminMode();
        var response1 = machine.putCoin2();
        var response2 = machine.putCoin1();
        var response3 = machine.giveProduct(3);

        machine.enterAdminMode(ADMIN_ID);
        assertThat(machine.getCurrentSum()).isZero();
        assertThat(machine.getCurrentBalance()).isZero();
        assertThat(machine.getCoins2()).isZero();
        assertThat(machine.getCoins1()).isZero();
        assertThat(response1).isEqualTo(VendingMachine.Response.OK);
        assertThat(response2).isEqualTo(VendingMachine.Response.OK);
        assertThat(response3).isEqualTo(VendingMachine.Response.OK);
    }

    public static VendingMachine createMachineWithExactlyClientBalanceToBuy(int amt) {
        var machine = new VendingMachine();
        machine.enterAdminMode(ADMIN_ID);
        machine.fillProducts();
        machine.exitAdminMode();

        for (int i = 0; i < machine.getPrice(); i++) {
            machine.putCoin1();
        }

        return machine;
    }
}

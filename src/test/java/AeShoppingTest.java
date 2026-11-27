import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.switchTo;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;
import static com.codeborne.selenide.WebDriverRunner.webdriver;

@DisplayName("Покупка товара на American Eagle")
public class AeShoppingTest {

    private static final String PRODUCT_URL =
            "https://www.ae.com/us/en/p/women/jeans/flare-bootcut-jeans/ae-super-low-rise-kick-boot-jean/1437_6248_896";
    private static final String PRODUCT_NAME = "AE Super Low-Rise Kick Boot Jean";
    private static final String PRODUCT_SIZE = "000 Short";

    @BeforeAll
    static void setUp() {
        Configuration.browser = "chrome";
        Configuration.browserSize = "1920x1080";
        Configuration.timeout = 60_000;
        Configuration.pageLoadStrategy = "eager";
    }

    @Test
    @DisplayName("Добавление товара в корзину и переход к оплате PayPal")
    void addProductToCartAndOpenPayPal() {
        // Открываем страницу выбранного товара.
        open(PRODUCT_URL);

        // Выбираем размер 000 Short и проверяем, что он отображается как выбранный.
        $(".dropdown-text").shouldBe(visible).click();
        $$(".sku-size")
                .findBy(text(PRODUCT_SIZE))
                .shouldBe(visible)
                .click();
        $(".dropdown-text").shouldHave(text(PRODUCT_SIZE));

        // Добавляем товар в корзину.
        $$("button")
                .findBy(text("Add to Bag"))
                .shouldBe(visible, enabled)
                .click();

        // Открываем корзину.
        $$("a, button")
                .findBy(text("View Bag"))
                .shouldBe(visible)
                .click();

        // Проверяем, что в корзине находится нужный товар и выбранный размер.
        $("body").shouldHave(text(PRODUCT_NAME));
        $("body").shouldHave(text(PRODUCT_SIZE));

        // Переходим к PayPal через встроенный iframe.
        switchTo().frame($("iframe[title*='PayPal']").shouldBe(visible));
        $(".paypal-button-label-container")
                .shouldBe(visible, enabled)
                .click();

        // Проверяем, что открылось окно PayPal.
        switchTo().window(1);
        webdriver().shouldHave(urlContaining("paypal.com"));
    }
}

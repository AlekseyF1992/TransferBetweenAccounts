package ru.netology;

import com.codeborne.selenide.ClickOptions;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import java.time.Duration;
import java.util.List;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class TransferPage {

    public DashboardPage transfer(String fromCardNumber, String amount) {
        // заполняем поле - Сумма
        fillAmountField(amount);
        // заполняем поле - Откуда
        fillFromFieldViaJs(fromCardNumber);
        // обычный клик форму не отправлял, поэтому отправляем форму JS-кликом
        submitViaJs();
        // Проверяем, что вернулись к списку карт
        ensureRedirectedToDashboard();
        return new DashboardPage();
    }

    //Заполняет поле суммы и проверяет, что значение применилось.
    private void fillAmountField(String amount) {
        SelenideElement amountField = $("[data-test-id='amount'] input");
        amountField.setValue(amount);
        amountField.shouldHave(Condition.value(amount), Duration.ofSeconds(5));
    }

    private void fillFromFieldViaJs(String cardNumber) {
        SelenideElement fromField = $("[data-test-id='from'] input");
        Selenide.executeJavaScript(
                "const el = arguments[0];" +
                        "const setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                        "setter.call(el, arguments[1]);" +
                        "el.dispatchEvent(new Event('input', {bubbles: true}));" +
                        "el.dispatchEvent(new Event('change', {bubbles: true}));",
                fromField, cardNumber);
        // проверка: номер должен оказаться в поле целиком
        fromField.shouldHave(Condition.value(cardNumber), Duration.ofSeconds(5));
    }

    // отправляем форму
    private void submitViaJs() {
        $("[data-test-id='action-transfer']").click(ClickOptions.usingJavaScript());
    }

    //проверяем, что форма перевода закрылась и мы вернулись к списку карт.
    private void ensureRedirectedToDashboard() {
        if (stillOnTransferPage()) {
            throw new IllegalStateException(
                    "Остались на форме перевода. Ошибки на странице: " + collectErrors());
        }
    }

    // проверяет, находимся ли мы всё ещё на странице перевода, по видимости поляСумма

    private boolean stillOnTransferPage() {
        return $("[data-test-id='amount'] input").is(Condition.visible);
    }

    //Собирает тексты ошибок страницы: уведомление и подсказки под полями
    private String collectErrors() {
        List<String> errors = $$("[data-test-id='error-notification'], .input__sub").texts();
        return errors.isEmpty()
                ? "нет видимых ошибок (возможно, баг приложения)"
                : String.join(" | ", errors);
    }
}
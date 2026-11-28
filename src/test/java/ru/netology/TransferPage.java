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
        // заполняем поле сумма
        SelenideElement amountField = $("[data-test-id='amount'] input");
        setValueReliably(amountField, amount);

        // заполняем поле откуда
        SelenideElement fromField = $("[data-test-id='from'] input");
        setValueReliably(fromField, fromCardNumber);

        // отправляем форму JS-кликом
        $("[data-test-id='action-transfer']").click(ClickOptions.usingJavaScript());

        // проверяем, что вернулись к списку карт, иначе — отказ с ошибками страницы
        ensureRedirectedToDashboard();

        return new DashboardPage();
    }

    private void setValueReliably(SelenideElement field, String value) {
        field.click();
        field.setValue(value);

        if (!value.equals(field.getValue())) {
            System.out.println("DIAG: значение не прилипло через клавиатуру, ставлю через JS");
            Selenide.executeJavaScript(
                    "const el = arguments[0];" +
                            "const setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                            "setter.call(el, arguments[1]);" +
                            "el.dispatchEvent(new Event('input', {bubbles: true}));" +
                            "el.dispatchEvent(new Event('change', {bubbles: true}));",
                    field, value);
        }

        field.shouldHave(Condition.value(value), Duration.ofSeconds(5));
    }

    private void ensureRedirectedToDashboard() {
        if (stillOnTransferPage()) {
            throw new IllegalStateException(
                    "Остались на форме перевода. Ошибки на странице: " + collectErrors());
        }
    }


    private boolean stillOnTransferPage() {
        return $("[data-test-id='amount'] input").is(Condition.visible);
    }

    
    private String collectErrors() {
        List<String> errors = $$("[data-test-id='error-notification'], .input__sub").texts();
        return errors.isEmpty()
                ? "нет видимых ошибок (возможно, баг приложения)"
                : String.join(" | ", errors);
    }
}
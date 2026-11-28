package ru.netology;

import com.codeborne.selenide.ClickOptions;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class VerificationPage {

    //вводим код подтверждения
    public DashboardPage verify(String code) {
        SelenideElement codeField = $("[data-test-id='code'] input");

        // ждём, что страница кода действительно загрузилась
        codeField.shouldBe(Condition.visible, Duration.ofSeconds(15));

        // обычный ввод с клавиатуры (работает из IDEA)
        codeField.setValue(code);

        // если значение не принято в CI — ставим через нативный setter React
        if (!code.equals(codeField.getValue())) {
            System.out.println("DIAG: код не принят через клавиатуру, ставлю через JS");
            setValueViaJs(codeField, code);
        }

        // дальше не идём, пока код реально не окажется в поле
        codeField.shouldHave(Condition.value(code), Duration.ofSeconds(5));

        // Отправляем: обычный клик, при залипании — JS-клик
        continueButton().click();
        if (codeField.is(Condition.visible)) {
            System.out.println("DIAG: обычный клик не увёл со страницы кода, делаю JS-клик");
            continueButton().click(ClickOptions.usingJavaScript());
        }

        // Ждём заголовок "Ваши карты"
        $("h1").shouldHave(Condition.text("Ваши карты"), Duration.ofSeconds(20));
        return new DashboardPage();
    }

    private SelenideElement continueButton() {
        return $$("button").findBy(exactText("Продолжить"));
    }
    
    private void setValueViaJs(SelenideElement field, String value) {
        Selenide.executeJavaScript(
                "const el = arguments[0];" +
                        "const setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                        "setter.call(el, arguments[1]);" +
                        "el.dispatchEvent(new Event('input', {bubbles: true}));" +
                        "el.dispatchEvent(new Event('change', {bubbles: true}));",
                field, value);
    }
}
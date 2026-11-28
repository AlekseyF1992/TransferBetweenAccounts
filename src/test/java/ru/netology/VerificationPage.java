package ru.netology;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import java.time.Duration;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class VerificationPage {
    
    public DashboardPage verify(String code) {
        SelenideElement codeField = $("[data-test-id='code'] input");

        // ждём, что страница кода действительно отрисовалась после клика на логине
        codeField.shouldBe(Condition.visible, Duration.ofSeconds(15));

        // вводим код и проверяем, что значение не сбросилось
        codeField.setValue(code);
        if (!code.equals(codeField.getValue())) {
            System.out.println("DIAG: значение кода потерялось после ввода, вводим повторно");
            codeField.setValue(code);
        }
        codeField.shouldHave(Condition.value(code), Duration.ofSeconds(5));

        continueButton().click();

        // ждём заголовок "Ваши карты"
        $("h1").shouldHave(Condition.text("Ваши карты"), Duration.ofSeconds(20));
        return new DashboardPage();
    }

    private SelenideElement continueButton() {
        return $$("button").findBy(exactText("Продолжить"));
    }
}
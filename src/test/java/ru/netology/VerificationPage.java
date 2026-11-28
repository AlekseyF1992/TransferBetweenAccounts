package ru.netology;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class VerificationPage {

    public DashboardPage verify(String code) {
        $("[data-test-id='code'] input").setValue(code);
        continueButton().click();
        return new DashboardPage();
    }

    private SelenideElement continueButton() {
        return $$("button").findBy(exactText("Продолжить"));
    }
}
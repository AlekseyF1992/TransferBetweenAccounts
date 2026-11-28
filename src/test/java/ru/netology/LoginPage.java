package ru.netology;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class LoginPage {

    public LoginPage open() {
        Selenide.open("http://localhost:9999");
        return this;
    }

    public VerificationPage login(String login, String password) {
        $("[data-test-id='login'] input").setValue(login);
        $("[data-test-id='password'] input").setValue(password);
        continueButton().click();
        return new VerificationPage();
    }

    private SelenideElement continueButton() {
        return $$("button").findBy(exactText("Продолжить"));
    }
}
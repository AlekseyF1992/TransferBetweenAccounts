package ru.netology;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class LoginPage {

    // открывает страницу входа и дожидается загрузки формы

    public LoginPage open() {
        Selenide.open("http://localhost:9999");
        $("[data-test-id='login'] input").shouldBe(Condition.visible, Duration.ofSeconds(30));
        return this;
    }

    // заполняет логин и пароль, отправляет форму входа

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
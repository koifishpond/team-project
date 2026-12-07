package view.Profile;

import interface_adapter.Profile.Login.LoginController;

import java.util.function.Supplier;

public final class LoginCommand implements ProfileCommand {
    private final LoginController controller;
    private final Supplier<String> username;
    private final Supplier<String> password;

    public LoginCommand(LoginController controller,
                        Supplier<String> username,
                        Supplier<String> password) {
        this.controller = controller;
        this.username = username;
        this.password = password;
    }

    @Override
    public void execute() {
        controller.login(username.get(), password.get());
    }
}

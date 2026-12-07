package view.Profile;

import interface_adapter.Profile.ResetPassword.ResetPasswordController;

import java.util.function.Supplier;

public final class VerifyAccountCommand implements ProfileCommand {
    private final ResetPasswordController controller;
    private final Supplier<String> username;
    private final Supplier<String> email;

    public VerifyAccountCommand(ResetPasswordController controller,
                                Supplier<String> username,
                                Supplier<String> email) {
        this.controller = controller;
        this.username = username;
        this.email = email;
    }

    @Override
    public void execute() {
        controller.verifyAccount(username.get(), email.get());
    }
}

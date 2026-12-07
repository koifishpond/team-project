package view.Profile;

import interface_adapter.Profile.ResetPassword.ResetPasswordController;

import java.util.function.Supplier;

public final class ResetPasswordCommand implements ProfileCommand {
    private final ResetPasswordController controller;
    private final Supplier<String> username;
    private final Supplier<String> email;
    private final Supplier<String> newPassword;

    public ResetPasswordCommand(ResetPasswordController controller,
                                Supplier<String> username,
                                Supplier<String> email,
                                Supplier<String> newPassword) {
        this.controller = controller;
        this.username = username;
        this.email = email;
        this.newPassword = newPassword;
    }

    @Override
    public void execute() {
        controller.resetPassword(username.get(), email.get(), newPassword.get());
    }
}

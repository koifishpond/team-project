package view.Profile;

import interface_adapter.Profile.CreateProfile.ProfileController;

import java.util.function.Supplier;

public final class CreateProfileCommand implements ProfileCommand {
    private final ProfileController controller;
    private final Supplier<String> username;
    private final Supplier<String> password;
    private final Supplier<String> email;
    private final Supplier<String> phoneNumber;

    public CreateProfileCommand(ProfileController controller,
                                Supplier<String> username,
                                Supplier<String> password,
                                Supplier<String> email,
                                Supplier<String> phoneNumber) {
        this.controller = controller;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    @Override
    public void execute() {
        controller.createProfile(
                username.get(),
                password.get(),
                email.get(),
                phoneNumber.get()
        );
    }
}

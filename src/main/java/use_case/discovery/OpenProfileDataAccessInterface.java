package usecase.discovery;

import java.util.UUID;

/** Defines the OpenProfileDataAccessInterface contract. */
public interface OpenProfileDataAccessInterface {
  OpenProfileResult authorizeDetail(UUID sessionToken, UUID exposureId);
}

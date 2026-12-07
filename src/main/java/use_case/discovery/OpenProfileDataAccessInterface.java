package usecase.discovery;

import java.util.UUID;

/** Defines the OpenProfileDataAccessInterface contract. */
public interface OpenProfileDataAccessInterface {
  /**
   * Performs the authorize detail operation.
    *
   * @param sessionToken the session token
   * @param exposureId the exposure id
   * @return the authorize detail
   */
  OpenProfileResult authorizeDetail(UUID sessionToken, UUID exposureId);
}

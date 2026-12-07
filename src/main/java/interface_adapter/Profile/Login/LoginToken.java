package interfaceadapter.profile.login;

/** Represents LoginToken. */
public final class LoginToken {
  private Integer userId;

  /**
   * Returns the user id.
    *
   * @return the user id
   */
  public Integer getUserId() {
    return userId;
  }

  /**
   * Sets the user id.
    *
   * @param userId the user id
   */
  public void setUserId(int userId) {
    this.userId = userId;
  }

  /**
   * Performs the clear operation.
   */
  public void clear() {
    userId = null;
  }
}

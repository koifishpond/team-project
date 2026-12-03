package use_case.ManageMatches.Block;

public class BlockOutputData {
    private final int blockedUserId;

    public BlockOutputData(int blockedUserId) {
        this.blockedUserId = blockedUserId;
    }
    public int getBlockedUserId() {
        return blockedUserId;
    }
}

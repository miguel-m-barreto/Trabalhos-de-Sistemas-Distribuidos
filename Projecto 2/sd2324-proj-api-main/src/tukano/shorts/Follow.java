package tukano.shorts;

import tukano.api.java.Result;
import tukano.api.java.Shorts;

public class Follow {

    private final Shorts shortsService;

    public Follow(Shorts shortsService) {
        this.shortsService = shortsService;
    }

    /**
     * Method to follow or unfollow another user.
     *
     * @param userId         The user who wants to perform the follow/unfollow action.
     * @param userToFollowId The user to be followed or unfollowed.
     * @param isFollowing    A boolean flag indicating whether the action is to follow (true) or unfollow (false).
     * @param password       The password of the user performing the action.
     * @return A Result indicating the outcome of the follow/unfollow action.
     */
    public Result<Void> follow(String userId, String userToFollowId, boolean isFollowing, String password) {
        return shortsService.follow(userId, userToFollowId, isFollowing, password);
    }
}

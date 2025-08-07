package tukano.api;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Follow {
    @Id
    String followed;
    @Id
    String follower;

    public Follow() {
    }

    public Follow(String follower, String followed) {
        super();
        this.followed = followed;
        this.follower = follower;
    }

    public String getFollowed() {
        return followed;
    }

    public void setFollowed(String followed) {
        this.followed = followed;
    }

    public String getFollower() {
        return this.follower;
    }

    public void setFollower(String follower) {
        this.follower = follower;
    }

    @Override
    public String toString() {
        return "Follow [follower=" + follower + ", followed=" + followed;
    }
}

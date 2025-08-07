package tukano.api;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Like_Shorts {
    @Id
    String userId;
    @Id
    String shortId;

    public Like_Shorts() {
    }

    public Like_Shorts(String userId, String shortId) {
        super();
        this.userId = userId;
        this.shortId = shortId;
    }

    public String getShortId() {
        return this.shortId;
    }

    public void setShortId(String shortId) {
        this.shortId = shortId;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "Like [userId=" + userId + ", shortId=" + shortId;
    }
}

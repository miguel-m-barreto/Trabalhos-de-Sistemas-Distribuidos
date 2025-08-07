package tukano.shorts.java;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import tukano.api.Short;
import tukano.api.User;
import tukano.api.java.Result;
import tukano.api.java.Shorts;
import tukano.api.java.Users;
import tukano.users.java.JavaUsers;

import java.util.UUID;
import static java.util.UUID.randomUUID;

public class JavaShorts implements Shorts{
    private final Map<String,Short> shorts = new HashMap<>();

	private static Logger Log = Logger.getLogger(JavaUsers.class.getName());
    private Users jUsers = new JavaUsers();

    @Override
    public Result<Short> createShort(String userId, String password) {
        System.out.println("CreateShort");
        String shortID = randomUUID().toString();
        String blobUrl = ""; //getBlobUrl

        Result userResult = jUsers.getUser(userId, password);

        if(userResult == Result.ok()){
            Short newShort = new Short(shortID, userId, blobUrl);
            shorts.put(shortID, newShort);
            return Result.ok(newShort);
        }else{
            return userResult;
        }
    }

    @Override
    public Result<Void> deleteShort(String shortId, String password) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteShort'");
    }

    @Override
    public Result<Short> getShort(String shortId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getShort'");
    }

    @Override
    public Result<List<String>> getShorts(String userId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getShorts'");
    }

    @Override
    public Result<Void> follow(String userId1, String userId2, boolean isFollowing, String password) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'follow'");
    }

    @Override
    public Result<List<String>> followers(String userId, String password) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'followers'");
    }

    @Override
    public Result<Void> like(String shortId, String userId, boolean isLiked, String password) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'like'");
    }

    @Override
    public Result<List<String>> likes(String shortId, String password) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'likes'");
    }

    @Override
    public Result<List<String>> getFeed(String userId, String password) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getFeed'");
    }

}


/*

*/
package tukano.shorts.java;

import tukano.Client_Factory;
import tukano.Discovery;
import tukano.api.Follow;
import tukano.api.Like_Shorts;
import tukano.api.Short;
import tukano.api.User;
import tukano.api.java.Result;
import tukano.api.java.Result.ErrorCode;
import tukano.api.java.Shorts;
import tukano.persistence.Hibernate;
import tukano.shorts.ShortsComparator;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import static java.util.UUID.randomUUID;

public class JavaShorts implements Shorts {
    private static Discovery d = Discovery.getInstance();
    private static Logger Log = Logger.getLogger(JavaShorts.class.getName());
    private final Hibernate h = Hibernate.getInstance();
    private Client_Factory clientFactory;

    public JavaShorts() {
        this.clientFactory = new Client_Factory();
    }

    @Override
    public Result<Short> createShort(String userId, String password) {

        String shortID = randomUUID().toString();
        String blobUrl = buildBlobUri(shortID);

        if (userId == null || password == null) {
            Log.info("User object invalid.");
            return Result.error(ErrorCode.BAD_REQUEST);
        }
        Result<User> uResult = clientFactory.getUsersClient().getUser(userId, password);

        if (!uResult.isOK()) {
            Log.info("User does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        User user = uResult.value();

        if (!user.pwd().equals(password)) {
            Log.info("Password is incorrect.");
            return Result.error(ErrorCode.FORBIDDEN);
        }

        Short s = new Short(shortID, userId, blobUrl);
        h.persist(s);
        return Result.ok(s);
    }

    @Override
    public Result<Void> deleteShort(String shortId, String password) {
        List<Short> shorts = h.jpql(String.format("SELECT s FROM Short s WHERE s.shortId = \"%s\"", shortId),
                Short.class);

        if (shorts.isEmpty()) {
            Log.info("Short does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        Short s = shorts.get(0);
        String userId = s.getOwnerId();

        Result<User> u = clientFactory.getUsersClient().getUser(userId, password);

        if (!u.isOK()) {
            return Result.error(u.error());
        }

        User user = u.value();

        if (!user.pwd().equals(password)) {
            Log.info("Password is incorrect.");
            return Result.error(ErrorCode.FORBIDDEN);
        }
        System.out.println("BLOB URL ---------------> " + s.getBlobUrl());   
        String[] blobUrlsToDelete = s.getBlobUrl().split("\\|");
        for(int i = 0; i < blobUrlsToDelete.length; i++){
            System.out.printf("pos i = %d -> %s", i, blobUrlsToDelete[i]);
        }

        for(int i = 0; i < blobUrlsToDelete.length; i++){
        String blobUrl = blobUrlsToDelete[i];
        System.out.println("BLOB URL ---------------> " + blobUrl);    
        String[] parts = blobUrl.split("/blobs/");
        String url = parts[0];

        clientFactory.getBlobsClient(url).delete(shortId);
    }
        h.delete(s);
        return Result.ok();
    }

    @Override
    public Result<Short> getShort(String shortId) {
        // Hibernate request
        List<Short> shorts = h.jpql(String.format("SELECT s FROM Short s WHERE s.shortId = \"%s\"", shortId),
                Short.class);

        if (shorts.isEmpty() || shortId == null) {
            Log.info("Short does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        Short s = shorts.get(0);

        return Result.ok(s);
    }

    @Override
    public Result<List<String>> getShorts(String userId) {
        Result<User> u = clientFactory.getUsersClient().getUser(userId, "");

        if (u.error() == ErrorCode.NOT_FOUND) {
            Log.info("User does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        // Hibernate request
        List<String> shorts = h.jpql(String.format("SELECT s.shortId FROM Short s WHERE s.ownerId = \"%s\"", userId),
                String.class);

        return Result.ok(shorts);
    }

    @Override
    public Result<Void> follow(String follower, String followed, boolean isFollowing, String password) {
        Result<User> user1Result = clientFactory.getUsersClient().getUser(follower, password);
        Result<User> user2Result = clientFactory.getUsersClient().getUser(followed, "");

        if (user1Result.error() == ErrorCode.NOT_FOUND || user2Result.error() == ErrorCode.NOT_FOUND) {
            Log.info("One or both users do not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        if (!user1Result.value().pwd().equals(password)) {
            Log.info("Password is incorrect for user1.");
            return Result.error(ErrorCode.FORBIDDEN);
        }

        List<Follow> fList = h
                .jpql(String.format("SELECT f FROM Follow f WHERE f.followed = \"%s\" and f.follower =  \"%s\" ",
                        followed, follower), Follow.class);

        if (!fList.isEmpty()) {
            if (!isFollowing) {
                Follow f = fList.get(0);
                h.delete(f);
            } else {
                Log.info("Follow already exists.");
                return Result.error(ErrorCode.CONFLICT);
            }
        } else {
            if (isFollowing) {
                Follow follow = new Follow(follower, followed);
                h.persist(follow);
            } else {

            }
        }

        return Result.ok();
    }

    @Override
    public Result<List<String>> followers(String userId, String password) {
        Result<User> uResult = clientFactory.getUsersClient().getUser(userId, password);

        if (uResult.error() == ErrorCode.NOT_FOUND) {
            Log.info("User does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        // Hibernate request
        List<String> followersList = h
                .jpql(String.format("SELECT f.follower FROM Follow f WHERE f.followed = \"%s\"", userId), String.class);

        return Result.ok(followersList);
    }

    @Override
    public Result<Void> like(String shortId, String userId, boolean isLiked, String password) {
        Result<User> uResult = clientFactory.getUsersClient().getUser(userId, password);
        List<Short> shorts = h.jpql(String.format("SELECT s FROM Short s WHERE s.shortId = \"%s\"", shortId),
                Short.class);

        if (shortId == null || userId == null || password == null) {
            Log.info("invalid arguments.");
            return Result.error(ErrorCode.BAD_REQUEST);
        }

        if (uResult.error() == ErrorCode.NOT_FOUND || shorts.isEmpty()) {
            Log.info("User or short does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        if (!uResult.value().getPwd().equals(password)) {
            Log.info("Password is incorrect for user.");
            return Result.error(ErrorCode.FORBIDDEN);
        }

        List<Like_Shorts> likes = h.jpql(String
                        .format("SELECT l FROM Like_Shorts l WHERE l.userId = \"%s\" and l.shortId = \"%s\"", userId, shortId),
                Like_Shorts.class);
        Short s = shorts.get(0);

        if (likes.isEmpty()) {
            if (isLiked) {
                Like_Shorts newLike = new Like_Shorts(userId, shortId);
                s.setTotalLikes(s.getTotalLikes() + 1);
                h.update(s);
                h.persist(newLike);
            }
        } else {
            if (!isLiked) {
                s.setTotalLikes(s.getTotalLikes() - 1);
                h.update(s);
                h.delete(likes.get(0));
            } else {
                Log.info("Like already exists.");
                return Result.error(ErrorCode.CONFLICT);
            }
        }

        return Result.ok();
    }

    @Override
    public Result<List<String>> likes(String shortId, String password) {
        Result<Short> sResult = getShort(shortId);

        if (sResult.error() == ErrorCode.NOT_FOUND) {
            Log.info("Short does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        Short s = sResult.value();

        Result<User> uResult = clientFactory.getUsersClient().getUser(s.getOwnerId(), password);

        if (uResult.error() == ErrorCode.NOT_FOUND) {
            Log.info("User does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        if (!uResult.value().getPwd().equals(password)) {
            Log.info("Password is incorrect for owner.");
            return Result.error(ErrorCode.FORBIDDEN);
        }

        List<Like_Shorts> likes = h.jpql(String.format("SELECT l FROM Like_Shorts l WHERE l.shortId = \"%s\"", shortId),
                Like_Shorts.class);
        List<String> likesList = new ArrayList<>();

        for (int i = 0; i < likes.size(); i++) {
            likesList.add(likes.get(i).getUserId());   
        }
        return Result.ok(likesList);
    }

    @Override
    public Result<List<String>> getFeed(String userId, String password) {
        Result<User> uResult = clientFactory.getUsersClient().getUser(userId, password);

        if (uResult.error() == ErrorCode.NOT_FOUND) {
            Log.info("User does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        List<String> followed = h
                .jpql(String.format("SELECT f.followed FROM Follow f WHERE f.follower = \"%s\"", userId), String.class);
        List<Short> myShorts = h.jpql(String.format("SELECT s FROM Short s WHERE s.ownerId = \"%s\"", userId),
                Short.class);
        List<Short> allShorts = new ArrayList<>();
        for (Short s : myShorts) {
            allShorts.add(s);
        }

        for (int i = 0; i < followed.size(); i++) {
            List<Short> shorts = h.jpql(
                    String.format("SELECT s FROM Short s WHERE s.ownerId = \"%s\"", followed.get(i)), Short.class);
            for (Short s : shorts) {
                allShorts.add(s);
            }
        }

        ShortsComparator sComp = new ShortsComparator();

        allShorts.sort(sComp);

        List<String> allShortsId = new ArrayList<>();

        for (Short s : allShorts) {
            allShortsId.add(s.getShortId());
        }

        return Result.ok(allShortsId);
    }

    @Override
    public Result<Void> deleteUserDependencies(String userId, String pwd) {
        
        List<String> myShorts = getShorts(userId).value();

        for (String shortId : myShorts) {
            List<String> likes = likes(shortId, pwd).value();
            for (String likesId : likes) {
                List<Like_Shorts> likes_to_remove = h.jpql(
                        String.format("SELECT l FROM Like_Shorts l WHERE l.userId = \"%s\" and l.shortId = \"%s\"",
                                likesId, shortId),
                        Like_Shorts.class);
                h.delete(likes_to_remove.get(0));
            }
            deleteShort(shortId, pwd);
        }

        List<Like_Shorts> myLikes = h.jpql(String.format("SELECT l FROM Like_Shorts l WHERE l.userId = \"%s\"", userId),
                Like_Shorts.class);

        for (Like_Shorts like : myLikes) {
            String likeShortId = like.getShortId();
            List<Short> short_Without_like = h
                    .jpql(String.format("SELECT s FROM Short s WHERE s.shortId = \"%s\"", likeShortId), Short.class);
            if (!short_Without_like.isEmpty()) {
                Short currentS = short_Without_like.get(0);
                currentS.setTotalLikes(currentS.getTotalLikes() - 1);
                h.update(currentS);
            }
            h.delete(like);
        }

        List<Follow> relations = h.jpql(String
                        .format("SELECT f FROM Follow f WHERE f.follower = \"%s\" or f.followed = \"%s\"", userId, userId),
                Follow.class);

        for (Follow f : relations) {
            h.delete(f);
        }

        return Result.ok();
    }

    private List<URI> cleanDupes(URI[] uris) {
        List<URI> urisNonDupes = new ArrayList<>();

        for (int i = 0; i < uris.length; i++) {
            if (!urisNonDupes.contains(uris[i])) {
                urisNonDupes.add(uris[i]);
            }
        }

        return urisNonDupes;
    }
    private String buildBlobUri(String shortId){
        List<URI> blobUris = cleanDupes(d.knownUrisOf("blobs", 1));

        String blobUri = blobUris.get(0).toString() + "/blobs/" + shortId;;

        for(int i = 1; i < blobUris.size(); i++){
            String currentBlobUri = blobUris.get(i).toString() + "/blobs/" + shortId;
            blobUri = blobUri + "|" + currentBlobUri;
        }

        return blobUri;
    }

    private String getNextBlobServer() {
        List<String> s = h.jpql(String.format("SELECT s.shortId FROM Short s"), String.class);
        List<URI> blobUris = cleanDupes(d.knownUrisOf("blobs", 1));

        int size = blobUris.size();
        int pos = s.size() % size;
        String blobUrl = blobUris.get(pos).toString();

        return blobUrl;
    }

}

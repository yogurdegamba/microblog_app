package es.uc3m.microblog.services;

import es.uc3m.microblog.model.User;

public interface UserService {
    void register(User user);
    boolean follows(User follower, User followed);
    void follow(User follower, User followed) throws UserServiceException;
    void unfollow(User follower, User followed) throws UserServiceException;
}
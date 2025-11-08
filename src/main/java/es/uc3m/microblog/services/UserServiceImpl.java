package es.uc3m.microblog.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import es.uc3m.microblog.model.User;
import es.uc3m.microblog.model.UserRepository;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
    }
    @Override
    public boolean follows(User follower, User followed) {
        return follower.getFollowing().contains(followed);
    }   

    @Override
    public void follow(User follower, User followed) throws UserServiceException {
        if (follower.equals(followed)) {
            throw new UserServiceException("No puedes seguirte a ti mismo");
        }
        if (follows(follower, followed)) {
            throw new UserServiceException("Ya sigues a este usuario");
        }
    follower.getFollowing().add(followed);
    userRepository.save(follower);
    }

    @Override
    public void unfollow(User follower, User followed) throws UserServiceException {
        if (!follows(follower, followed)) {
            throw new UserServiceException("No sigues a este usuario");
        }
    follower.getFollowing().remove(followed);
    userRepository.save(follower);
    }
}
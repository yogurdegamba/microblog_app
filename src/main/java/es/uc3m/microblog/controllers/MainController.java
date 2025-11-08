package es.uc3m.microblog.controllers;


import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import es.uc3m.microblog.model.Message;
import es.uc3m.microblog.model.User;
// Nuevas sentencias import:
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import es.uc3m.microblog.model.UserRepository;
import es.uc3m.microblog.services.UserService;
import es.uc3m.microblog.services.UserServiceException;
import jakarta.validation.Valid;
import java.security.Principal;
import es.uc3m.microblog.model.MessageRepository;
// New classes to import:
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PathVariable;
// Nuevas clases a importar:
import org.springframework.data.domain.PageRequest;


            


@Controller
@RequestMapping(path = "/")

public class MainController {
        // Nuevos atributos:
@Autowired
private UserRepository userRepository;

@Autowired
private MessageRepository messageRepository;



@ModelAttribute("currentUser")
public User getCurrentUser(Principal principal) {
    if (principal == null) return null;
    return userRepository.findByEmail(principal.getName());
}

@PostMapping(path = "/post")
public String postMessage(@ModelAttribute Message message, Principal principal) {
    User user = userRepository.findByEmail(principal.getName());
    message.setUser(user);
    message.setTimestamp(new Date());

    messageRepository.save(message);
    
    return "redirect:message/" + message.getId();
}

@Autowired
private UserService userService;

    @GetMapping(path = "/")
    public String mainView(Model model) {
        List<Message> messages = messageRepository.findFirst10ByResponseToIsNullOrderByTimestampDesc();;
        model.addAttribute("messages", messages);
        return "main_view";
    }

    @GetMapping(path = "/user/{userId}")
public String userview(@PathVariable("userId") int userId, Model model, Principal principal) {
    Optional<User> userOpt = userRepository.findById(userId);
    if (!userOpt.isPresent()) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
    }

    User user = userOpt.get();
    model.addAttribute("user", user);

    List<Message> messages = messageRepository.findByUserOrderByTimestampDesc(user);
    model.addAttribute("messages", messages);
    model.addAttribute("messageCount", messages.size());

    if (principal != null) {
        User currentUser = userRepository.findByEmail(principal.getName());
        if (!currentUser.equals(user)) {
            boolean isFollowing = currentUser.getFollowing().contains(user);
            model.addAttribute("followButton", isFollowing ? "unfollow" : "follow");
        } else {
            model.addAttribute("followButton", "");
        }
    } else {
        model.addAttribute("followButton", "");
    }

    return "user";
}

    @GetMapping(path = "/message")
    public String messageview() {

        return "message";
    }

    @GetMapping(path = "/signup")
    public String signUpForm(User user) {
        return "signup";
    }
    @GetMapping(path = "/login")
    public String loginForm() {
    return "login";
    }


// Metodo que devuelve el signup
@PostMapping(path = "/signup")
public String signUp(@Valid @ModelAttribute("user") User user,
                     BindingResult bindingResult,
                     @RequestParam(name = "passwordRepeat") String passwordRepeat) {
    if (bindingResult.hasErrors()) {
        return "signup";
    }
    if (userRepository.findByEmail(user.getEmail()) != null) {
        return "redirect:signup?duplicate_email";
    }
    if (!user.getPassword().equals(passwordRepeat)) {
        return "redirect:signup?passwords";
    }
    userService.register(user);
    return "redirect:login?registered";
}

// Devuelve message_view
@GetMapping(path = "/message/{messageId}")
public String messageView(@PathVariable("messageId") int messageId, Model model) {
    Optional<Message> messageOpt = messageRepository.findById(messageId);
    if (!messageOpt.isPresent()) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found");
    }
    model.addAttribute("message", messageOpt.get());
    return "message_view";
}

 @PostMapping(path = "/follow/{userId}")
    public String follow(@PathVariable("userId") int followedUserId, Principal principal, Model model) {
    try {
        User follower = userRepository.findByEmail(principal.getName());
        User followed = userRepository.findById(followedUserId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        userService.follow(follower, followed);
        return "redirect:/user/" + followedUserId;
    } catch (UserServiceException e) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
    }
  }
  @PostMapping(path = "/unfollow/{userId}")
  public String unfollow(@PathVariable("userId") int followedUserId, Principal principal, Model model) {
      try {
          User follower = userRepository.findByEmail(principal.getName());
          User followed = userRepository.findById(followedUserId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
          userService.unfollow(follower, followed);
          return "redirect:/user/" + followedUserId;
      } catch (UserServiceException e) {
          throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
      }
  }


}

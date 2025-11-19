package com.example.usercrud.service;

import com.example.usercrud.dto.UserDetailsDTO;
import com.example.usercrud.entity.User;
import com.example.usercrud.entity.UserContact;
import com.example.usercrud.entity.UserEmail;
import com.example.usercrud.repository.UserContactRepository;
import com.example.usercrud.repository.UserEmailRepository;
import com.example.usercrud.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class UserService {
	private static final Logger logger = LoggerFactory.getLogger(UserService.class);


    private final UserRepository userRepository;
    private final UserEmailRepository emailRepository;
    private final UserContactRepository contactRepository;

    public UserService(UserRepository userRepository,
                       UserEmailRepository emailRepository,
                       UserContactRepository contactRepository) {
        this.userRepository = userRepository;
        this.emailRepository = emailRepository;
        this.contactRepository = contactRepository;
    }

    // CRUD Example: Create user
    public User createUser(User user) {
        return userRepository.save(user);
    }

    @Cacheable("users")
    public List<User> getAllUsers() {
    	logger.info("Fetching users from DB GET ALL USERS");
        return userRepository.findAll();
    }

    // Synchronous fetch of full user details
    public List<UserDetailsDTO> getAllUserDetailsSync() {
    	logger.info("SYNC : GETTING DETAILS FORM ALL DBs AT A TIME");
        List<User> users = userRepository.findAll();
        List<UserDetailsDTO> result = new ArrayList<>();
        for (User user : users) {
            String email = emailRepository.findByUserId(user.getId())
                    .map(UserEmail::getGmail)
                    .orElse(null);
            String contact = contactRepository.findByUserId(user.getId())
                    .map(UserContact::getContactNumber)
                    .orElse(null);
            result.add(new UserDetailsDTO(user.getId(), user.getName(), email, contact));
        }
        return result;
    }

    // Async fetching helper methods with correct return types
    @Async
    public CompletableFuture<List<User>> getAllUsersAsync() {
    	logger.info(" USER : GET ALL USERS ASYNC");
        return CompletableFuture.completedFuture(userRepository.findAll());
    }

    @Async
    public CompletableFuture<List<UserEmail>> getAllEmailsAsync() {
    	logger.info("EMAIL : GET ALL USERS ASYNC");
        return CompletableFuture.completedFuture(emailRepository.findAll());
    }

    @Async
    public CompletableFuture<List<UserContact>> getAllContactsAsync() {
    	logger.info("CONTACT : GET ALL USERS ASYNC");
        return CompletableFuture.completedFuture(contactRepository.findAll());
    }

    // Async method to get combined details
    public List<UserDetailsDTO> getAllUserDetailsAsync() throws InterruptedException, ExecutionException {
    	logger.info("ASYNC CALLED");
        CompletableFuture<List<User>> usersFuture = getAllUsersAsync();
        CompletableFuture<List<UserEmail>> emailsFuture = getAllEmailsAsync();
        CompletableFuture<List<UserContact>> contactsFuture = getAllContactsAsync();

        // Wait for all futures to complete
        CompletableFuture.allOf(usersFuture, emailsFuture, contactsFuture).join();

        List<User> users = usersFuture.get();
        List<UserEmail> emails = emailsFuture.get();
        List<UserContact> contacts = contactsFuture.get();

        // Map emails and contacts by userId for quick lookup
        Map<Long, String> emailMap = emails.stream()
                .collect(Collectors.toMap(UserEmail::getUserId, UserEmail::getGmail));
        Map<Long, String> contactMap = contacts.stream()
                .collect(Collectors.toMap(UserContact::getUserId, UserContact::getContactNumber));

        List<UserDetailsDTO> result = new ArrayList<>();
        for (User user : users) {
            result.add(new UserDetailsDTO(
                    user.getId(),
                    user.getName(),
                    emailMap.get(user.getId()),
                    contactMap.get(user.getId())
            ));
        }
        return result;
    }
}

package com.example.demo.service;

import com.example.demo.dto.request.RegisterRequest;
import com.example.demo.dto.response.*;
import com.example.demo.exception.*;
import com.example.demo.mapper.*;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final StudentRepository students;
    private final StudentLinkRequestRepository linkRequests;
    private final PasswordEncoder passwords;

    public UserService(UserRepository users, RoleRepository roles, StudentRepository students,
                       StudentLinkRequestRepository linkRequests, PasswordEncoder passwords) {
        this.users = users;
        this.roles = roles;
        this.students = students;
        this.linkRequests = linkRequests;
        this.passwords = passwords;
    }

    @Transactional
    public UserResponse registerUser(RegisterRequest request) {
        return AccountMapper.toResponse(createUser(request, role("STUDENT")));
    }

    @Transactional
    public void seedFirstAdmin(RegisterRequest request) {
        Role admin = roles.lockByName("ADMIN").orElseThrow();
        if (users.existsByEnabledTrueAndRoles_Name("ADMIN")) return;

        var existing = users.lockByUsername(normalize(request.username()));
        if (existing.isEmpty()) {
            createUser(request, admin);
            return;
        }

        User account = existing.get();
        if (!account.isEnabled() || !account.getEmail().equalsIgnoreCase(validatedEmail(request.email()))
            || !passwords.matches(request.password(), account.getPassword())) {
            throw new IllegalStateException("Classroom admin credentials do not match the existing account");
        }
        Set<Role> membership = new HashSet<>(account.getRoles());
        membership.add(admin);
        account.replaceRoles(membership);
    }

    private User createUser(RegisterRequest request, Role initialRole) {
        String username = normalize(request.username());
        if (username.length() < 3 || username.length() > 50 || username.contains(":") || username.chars().anyMatch(Character::isISOControl))
            throw new InvalidUserException("Username must contain 3 to 50 characters without colons or control characters");
        String email = validatedEmail(request.email());
        String password = request.password();
        if (password == null || password.isBlank() || password.length() < 8
            || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new InvalidUserException("Password must contain at least 8 characters and at most 72 UTF-8 bytes");
        if (users.existsByUsernameIgnoreCase(username) || users.existsByEmailIgnoreCase(email))
            throw new DuplicateUserException("Username or email is already in use");
        User account = new User(username, email, passwords.encode(password), initialRole);
        return users.saveAndFlush(account);
    }

    public List<UserResponse> list() { return users.findAll().stream().map(AccountMapper::toResponse).toList(); }
    public UserResponse get(Long id) {
        return AccountMapper.toResponse(users.findById(id).orElseThrow(this::missingUser));
    }
    public UserResponse ownProfile(String username) { return AccountMapper.toResponse(account(username)); }

    public AccountProfileResponse accountProfile(String username, boolean canReadDirectory) {
        UserResponse account = ownProfile(username);
        boolean student = account.roles().contains("STUDENT");
        StudentResponse academicProfile = student
            ? students.findByUser_Id(account.id()).map(StudentMapper::toResponse).orElse(null)
            : null;
        StudentLinkRequestResponse linkRequest = student && academicProfile == null
            ? linkRequests.findFirstByUser_IdOrderByIdDesc(account.id()).map(StudentLinkRequestResponse::from).orElse(null)
            : null;
        return new AccountProfileResponse(account, canReadDirectory, academicProfile, linkRequest);
    }

    public StudentResponse ownStudent(String username) {
        return StudentMapper.toResponse(students.findByUser_Username(username)
            .filter(student -> student.getUser().getRoles().stream().anyMatch(role -> role.getName().equals("STUDENT")))
            .orElseThrow(ProfileNotLinkedException::new));
    }
    @Transactional
    public UserResponse updateOwnEmail(String username, String email) {
        User user = users.lockByUsername(username).orElseThrow(this::missingUser);
        return updateEmail(user, email);
    }
    @Transactional
    public UserResponse updateEmail(Long id, String input) {
        return updateEmail(locked(id), input);
    }

    private UserResponse updateEmail(User user, String input) {
        String email = validatedEmail(input);
        if (!email.equalsIgnoreCase(user.getEmail()) && users.existsByEmailIgnoreCase(email))
            throw new DuplicateUserException("Email is already in use");
        user.setEmail(email);
        return AccountMapper.toResponse(users.saveAndFlush(user));
    }

    @Transactional
    public UserResponse assignRoles(Long id, Set<String> names) {
        if (names == null || names.isEmpty()) throw new InvalidUserException("Select at least one role");
        lockAdminMembership();
        User user = locked(id);
        Set<Role> selection = new HashSet<>();
        for (String name : names) selection.add(role(name));
        if (!names.contains("ADMIN")) protectLastAdmin(user);
        if (!names.contains("STUDENT") && students.existsByUser_Id(id)) {
            throw new ConflictException("Unlink the academic record before removing the STUDENT role");
        }
        user.replaceRoles(selection);
        return AccountMapper.toResponse(users.saveAndFlush(user));
    }

    @Transactional
    public UserResponse setEnabled(Long id, Boolean enabled) {
        if (enabled == null) throw new InvalidUserException("enabled is required");
        lockAdminMembership();
        User user = locked(id);
        if (!enabled) protectLastAdmin(user);
        user.setEnabled(enabled);
        return AccountMapper.toResponse(users.saveAndFlush(user));
    }

    private User account(String username) {
        return users.findByUsernameIgnoreCase(username).orElseThrow(this::missingUser);
    }
    private User locked(Long id) { return users.lockById(id).orElseThrow(this::missingUser); }
    private ResourceNotFoundException missingUser() { return new ResourceNotFoundException("User not found"); }
    private Role role(String name) {
        return roles.findByName(name).orElseThrow(() -> new InvalidUserException("Unknown role"));
    }
    private void lockAdminMembership() {
        // Serialize changes affecting the last enabled administrator across all instances.
        roles.lockByName("ADMIN").orElseThrow();
    }
    private void protectLastAdmin(User user) {
        if (user.isEnabled() && user.getRoles().stream().anyMatch(r -> r.getName().equals("ADMIN"))
            && !users.existsByIdNotAndEnabledTrueAndRoles_Name(user.getId(), "ADMIN"))
            throw new ConflictException("At least one enabled administrator is required");
    }
    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
    private static String validatedEmail(String value) {
        String email = normalize(value);
        if (email.length() > 254 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new InvalidUserException("Invalid email address");
        return email;
    }
}

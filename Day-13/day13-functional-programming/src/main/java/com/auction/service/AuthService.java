package com.auction.service;

import com.auction.model.Admin;
import com.auction.model.AuctionRole;
import com.auction.model.Bidder;
import com.auction.model.Seller;
import com.auction.model.User;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Authentication and User Management Service implementing FR1.
 *
 * Day 13 Functional Programming Enhancements:
 * - Replaces the role-creation switch ladder with an EnumMap of lambda factories.
 * - Adds Predicate-based filtering (findUsers), Consumer-based processing (processUsers),
 *   and Supplier-based default guest user creation.
 */
public class AuthService {

    @FunctionalInterface
    private interface RoleUserFactory {
        User create(int id, String username, String password, String name, String email, String extraDetail, double budget);
    }

    private static final Map<AuctionRole, RoleUserFactory> ROLE_FACTORIES = new EnumMap<>(AuctionRole.class);

    static {
        ROLE_FACTORIES.put(AuctionRole.ADMIN, (id, username, password, name, email, extra, budget) ->
                new Admin(id, username, password, name, email,
                        (extra != null && !extra.trim().isEmpty()) ? extra.trim() : "General Operations"));
        ROLE_FACTORIES.put(AuctionRole.SELLER, (id, username, password, name, email, extra, budget) ->
                new Seller(id, username, password, name, email,
                        (extra != null && !extra.trim().isEmpty()) ? extra.trim() : name + "'s Store", 5.0));
        ROLE_FACTORIES.put(AuctionRole.BIDDER, (id, username, password, name, email, extra, budget) ->
                new Bidder(id, username, password, name, email, budget > 0 ? budget : 10000.0));
        ROLE_FACTORIES.put(AuctionRole.GUEST, (id, username, password, name, email, extra, budget) ->
                new User(id, username, password, name, email, AuctionRole.GUEST));
    }

    // PRIMARY REGISTRY: ArrayList preserves insertion order and allows ordered iteration
    private final List<User> registeredUsers = new ArrayList<>();

    // DEDUPLICATION INDEX: HashSet provides O(1) average membership check for unique usernames
    private final Set<String> registeredUsernames = new HashSet<>();

    private int nextUserId = 100;

    public AuthService() {
        // Seed default users for testing and demonstration
        seedDefaultUsers();
    }

    private void seedDefaultUsers() {
        registerUser("admin", "admin123", "System Admin", "admin@auction.com", AuctionRole.ADMIN, "Operations", 0.0);
        registerUser("ravi", "ravi123", "Ravi", "ravi@auction.com", AuctionRole.SELLER, "Ravi Electronics", 0.0);
        registerUser("krishna", "krishna123", "Krishna", "krishna@auction.com", AuctionRole.BIDDER, "", 75000.0);
        registerUser("meera", "meera123", "Meera", "meera@auction.com", AuctionRole.BIDDER, "", 200000.0);
    }

    /**
     * FR1: User Registration
     * Validates required details, checks for duplicate usernames using HashSet,
     * creates the concrete role instance via functional strategy map, and stores in ArrayList.
     */
    public synchronized User registerUser(String username, String password, String name,
                                         String email, AuctionRole role,
                                         String extraDetail, double budget) {
        // Validation: required fields
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Registration error: Username cannot be empty.");
        }
        if (password == null || password.trim().length() < 4) {
            throw new IllegalArgumentException("Registration error: Password must be at least 4 characters.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Registration error: Full name cannot be empty.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Registration error: Valid email address is required.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Registration error: User role must be specified.");
        }

        String normalizedUsername = username.trim().toLowerCase();

        // HashSet check: O(1) instant duplicate check
        if (registeredUsernames.contains(normalizedUsername)) {
            throw new IllegalArgumentException("Registration error: Username '" + username + "' is already registered.");
        }

        int userId = ++nextUserId;
        RoleUserFactory factory = ROLE_FACTORIES.getOrDefault(role,
                (id, un, pw, nm, em, ex, b) -> new User(id, un, pw, nm, em, role));
        User newUser = factory.create(userId, normalizedUsername, password, name.trim(), email.trim(), extraDetail, budget);

        // Add to collections
        registeredUsernames.add(normalizedUsername);
        registeredUsers.add(newUser);

        return newUser;
    }

    /**
     * FR1: User Login
     * Iterates registered users to locate matching username and validates password.
     * Password is never logged or printed.
     */
    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        String normalized = username.trim().toLowerCase();

        for (User user : registeredUsers) {
            if (user.getUsername() != null && user.getUsername().equalsIgnoreCase(normalized)) {
                if (user.verifyPassword(password)) {
                    return user; // Login success
                } else {
                    return null; // Invalid credentials
                }
            }
        }
        return null; // User not found
    }

    /**
     * Checks if a username already exists.
     * Uses HashSet for O(1) lookup.
     */
    public boolean isUsernameTaken(String username) {
        if (username == null) {
            return false;
        }
        return registeredUsernames.contains(username.trim().toLowerCase());
    }

    /**
     * Returns a snapshot of the registered users list.
     */
    public List<User> getRegisteredUsers() {
        return new ArrayList<>(registeredUsers);
    }

    /**
     * Returns the set of registered usernames.
     */
    public Set<String> getRegisteredUsernames() {
        return new HashSet<>(registeredUsernames);
    }

    /**
     * Finds a user by username.
     */
    public User findByUsername(String username) {
        if (username == null) return null;
        String normalized = username.trim().toLowerCase();
        for (User user : registeredUsers) {
            if (user.getUsername().equalsIgnoreCase(normalized)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Day 13: Filters registered users using a reusable Predicate.
     */
    public synchronized List<User> findUsers(Predicate<User> criteria) {
        List<User> matches = new ArrayList<>();
        if (criteria == null) {
            return matches;
        }
        for (User user : registeredUsers) {
            if (criteria.test(user)) {
                matches.add(user);
            }
        }
        return matches;
    }

    /**
     * Day 13: Applies a Consumer action to every user matching a Predicate.
     */
    public synchronized void processUsers(Predicate<User> criteria, Consumer<User> action) {
        if (criteria == null || action == null) {
            return;
        }
        for (User user : registeredUsers) {
            if (criteria.test(user)) {
                action.accept(user);
            }
        }
    }

    /**
     * Day 13: Provides a Supplier for creating default guest users on demand.
     */
    public Supplier<User> getDefaultGuestSupplier() {
        return User::new;
    }
}

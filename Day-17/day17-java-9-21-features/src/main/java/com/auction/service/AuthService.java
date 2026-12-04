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
import java.util.Optional;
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
        // Validation: required fields using modern String.isBlank() and strip()
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Registration error: Username cannot be empty.");
        }
        if (password == null || password.strip().length() < 4) {
            throw new IllegalArgumentException("Registration error: Password must be at least 4 characters.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Registration error: Full name cannot be empty.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Registration error: Valid email address is required.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Registration error: User role must be specified.");
        }

        String normalizedUsername = username.strip().toLowerCase();

        // HashSet check: O(1) instant duplicate check
        if (registeredUsernames.contains(normalizedUsername)) {
            throw new IllegalArgumentException("Registration error: Username '" + username + "' is already registered.");
        }

        int userId = ++nextUserId;
        RoleUserFactory factory = ROLE_FACTORIES.getOrDefault(role,
                (id, un, pw, nm, em, ex, b) -> new User(id, un, pw, nm, em, role));
        User newUser = factory.create(userId, normalizedUsername, password, name.strip(), email.strip(), extraDetail, budget);

        // Add to collections
        registeredUsernames.add(normalizedUsername);
        registeredUsers.add(newUser);

        return newUser;
    }

    /**
     * FR1: User Login returning Optional<User> instead of null.
     * Password is never logged or printed.
     */
    public synchronized Optional<User> login(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        String normalized = username.trim().toLowerCase();
        return registeredUsers.stream()
                .filter(u -> u.getUsername() != null && u.getUsername().equalsIgnoreCase(normalized))
                .findFirst()
                .filter(u -> u.verifyPassword(password));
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
    public synchronized List<User> getRegisteredUsers() {
        return new ArrayList<>(registeredUsers);
    }

    /**
     * Returns the set of registered usernames.
     */
    public synchronized Set<String> getRegisteredUsernames() {
        return new HashSet<>(registeredUsernames);
    }

    /**
     * Finds a user by ID without returning null.
     */
    public synchronized Optional<User> findById(int userId) {
        return registeredUsers.stream()
                .filter(u -> u.getId() == userId)
                .findFirst();
    }

    /**
     * Finds a Bidder by ID using Optional.filter + map.
     */
    public synchronized Optional<Bidder> findBidderById(int bidderId) {
        return findById(bidderId)
                .filter(Bidder.class::isInstance)
                .map(Bidder.class::cast);
    }

    /**
     * Retrieves a mandatory Bidder by ID or throws BidderNotFoundException.
     */
    public synchronized Bidder getBidderOrThrow(int bidderId) {
        return findBidderById(bidderId)
                .orElseThrow(() -> new com.auction.exception.BidderNotFoundException(bidderId));
    }

    /**
     * Finds a Seller by ID using Optional.filter + map.
     */
    public synchronized Optional<Seller> findSellerById(int sellerId) {
        return findById(sellerId)
                .filter(Seller.class::isInstance)
                .map(Seller.class::cast);
    }

    /**
     * Retrieves a mandatory Seller by ID or throws SellerNotFoundException.
     */
    public synchronized Seller getSellerOrThrow(int sellerId) {
        return findSellerById(sellerId)
                .orElseThrow(() -> new com.auction.exception.SellerNotFoundException(sellerId));
    }

    /**
     * Finds a user by username returning Optional<User> instead of null.
     */
    public synchronized Optional<User> findByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        String normalized = username.trim().toLowerCase();
        return registeredUsers.stream()
                .filter(u -> u.getUsername() != null && u.getUsername().equalsIgnoreCase(normalized))
                .findFirst();
    }

    /**
     * Day 13/14: Filters registered users using a reusable Predicate over a Stream.
     */
    public synchronized List<User> findUsers(Predicate<User> criteria) {
        if (criteria == null) {
            return List.of();
        }
        return registeredUsers.stream()
                .filter(criteria)
                .toList();
    }

    /**
     * Day 13/14: Applies a Consumer action to every user matching a Predicate.
     */
    public synchronized void processUsers(Predicate<User> criteria, Consumer<User> action) {
        if (criteria == null || action == null) {
            return;
        }
        registeredUsers.stream()
                .filter(criteria)
                .forEach(action);
    }

    /**
     * Day 13: Provides a Supplier for creating default guest users on demand.
     */
    public Supplier<User> getDefaultGuestSupplier() {
        return User::new;
    }
}

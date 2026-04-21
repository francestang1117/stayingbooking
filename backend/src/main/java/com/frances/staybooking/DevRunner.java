package com.frances.staybooking;

import com.frances.staybooking.model.BookingEntity;
import com.frances.staybooking.model.ListingEntity;
import com.frances.staybooking.model.UserEntity;
import com.frances.staybooking.model.UserRole;
import com.frances.staybooking.repository.BookingRepository;
import com.frances.staybooking.repository.ListingRepository;
import com.frances.staybooking.repository.UserRepository;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Seeds sample data for local development only.
 * Activated by: spring.profiles.active=dev
 * Never runs in production (profile = "prod") or test environments.
 */
@Component
@Profile("dev")
public class DevRunner implements ApplicationRunner {

    static private final Logger logger = LoggerFactory.getLogger(DevRunner.class);

    private final BookingRepository bookingRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public DevRunner(BookingRepository bookingRepository, ListingRepository listingRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.bookingRepository = bookingRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (userRepository.existsByUsername("rich_the_landlord")) {
            logger.info("Sample data already seeded, skipping.");
            return;
        }

        generateSampleData();
        logSampleQueries();

        UserEntity user = userRepository.findByUsername("rich_the_landlord");
        logger.info(user.toString());

        boolean exists = userRepository.existsByUsername("eddy");
        logger.info("User eddy exists? " + exists);

        List<ListingEntity> johnListings = listingRepository.findAllByHostId(1L);
        logger.info("Host rich_the_landlord has the following listings: " + johnListings);

        List<ListingEntity> availableListings = listingRepository.searchListings(
                37.55093541777099,
                -122.32841093538015,
                100000,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                2
        );
        logger.info("Available listings: " + availableListings.stream().map(
                entity -> entity.getId() + " " + entity.getName()
        ).toList());

        List<BookingEntity> guestBookings = bookingRepository.findAllByGuestId(4L);
        logger.info("Guest lively_wanderlust has the following bookings: " + guestBookings);

        List<BookingEntity> listingBookings = bookingRepository.findAllByListingId(1L);
        logger.info("Listing 1 has the following bookings: " + listingBookings);

        List<BookingEntity> overlappedBookings = bookingRepository.findOverlappedBookings(1L, LocalDate.now().plusDays(5), LocalDate.now().plusDays(10));

        logger.info("Listing 1 Overlapped listings: " + overlappedBookings);

        boolean hasUpcomingBookings = bookingRepository.existsByListingIdAndCheckOutDateAfter(1L, LocalDate.now());
        logger.info("Listing 1 Has upcoming listings: " + hasUpcomingBookings);

    }

    private void generateSampleData() {
        // Passwords are encoded — never store plaintext in source code
        userRepository.saveAll(List.of(
                new UserEntity(null, "rich_the_landlord", passwordEncoder.encode("YT61cW"), UserRole.ROLE_HOST),
                new UserEntity(null, "starry_nights", passwordEncoder.encode("sa4NiK"), UserRole.ROLE_HOST),
                new UserEntity(null, "eternal_optimist", passwordEncoder.encode("akKKN6"), UserRole.ROLE_HOST),
                new UserEntity(null, "lively_wanderlust", passwordEncoder.encode("1z3dUW"), UserRole.ROLE_GUEST),
                new UserEntity(null, "cool_coder_dude", passwordEncoder.encode("0k/N1i"), UserRole.ROLE_GUEST),
                new UserEntity(null, "thunderstorm_rider", passwordEncoder.encode("C5AB0."), UserRole.ROLE_GUEST),
                new UserEntity(null, "victorious_soul", passwordEncoder.encode("UhjaYO"), UserRole.ROLE_GUEST),
                new UserEntity(null, "music_maniac", passwordEncoder.encode("BrSZo."), UserRole.ROLE_GUEST),
                new UserEntity(null, "rainbow_skies", passwordEncoder.encode("P4fTkW"), UserRole.ROLE_GUEST),
                new UserEntity(null, "moonlight_dancer", passwordEncoder.encode("64zzLG"), UserRole.ROLE_GUEST),
                new UserEntity(null, "melody_walker", passwordEncoder.encode("K7P/Oe"), UserRole.ROLE_GUEST),
                new UserEntity(null, "cosmic_traveler", passwordEncoder.encode("jFG/qm"), UserRole.ROLE_GUEST),
                new UserEntity(null, "eternal_dreamer", passwordEncoder.encode("4itNFi"), UserRole.ROLE_GUEST)
        ));

        GeometryFactory geometryFactory = new GeometryFactory();
        listingRepository.saveAll(List.of(
                new ListingEntity(
                        null,
                        1L,
                        "Tree House (Golden Gate Bridge)",
                        "123 Happy Tree St",
                        "Escape to a cozy tree house nestled in nature",
                        2,
                        List.of("https://loremflickr.com/400/300/house,room?random=1", "https://loremflickr.com/400/300/house,room?random=2"),
                        geometryFactory.createPoint(new Coordinate(-122.4787, 37.8199))
                ),
                new ListingEntity(
                        null,
                        1L,
                        "Luxurious Mansion (Sonoma Plaza)",
                        "567 Opulent Estate Ave",
                        "Indulge in the ultimate luxury in this magnificent mansion",
                        10,
                        List.of("https://loremflickr.com/400/300/house,room?random=3", "https://loremflickr.com/400/300/house,room?random=4", "https://loremflickr.com/400/300/house,room?random=5"),
                        geometryFactory.createPoint(new Coordinate(-122.4584, 38.2921))
                ),
                new ListingEntity(
                        null,
                        1L,
                        "Luxurious Mansion (Sonoma Plaza)",
                        "567 Opulent Estate Ave",
                        "Indulge in the ultimate luxury in this magnificent mansion",
                        10,
                        List.of("https://loremflickr.com/400/300/house,room?random=6", "https://loremflickr.com/400/300/house,room?random=7", "https://loremflickr.com/400/300/house,room?random=8"),
                        geometryFactory.createPoint(new Coordinate(-122.4584, 38.2921))
                ),
                new ListingEntity(
                        null,
                        2L,
                        "Charming Cottage (Union Square)",
                        "789 Serene Lane",
                        "Experience rustic charm in this delightful cottage",
                        4,
                        List.of("https://loremflickr.com/400/300/house,room?random=9"),
                        geometryFactory.createPoint(new Coordinate(-122.4075, 37.7881))
                ),
                new ListingEntity(
                        null,
                        2L,
                        "Beachfront Villa (Santa Clara Convention Center)",
                        "456 Seaside Blvd",
                        "Enjoy breathtaking ocean views in this stunning beachfront villa",
                        6,
                        List.of("https://loremflickr.com/400/300/house,room?random=10", "https://loremflickr.com/400/300/house,room?random=11"),
                        geometryFactory.createPoint(new Coordinate(-121.9978, 37.3538))
                ),
                new ListingEntity(
                        null,
                        2L,
                        "Modern Apartment (Santana Row)",
                        "321 Urban Street",
                        "Stay in a sleek and stylish apartment in the heart of the city",
                        2,
                        List.of("https://loremflickr.com/400/300/house,room?random=12", "https://loremflickr.com/400/300/house,room?random=13"),
                        geometryFactory.createPoint(new Coordinate(-121.9481, 37.3205))
                ),
                new ListingEntity(
                        null,
                        3L,
                        "Mountain Retreat (Napa Valley Vineyards)",
                        "987 Tranquil Trail",
                        "Escape to a peaceful mountain retreat surrounded by nature",
                        8,
                        List.of("https://loremflickr.com/400/300/house,room?random=14", "https://loremflickr.com/400/300/house,room?random=15"),
                        geometryFactory.createPoint(new Coordinate(-122.2869, 38.2975))
                )
        ));

        LocalDate today = LocalDate.now();
        bookingRepository.saveAll(List.of(
                new BookingEntity(null, 4L, 1L, today.minusDays(20), today.minusDays(10)),
                new BookingEntity(null, 4L, 2L, today.plusDays(1), today.plusDays(5)),
                new BookingEntity(null, 5L, 1L, today.plusDays(5), today.plusDays(10)),
                new BookingEntity(null, 6L, 1L, today.plusDays(12), today.plusDays(16)),
                new BookingEntity(null, 7L, 1L, today.plusDays(16), today.plusDays(22)),
                new BookingEntity(null, 8L, 3L, today.plusDays(4), today.plusDays(7)),
                new BookingEntity(null, 9L, 4L, today.plusDays(2), today.plusDays(40))
        ));

        logger.info("Sample data seeded successfully.");
    }

    private void logSampleQueries() {
        UserEntity user = userRepository.findByUsername("rich_the_landlord");
        logger.info("Loaded user: {}", user);

        logger.info("User 'eddy' exists? {}", userRepository.existsByUsername("eddy"));

        listingRepository.findAllByHostId(1L)
                .forEach(l -> logger.info("Host 1 listing: {} - {}", l.getId(), l.getName()));

        listingRepository.searchListings(
                37.55093541777099, -122.32841093538015, 100000,
                LocalDate.now().plusDays(5), LocalDate.now().plusDays(10), 2
        ).forEach(l -> logger.info("Available listing: {} - {}", l.getId(), l.getName()));

        bookingRepository.findAllByGuestId(4L)
                .forEach(b -> logger.info("Guest 4 booking: {}", b.getId()));

        logger.info("Listing 1 has upcoming bookings: {}",
                bookingRepository.existsByListingIdAndCheckOutDateAfter(1L, LocalDate.now()));
    }
}

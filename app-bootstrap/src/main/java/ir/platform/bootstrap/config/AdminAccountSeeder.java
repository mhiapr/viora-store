package ir.platform.bootstrap.config;

import ir.platform.iam.domain.model.Role;
import ir.platform.iam.domain.model.User;
import ir.platform.iam.domain.model.UserStatus;
import ir.platform.iam.domain.model.UserType;
import ir.platform.iam.infrastructure.persistence.RoleJpaRepository;
import ir.platform.iam.infrastructure.persistence.UserJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminAccountSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountSeeder.class);
    private static final String ADMIN_ROLE_CODE = "ADMIN";

    private final UserJpaRepository users;
    private final RoleJpaRepository roles;
    private final PasswordEncoder passwordEncoder;

    public AdminAccountSeeder(UserJpaRepository users, RoleJpaRepository roles, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String phone = System.getenv("ADMIN_PHONE");
        String password = System.getenv("ADMIN_PASSWORD");
        if (isBlank(phone) || isBlank(password)) {
            log.info("Admin seeding skipped: ADMIN_PHONE and ADMIN_PASSWORD are not set");
            return;
        }
        Role adminRole = roles.findByCode(ADMIN_ROLE_CODE).orElseGet(() -> {
            Role role = new Role();
            role.setCode(ADMIN_ROLE_CODE);
            role.setName("Administrator");
            role.setDescription("Platform administrator");
            return roles.save(role);
        });
        User user = users.findByPhoneNumber(phone).orElseGet(() -> {
            User created = new User();
            created.setPhoneNumber(phone);
            created.setUserType(UserType.B2C);
            created.setStatus(UserStatus.ACTIVE);
            return created;
        });
        user.setPasswordHash(passwordEncoder.encode(password));
        user.getRoles().add(adminRole);
        users.save(user);
        log.info("Admin account ready for phone {}", phone);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

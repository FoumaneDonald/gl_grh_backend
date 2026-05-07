package com.tericcabrel.authapi.bootstrap;

import com.tericcabrel.authapi.role.entity.Role;
import com.tericcabrel.authapi.role.entity.RoleEnum;
import com.tericcabrel.authapi.role.repository.RoleRepository;
import com.tericcabrel.authapi.user.entity.User;
import com.tericcabrel.authapi.user.repository.UserRepository;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
@Order(1)
public class AdminSeeder implements ApplicationListener<ContextRefreshedEvent> {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        seedRoles();
        seedDefaultAccounts();
    }

    private void seedRoles() {
        if (roleRepository.count() > 0) {
            return;
        }

        Map<RoleEnum, String> roleDescriptionMap = Map.of(
                RoleEnum.SUPER_ADMIN, "Super Administrator role",
                RoleEnum.ADMIN, "Administrator role",
                RoleEnum.DG, "General Director role",
                RoleEnum.RH_MANAGER, "Human Resources Manager role",
                RoleEnum.RH_ASSITANT, "Human Resources Assistant role",
                RoleEnum.CHEF_SERVICE, "Service Manager role",
                RoleEnum.COMPTABLE, "Accountant role",
                RoleEnum.EMPLOYE, "Default employee role"
        );

        roleDescriptionMap.forEach((roleEnum, description) -> {
            if (roleRepository.findByName(roleEnum).isEmpty()) {
                Role role = new Role()
                        .setName(roleEnum)
                        .setDescription(description);

                roleRepository.save(role);
            }
        });
    }

    private void seedDefaultAccounts() {
        Map<String, RoleEnum> defaultAccounts = new HashMap<>();
        defaultAccounts.put("super.admin@email.com", RoleEnum.SUPER_ADMIN);
        defaultAccounts.put("admin@email.com", RoleEnum.ADMIN);
        defaultAccounts.put("dg@email.com", RoleEnum.DG);
        defaultAccounts.put("rh.manager@email.com", RoleEnum.RH_MANAGER);
        defaultAccounts.put("employe@email.com", RoleEnum.EMPLOYE);

        defaultAccounts.forEach((email, roleEnum) -> {
            if (userRepository.findByEmail(email).isPresent()) {
                return;
            }

            Optional<Role> roleOptional = roleRepository.findByName(roleEnum);
            if (roleOptional.isEmpty()) {
                return;
            }

            User user = new User()
                    .setFullName(roleEnum.name().toLowerCase().replace('_', ' '))
                    .setEmail(email)
                    .setPassword(passwordEncoder.encode("123456"))
                    .setRole(roleOptional.get());

            userRepository.save(user);
        });
    }
}

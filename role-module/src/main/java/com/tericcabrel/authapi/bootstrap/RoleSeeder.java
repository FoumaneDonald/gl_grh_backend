package com.tericcabrel.authapi.bootstrap;

import com.tericcabrel.authapi.role.entity.Role;
import com.tericcabrel.authapi.role.entity.RoleEnum;
import com.tericcabrel.authapi.role.repository.RoleRepository;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Order(0)
public class RoleSeeder implements ApplicationListener<ContextRefreshedEvent> {
    private final RoleRepository roleRepository;

    public RoleSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        if (roleRepository.count() > 0) {
            return;
        }

        Map<RoleEnum, String> roleDescriptionMap = Map.of(
                RoleEnum.SUPER_ADMIN, "Super Administrator role",
                RoleEnum.ADMIN, "Administrator role",
                RoleEnum.DG, "General Director role",
                RoleEnum.RH_MANAGER, "Human Resources Manager role",
                RoleEnum.RH_ASSITANT, "Human Resources Assistant role",
                RoleEnum.CHEF_SERVICE, "Chef Service role",
                RoleEnum.COMPTABLE, "Accountant role",
                RoleEnum.EMPLOYE, "Default user role"
        );

        roleDescriptionMap.forEach((roleEnum, description) -> {
            Role role = new Role()
                    .setName(roleEnum)
                    .setDescription(description);

            roleRepository.save(role);
        });
    }
}

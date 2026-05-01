package com.tericcabrel.authapi.bootstrap;

import com.tericcabrel.authapi.role.entity.Role;
import com.tericcabrel.authapi.role.entity.RoleEnum;
import com.tericcabrel.authapi.role.repository.RoleRepository;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RoleSeeder implements ApplicationListener<ContextRefreshedEvent> {
    private final RoleRepository roleRepository;


    public RoleSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        this.loadRoles();
    }

    private void loadRoles() {
        RoleEnum[] roleNames = new RoleEnum[] { RoleEnum.SUPER_ADMIN, RoleEnum.ADMIN, RoleEnum.DG, RoleEnum.RH_MANAGER, RoleEnum.RH_ASSITANT, RoleEnum.CHEF_SERVICE, RoleEnum.COMPTABLE, RoleEnum.EMPLOYE, };
        Map<RoleEnum, String> roleDescriptionMap = Map.of(
            RoleEnum.SUPER_ADMIN, "Super Administrator role",
            RoleEnum.ADMIN, "Administrator role",
            RoleEnum.DG, "General Director role",
            RoleEnum.RH_MANAGER, "Human Ressources role",
            RoleEnum.RH_ASSITANT, "Assistant Human Ressources role",
            RoleEnum.CHEF_SERVICE, "Chef Service role",
            RoleEnum.COMPTABLE, "Accountant role",
            RoleEnum.EMPLOYE, "Default user role"
        );

        Arrays.stream(roleNames).forEach((roleName) -> {
            Optional<Role> optionalRole = roleRepository.findByName(roleName);

            optionalRole.ifPresentOrElse(System.out::println, () -> {
                Role roleToCreate = new Role();

                roleToCreate.setName(roleName)
                        .setDescription(roleDescriptionMap.get(roleName));

                roleRepository.save(roleToCreate);
            });
        });
    }
}

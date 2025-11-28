package br.com.aweb.sistema_vendas.config;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.aweb.sistema_vendas.model.Role;
import br.com.aweb.sistema_vendas.model.User;
import br.com.aweb.sistema_vendas.repository.UserRepository;
import br.com.aweb.sistema_vendas.repository.RoleRepository;

@Configuration
public class DatabaseSeeder {

    @Bean
    CommandLineRunner databaseInitializer(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            System.out.println("=== EXECUTANDO SEEDER ===");

            Role adminRole = roleRepository.findByNome(Role.RoleName.ADMIN)
                .orElseGet(() -> {
                    System.out.println("Registrando role ADMIN no sistema");
                    Role role = new Role();
                    role.setNome(Role.RoleName.ADMIN);
                    return roleRepository.save(role);
                });

            roleRepository.findByNome(Role.RoleName.USER)
                .orElseGet(() -> {
                    System.out.println("Registrando role USER no sistema");
                    Role role = new Role();
                    role.setNome(Role.RoleName.USER);
                    return roleRepository.save(role);
                });

            if (!userRepository.findByUsername("admin").isPresent()) {
                System.out.println("Criando usuário administrador");
                
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setPassword(passwordEncoder.encode("admin")); 
                adminUser.setRoles(Set.of(adminRole));
                
                User savedUser = userRepository.save(adminUser);
                System.out.println("Administrador criado com sucesso!");
                System.out.println("   Login: " + savedUser.getUsername());
                System.out.println("   Senha: admin123 (criptografada)");
                System.out.println("   Permissões: " + savedUser.getRoles().size());
            } else {
                System.out.println("Usuário administrador já está cadastrado");
            }

            System.out.println("=== DATABASE SEEDER CONCLUÍDO ===");
        };
    }
}
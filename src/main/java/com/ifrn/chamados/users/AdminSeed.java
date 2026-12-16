package com.ifrn.chamados.users;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ifrn.chamados.auth.AccountDetailsService;
import com.ifrn.chamados.auth.Passwords;
import com.ifrn.chamados.common.enums.UserType;

@Component
@Profile("!legacy-requester")
public class AdminSeed implements ApplicationRunner {
    private final UsersRepository usersRepository;
    private final Passwords passwords;
    private final String email;
    private final String password;

    public AdminSeed(UsersRepository usersRepository, Passwords passwords,
            @Value("${ADMIN_SEED_EMAIL:admin@chamados.local}") String email,
            @Value("${ADMIN_SEED_PASSWORD:}") String password) {
        this.usersRepository = usersRepository;
        this.passwords = passwords;
        this.email = AccountDetailsService.normalizeEmail(email);
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank()) {
            throw new IllegalStateException("ADMIN_SEED_EMAIL deve ser preenchido.");
        }
        if (usersRepository.findByEmail(email).isEmpty()) {
            if (password.isBlank()) {
                throw new IllegalStateException("Defina ADMIN_SEED_PASSWORD para criar o administrador inicial.");
            }
            usersRepository.insertAdminIfMissing(email, passwords.hash(password));
        }
        usersRepository.findByEmail(email)
                .filter(user -> user.getUserType() == UserType.ADMIN && user.isEnabled())
                .orElseThrow(() -> new IllegalStateException("ADMIN_SEED_EMAIL precisa identificar um ADMIN ativo."));
    }
}

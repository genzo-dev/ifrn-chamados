package com.ifrn.chamados.users;

import java.io.Console;
import java.util.Arrays;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ifrn.chamados.auth.AccountDetailsService;
import com.ifrn.chamados.auth.Passwords;
import com.ifrn.chamados.common.enums.UserType;

import lombok.RequiredArgsConstructor;

@Component
@Profile("legacy-requester")
@RequiredArgsConstructor
public class LegacyRequesterProvision implements ApplicationRunner {
    private final UsersRepository usersRepository;
    private final Passwords passwords;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<String> emails = args.getOptionValues("provision-legacy-requester");
        if (emails == null || emails.size() != 1 || emails.getFirst().isBlank()) {
            throw new IllegalArgumentException("Informe --provision-legacy-requester=email.");
        }
        Console terminal = System.console();
        if (terminal == null) {
            throw new IllegalStateException("Execute o provisionamento em um terminal interativo.");
        }

        String email = AccountDetailsService.normalizeEmail(emails.getFirst());
        char[] password = terminal.readPassword("Senha inicial para %s: ", email);
        if (password == null) {
            throw new IllegalStateException("Nenhuma senha foi informada.");
        }
        try {
            String hash = passwords.hash(new String(password));
            if (usersRepository.provisionLegacyRequester(email, hash, UserType.SOLICITANTE) != 1) {
                throw new IllegalStateException("O e-mail precisa identificar um solicitante ativo sem senha.");
            }
            terminal.printf("Senha inicial cadastrada para %s.%n", email);
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}

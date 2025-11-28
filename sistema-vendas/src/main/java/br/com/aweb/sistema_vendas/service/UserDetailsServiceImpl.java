package br.com.aweb.sistema_vendas.service;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import br.com.aweb.sistema_vendas.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Carregando detalhes do usuário: {}", username);
        
        var usuario = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("Usuário não localizado: {}", username);
                    return new UsernameNotFoundException("Credenciais inválidas");
                });

        log.debug("Usuário localizado: {} com {} permissões", 
                 usuario.getUsername(), usuario.getRoles().size());

        var permissoes = usuario.getRoles().stream()
                .map(funcao -> {
                    String permissao = funcao.getAuthority();
                    log.trace("Atribuindo permissão: {}", permissao);
                    return new SimpleGrantedAuthority(permissao);
                })
                .collect(Collectors.toList());

        return new org.springframework.security.core.userdetails.User(
                usuario.getUsername(),
                usuario.getPassword(),
                permissoes
        );
    }
}
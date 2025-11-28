package br.com.aweb.sistema_vendas.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

import br.com.aweb.sistema_vendas.model.Cliente;
import br.com.aweb.sistema_vendas.service.ClienteService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping
    public ModelAndView listarClientes() {
        return new ModelAndView("cliente/list", Map.of("clientes", clienteService.listarTodos()));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping("/novo")
    public ModelAndView novoCliente() {
        return new ModelAndView("cliente/form", Map.of("cliente", new Cliente()));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @PostMapping("/novo")
    public String salvarCliente(@Valid Cliente cliente, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "cliente/form";
        }

        try {
            clienteService.salvar(cliente);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("email", "error.cliente", ex.getMessage());
            bindingResult.rejectValue("cpf", "error.cliente", ex.getMessage());
            return "cliente/form";
        }

        return "redirect:/clientes";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/editar/{id}")
    public ModelAndView editarCliente(@PathVariable Long id) {
        var cliente = clienteService.buscarPorId(id);
        if (cliente.isPresent()) {
            return new ModelAndView("cliente/form", Map.of("cliente", cliente.get()));
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/editar/{id}")
    public String atualizarCliente(@Valid Cliente cliente, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "cliente/form";
        }

        try {
            clienteService.atualizar(cliente.getId(), cliente);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("email", "error.cliente", ex.getMessage());
            bindingResult.rejectValue("cpf", "error.cliente", ex.getMessage());
            return "cliente/form";
        }

        return "redirect:/clientes";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/excluir/{id}")
    public ModelAndView confirmarExclusao(@PathVariable Long id) {
        var cliente = clienteService.buscarPorId(id);
        if (cliente.isPresent()) {
            return new ModelAndView("cliente/delete", Map.of("cliente", cliente.get()));
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/excluir/{id}")
    public String excluirCliente(Cliente cliente) {
        clienteService.excluir(cliente.getId());
        return "redirect:/clientes";
    }
}
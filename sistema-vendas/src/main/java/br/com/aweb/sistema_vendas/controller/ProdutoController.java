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

import br.com.aweb.sistema_vendas.model.Produto;
import br.com.aweb.sistema_vendas.service.ProdutoService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping
    public ModelAndView listarProdutos() {
        return new ModelAndView("produto/list", Map.of("produtos", produtoService.listarTodos()));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping("/novo")
    public ModelAndView novoProduto() {
        return new ModelAndView("produto/form", Map.of("produto", new Produto()));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @PostMapping("/novo")
    public String salvarProduto(@Valid Produto produto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "produto/form";
        }
        produtoService.salvar(produto);
        return "redirect:/produtos";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/editar/{id}")
    public ModelAndView editarProduto(@PathVariable Long id) {
        var produto = produtoService.buscarPorId(id);
        if (produto.isPresent()) {
            return new ModelAndView("produto/form", Map.of("produto", produto.get()));
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/editar/{id}")
    public String atualizarProduto(@Valid Produto produto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "produto/form";
        }
        produtoService.atualizar(produto.getId(), produto);
        return "redirect:/produtos";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/excluir/{id}")
    public ModelAndView confirmarExclusao(@PathVariable Long id) {
        var produto = produtoService.buscarPorId(id);
        if (produto.isPresent()) {
            return new ModelAndView("produto/delete", Map.of("produto", produto.get()));
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/excluir/{id}")
    public String excluirProduto(Produto produto) {
        produtoService.excluir(produto.getId());
        return "redirect:/produtos";
    }
}
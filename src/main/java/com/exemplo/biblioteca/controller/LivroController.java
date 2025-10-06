package com.exemplo.biblioteca.controller;

import com.exemplo.biblioteca.model.Livro;
import com.exemplo.biblioteca.repository.LivroRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository livroRepo;

    public LivroController(LivroRepository livroRepo) {
        this.livroRepo = livroRepo;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("livros", livroRepo.findAll());
        return "livros-list";
    }

    @GetMapping("/disponiveis")
    public String listarDisponiveis(Model model) {
        model.addAttribute("livros", livroRepo.findByStatus(Livro.Status.DISPONIVEL));
        return "livros-list";
    }

    @GetMapping("/novo")
    public String novoForm(Model model) {
        model.addAttribute("livro", new Livro());
        return "livros-form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("livro") Livro livro, BindingResult result) {
        if (result.hasErrors()) return "livros-form";
        livroRepo.save(livro); // status padrão = DISPONIVEL
        return "redirect:/livros";
    }

    @GetMapping("/{id}/editar")
    public String editarForm(@PathVariable Long id, Model model) {
        var livro = livroRepo.findById(id).orElseThrow();
        model.addAttribute("livro", livro);
        return "livros-form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("livro") Livro livro, BindingResult result) {
        if (result.hasErrors()) return "livros-form";
        livro.setId(id);
        livroRepo.save(livro);
        return "redirect:/livros";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id) {
        livroRepo.deleteById(id);
        return "redirect:/livros";
    }
}

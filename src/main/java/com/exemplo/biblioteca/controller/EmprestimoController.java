package com.exemplo.biblioteca.controller;

import com.exemplo.biblioteca.model.Emprestimo;
import com.exemplo.biblioteca.model.Livro;
import com.exemplo.biblioteca.repository.EmprestimoRepository;
import com.exemplo.biblioteca.repository.LivroRepository;
import com.exemplo.biblioteca.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoRepository emprestimoRepo;
    private final LivroRepository livroRepo;
    private final UsuarioRepository usuarioRepo;

    public EmprestimoController(EmprestimoRepository emprestimoRepo, LivroRepository livroRepo, UsuarioRepository usuarioRepo) {
        this.emprestimoRepo = emprestimoRepo;
        this.livroRepo = livroRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @GetMapping
    public String listarAtivos(Model model) {
        model.addAttribute("emprestimos", emprestimoRepo.findByDataDevolucaoIsNull());
        return "emprestimos-list";
    }

    @GetMapping("/novo")
    public String novoForm(Model model) {
        model.addAttribute("emprestimo", new Emprestimo());
        model.addAttribute("livros", livroRepo.findByStatus(Livro.Status.DISPONIVEL));
        model.addAttribute("usuarios", usuarioRepo.findAll());
        model.addAttribute("hoje", LocalDate.now());
        return "emprestimos-form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("emprestimo") Emprestimo emprestimo, BindingResult result, Model model) {

        // Validação: data prevista > retirada
        if (emprestimo.getDataRetirada() != null && emprestimo.getDataPrevistaDevolucao() != null) {
            if (!emprestimo.getDataPrevistaDevolucao().isAfter(emprestimo.getDataRetirada())) {
                result.rejectValue("dataPrevistaDevolucao", "invalid.date", "Data prevista deve ser após a retirada.");
            }
        }

        // Livro precisa estar disponível
        if (emprestimo.getLivro() != null) {
            var livroSel = livroRepo.findById(emprestimo.getLivro().getId()).orElse(null);
            if (livroSel == null || livroSel.getStatus() != Livro.Status.DISPONIVEL) {
                result.rejectValue("livro", "invalid.book", "Selecione um livro disponível.");
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("livros", livroRepo.findByStatus(Livro.Status.DISPONIVEL));
            model.addAttribute("usuarios", usuarioRepo.findAll());
            model.addAttribute("hoje", LocalDate.now());
            return "emprestimos-form";
        }

        // Atualiza status do livro para EMPRESTADO
        var livro = livroRepo.findById(emprestimo.getLivro().getId()).orElseThrow();
        livro.setStatus(Livro.Status.EMPRESTADO);
        livroRepo.save(livro);

        emprestimo.setDataDevolucao(null);
        emprestimoRepo.save(emprestimo);
        return "redirect:/emprestimos";
    }

    @PostMapping("/{id}/devolver")
    public String devolver(@PathVariable Long id) {
        var emp = emprestimoRepo.findById(id).orElseThrow();
        if (emp.getDataDevolucao() == null) {
            emp.setDataDevolucao(LocalDate.now());
            emprestimoRepo.save(emp);

            var livro = emp.getLivro();
            livro.setStatus(Livro.Status.DISPONIVEL);
            livroRepo.save(livro);
        }
        return "redirect:/emprestimos";
    }
}

package com.aipo.bookstoremanager.controller;

import com.aipo.bookstoremanager.service.BookService;
import com.aipo.bookstoremanager.service.BusinessException;
import com.aipo.bookstoremanager.viewmodel.BookForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/books")
public class AdminBookController {

    private final BookService bookService;

    public AdminBookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("books", bookService.getAllForAdmin());
        return "admin/books";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("bookForm", new BookForm());
        model.addAttribute("bookId", null);
        return "admin/book-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("bookForm", bookService.getForm(id));
        model.addAttribute("bookId", id);
        return "admin/book-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(name = "id", required = false) Long id,
                       @RequestParam(name = "coverImage", required = false) MultipartFile coverImage,
                       @Valid @ModelAttribute BookForm bookForm,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("bookId", id);
            return "admin/book-form";
        }
        try {
            Long savedId = bookService.save(id, bookForm, coverImage);
            redirectAttributes.addFlashAttribute("success", "Da luu thong tin sach.");
            return "redirect:/admin/books/" + savedId + "/edit";
        } catch (BusinessException exception) {
            bindingResult.reject("book", exception.getMessage());
            model.addAttribute("bookId", id);
            return "admin/book-form";
        }
    }
}

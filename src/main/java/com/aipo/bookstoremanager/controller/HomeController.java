package com.aipo.bookstoremanager.controller;

import com.aipo.bookstoremanager.service.BookService;
import com.aipo.bookstoremanager.viewmodel.BookViewModel;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final BookService bookService;

    public HomeController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/")
    public String home(@RequestParam(name = "keyword", defaultValue = "") String keyword,
                       @RequestParam(name = "category", defaultValue = "") String category,
                       @RequestParam(name = "page", defaultValue = "0") int page,
                       Model model) {
        Page<BookViewModel> books = bookService.search(keyword, category, page, 12);
        model.addAttribute("books", books);
        model.addAttribute("categories", bookService.categories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        return "home";
    }

    @GetMapping("/books/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("book", bookService.getActiveBook(id));
        return "book-detail";
    }
}

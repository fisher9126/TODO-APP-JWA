package re.todoapp.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import re.todoapp.model.Todo;
import re.todoapp.repository.TodoRepository;

@Controller
public class TodoController {

    @Autowired
    private TodoRepository repo;
    @PostMapping("/add")
    public String add(
            @Valid @ModelAttribute("todo") Todo todo,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("todos", repo.findAll());
            return "todo-list";
        }

        if (todo.getStatus() == null) {
            todo.setStatus("PENDING");
        }

        repo.save(todo);
        return "redirect:/";
    }


    @GetMapping("/edit/{id}")
    public String showUpdateForm(@PathVariable Long id, Model model) {

        Todo todo = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID không tồn tại: " + id));

        model.addAttribute("todo", todo);
        return "todo-edit";
    }


    @PostMapping("/update")
    public String update(
            @Valid @ModelAttribute("todo") Todo todo,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return "todo-edit";
        }

        repo.save(todo);

        return "redirect:/";
    }


    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {

        if (!repo.existsById(id)) {
            throw new IllegalArgumentException("ID không tồn tại: " + id);
        }

        repo.deleteById(id);

        ra.addFlashAttribute("message", "Xóa thành công!");
        return "redirect:/";
    }

    @GetMapping("/welcome")
    public String welcome() {
        return "welcome";
    }


    @PostMapping("/save-name")
    public String saveName(@RequestParam String name,
                           HttpSession session) {

        if (name == null || name.trim().isEmpty()) {
            return "welcome";
        }

        session.setAttribute("ownerName", name);

        return "redirect:/";
    }
    @GetMapping("/")
    public String list(Model model,
                       HttpSession session) {

        String ownerName = (String) session.getAttribute("ownerName");

        if (ownerName == null) {
            return "redirect:/welcome";
        }

        model.addAttribute("ownerName", ownerName);
        model.addAttribute("todos", repo.findAll());
        model.addAttribute("todo", new Todo());

        return "todo-list";
    }
}
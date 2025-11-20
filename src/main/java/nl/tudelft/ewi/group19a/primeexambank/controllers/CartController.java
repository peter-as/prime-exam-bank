package nl.tudelft.ewi.group19a.primeexambank.controllers;

import jakarta.servlet.http.HttpSession;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionCart;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class CartController {
    QuestionService questionService;

    public CartController(QuestionService questionService) {
        this.questionService = questionService;
    }


    /**
     * Minimizes or maximizes the cart for the active session
     *
     * @param session - The active session
     * @param minimized - False/True to minimize or maximize the cart
     * @return  - OK when completed
     */
    @PostMapping("/minimizeCart")
    public ResponseEntity<?> minimizeCart(HttpSession session, @RequestParam boolean minimized) {
        QuestionCart cart = (QuestionCart) session.getAttribute("questionCart");
        if (cart == null) {
            return new ResponseEntity<>("No cart found", HttpStatus.BAD_REQUEST);
        }
        cart.setMinimized(minimized);
        session.setAttribute("questionCart", cart);
        return ResponseEntity.ok().build();
    }
    /**
     * GET endpoint for the question cart fragment - used inside an exam

     * @param model - Used to pass attributes to the view
     * @param session - Current session
     *
     * @return - The question cart HTML fragment
     */
    @GetMapping("/questionCart")
    public String getQuestionCart(Model model, HttpSession session, @RequestParam boolean inExam) {
        QuestionCart cart = (QuestionCart) session.getAttribute("questionCart");
        model.addAttribute("questionCart", cart);
        if (inExam) {
            model.addAttribute("currentExam", true);
        }
        return "fragments/questionCart :: questionCart";
    }

    /**
     * POST endpoint for disabling the question cart
     *
     * @param session - Current session
     * @return OK when completed
     */
    @PostMapping("/disableCart")
    public ResponseEntity<?> disableCart(HttpSession session) {
        session.removeAttribute("questionCart");
        return ResponseEntity.ok().build();
    }


    /**
     * POST endpoint used to add question to a cart

     * @param questionId - Question ID to add to cart
     * @param session - Current session
     *
     * @return - BadRequest if question doesn't exist, or question cart doesn't exist, OK if added correctly
     */
    @PostMapping("/addToCart")
    @ResponseBody
    public ResponseEntity<String> addToCart(@RequestParam Integer questionId, HttpSession session) {
        QuestionCart qc = (QuestionCart) session.getAttribute("questionCart");
        if (qc == null) {
            return ResponseEntity.badRequest().body("QuestionCart not found");
        }

        Question question = questionService.findQuestionById(questionId);
        if (question == null) {
            return ResponseEntity.badRequest().body("Question not found");
        }

        qc.addQuestion(question);
        session.setAttribute("questionCart", qc);
        return ResponseEntity.ok("Added the question to the cart");
    }

    /**
     * DELETE endpoint used to delete question to a cart

     * @param questionId - Question ID to delete from cart
     * @param session - Current session
     *
     * @return - BadRequest if question doesn't exist, or question cart doesn't exist, OK if removed correctly
     */
    @DeleteMapping("/removeFromCart")
    @ResponseBody
    public ResponseEntity<String> removeFromCart(@RequestParam Integer questionId, HttpSession session) {
        QuestionCart qc = (QuestionCart) session.getAttribute("questionCart");
        if (qc == null) {
            return ResponseEntity.badRequest().body("QuestionCart not found");
        }

        Question question = qc.removeQuestionById(questionId);
        if (question == null) {
            return ResponseEntity.badRequest().body("Question not found");
        }

        session.setAttribute("questionCart", qc);
        return ResponseEntity.ok("Removed the question from the cart");
    }

}

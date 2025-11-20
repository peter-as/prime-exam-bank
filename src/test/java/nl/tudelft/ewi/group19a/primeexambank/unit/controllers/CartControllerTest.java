package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;


import jakarta.servlet.http.HttpSession;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionCart;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import nl.tudelft.ewi.group19a.primeexambank.controllers.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class CartControllerTest {

    QuestionService questionService;
    Model model;
    HttpSession session;
    CartController cartController;
    QuestionCart questionCart;
    Question question;

    @BeforeEach
    public void setUp() {
        questionService = Mockito.mock(QuestionService.class);
        session = new MockHttpSession();
        model = new MockModel();
        cartController = new CartController(questionService);
        questionCart = Mockito.mock(QuestionCart.class);
        question = Mockito.mock(Question.class);
    }

    @Test
    void getQuestionCart() {
        assertNull(model.getAttribute("cart"));
        session.setAttribute("questionCart", questionCart);
        assertEquals("fragments/questionCart :: questionCart", cartController.getQuestionCart(model, session, true));
        assertEquals(questionCart, model.getAttribute("questionCart"));
    }


    @Test
    void addToCartNoCart() {
        assertEquals("QuestionCart not found", cartController.addToCart(1, session).getBody());
    }

    @Test
    void addToCartNoQuestion() {
        session.setAttribute("questionCart", questionCart);
        when(questionService.findQuestionById(any(Integer.class))).thenReturn(null);
        assertEquals("Question not found", cartController.addToCart(1, session).getBody());
    }

    @Test
    void addToCartValid() {
        session.setAttribute("questionCart", questionCart);
        when(questionService.findQuestionById(1)).thenReturn(question);
        assertEquals("Added the question to the cart", cartController.addToCart(1, session).getBody());
    }


    @Test
    void removeFromCartNoCart() {
        assertEquals("QuestionCart not found", cartController.removeFromCart(1, session).getBody());
    }

    @Test
    void removeFromCartNoQuestion() {
        session.setAttribute("questionCart", questionCart);
        when(questionCart.removeQuestionById(any(Integer.class))).thenReturn(null);
        assertEquals("Question not found", cartController.removeFromCart(1, session).getBody());
    }

    @Test
    void removeFromCartValid() {
        session.setAttribute("questionCart", questionCart);
        when(questionCart.removeQuestionById(1)).thenReturn(question);
        assertEquals("Removed the question from the cart", cartController.removeFromCart(1, session).getBody());
    }

    @Test
    void disableCartTest() {
        assertNull(session.getAttribute("questionCart"));
        session.setAttribute("questionCart", questionCart);
        cartController.disableCart(session);
        assertNull(session.getAttribute("questionCart"));
    }

    @Test
    void minimizeCartTestBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, cartController.minimizeCart(session, true).getStatusCode());
    }

    @Test
    void minimizeCartTestValid() {
        session.setAttribute("questionCart", questionCart);
        assertEquals(HttpStatus.OK, cartController.minimizeCart(session, true).getStatusCode());
    }





}

package nl.tudelft.ewi.group19a.primeexambank.unit.services;

import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.models.QuestionType;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.repositories.UserRepository;
import nl.tudelft.ewi.group19a.primeexambank.services.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    public void getUserByIdThrowsException() {
        when(userRepository.findById(anyString())).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> userService.getUserById("email@email.com"));
    }

    @Test
    public void getUserByIdReturnsValidUser() throws Exception {
        User user = new User("email@email.com", "First Name", false,
                List.of(), List.of(), List.of());

        when(userRepository.findById(user.getEmail())).thenReturn(Optional.of(user));

        User result = userService.getUserById(user.getEmail());

        assertEquals(user, result);
    }

    @Test
    public void getRecentEditsReturnsCorrectlySortedAndLimitedResults() {
        LocalDateTime time = LocalDateTime.now();
        Question q1 = new Question(time.minusDays(2), time.minusDays(2), "", "", "", "",
                QuestionType.MCQ, null, new ArrayList<>());
        Question q2 = new Question(time.minusDays(1), time.minusDays(1), "", "", "", "",
                QuestionType.MCQ, null, new ArrayList<>());
        Exam exam1 = new Exam(time, time, "Exam 1", new ArrayList<>());

        User user = new User("name@domain.nl", "test", false,
                new ArrayList<>(), List.of(), List.of());
        exam1.setOwner(user);
        q1.setOwner(user);
        q2.setOwner(user);
        List<Object> result = userService.getRecentEdits(user);

        assertEquals(3, result.size());
        assertEquals(exam1, result.get(0));
        assertEquals(q2, result.get(1));
        assertEquals(q1, result.get(2));
    }
}

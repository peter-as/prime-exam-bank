package nl.tudelft.ewi.group19a.primeexambank.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.repositories.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    /**
     * Creates a service to handle user operations
     *
     * @param userRepository the repository to use for user
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getUserById(String id) throws Exception {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new Exception("No User was found for the given ID");
        }
        return user.get();
    }

    /**
     * Gets the last 20 recent edits of the user sorted by edit date
     *
     * @param user the user
     * @return A list of objects (Questions and Exams)
     */
    public List<Object> getRecentEdits(User user) {
        List<Question> questions = user.getQuestions();
        List<Exam> exams = user.getExams();

        List<Object> combined = new ArrayList<>();
        combined.addAll(questions);
        combined.addAll(exams);
        combined.sort((a, b) -> {
            LocalDateTime dateA = a instanceof Question ? ((Question) a).getEditDate() : ((Exam) a).getEditDate();
            LocalDateTime dateB = b instanceof Question ? ((Question) b).getEditDate() : ((Exam) b).getEditDate();
            return dateB.compareTo(dateA);
        });

        return combined.stream().limit(20).toList();
    }

}

package nl.tudelft.ewi.group19a.primeexambank.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.*;
import nl.tudelft.ewi.group19a.primeexambank.specifications.QuestionSpecifications;
import nl.tudelft.ewi.group19a.primeexambank.util.comparator.TagNameComparator;
import nl.tudelft.ewi.group19a.primeexambank.util.comparator.UserNameComparator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class QuestionService {

    private static final Logger logger = LoggerFactory.getLogger(QuestionService.class);

    private final QuestionRepository questionRepository;
    private final CourseService courseService;
    private final RelatedQuestionsRepository relatedQuestionsRepository;
    private final TagService tagService;
    private final UserRepository userRepository;

    public QuestionService(QuestionRepository questionRepository,
                           CourseService courseService,
                           RelatedQuestionsRepository relatedQuestionsRepository,
                           TagService tagService, UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.courseService = courseService;
        this.relatedQuestionsRepository = relatedQuestionsRepository;
        this.tagService = tagService;
        this.userRepository = userRepository;
    }

    public List<Question> findAllQuestions() {
        return questionRepository.findAll();
    }

    /**
     * Finds questions that match the provided criteria, including filters for search term,
     * date range, tags, owner, Rir, difficulty, and whether there are statistics.
     * If the user is not an admin, only questions accessible to the user are included.
     *
     * @param user the user requesting the filtered questions; determines access permissions
     * @param search a search term to filter questions based on keywords or text
     * @param lowerDate the lower bound of the creation date of questions
     * @param upperDate the upper bound of the creation date of questions
     * @param tags an array of tags to filter questions based on their associated tags
     * @param owner the username or ID of the owner to filter questions based on ownership
     * @param lowerRir the lower bound for the Rir filter
     * @param upperRir the upper bound for the Rir filter
     * @param lowerDiff the lower bound for the difficulty score filter
     * @param upperDiff the upper bound for the difficulty score filter
     * @param statisticsOnly a flag to include only questions with specific statistical criteria
     * @return a list of questions that match the specified filters and criteria
     */
    public List<Question> findFilteredQuestions(User user, String search,
                                                Date lowerDate, Date upperDate,
                                                String[] tags, String owner,
                                                Float lowerRir, Float upperRir,
                                                Float lowerDiff, Float upperDiff,
                                                String statisticsOnly) {

        logger.debug("Finding filtered questions for user: {}", user.getEmail());
        logger.debug("Search criteria: search='{}'", search);
        logger.debug("Tag criteria: tags={}", Arrays.toString(tags));
        logger.debug("Date criteria: lowerDate='{}', upperDate='{}'", lowerDate, upperDate);
        logger.debug("Owner criteria: owner='{}'", owner);
        logger.debug("Statistics criteria: withStatisticsOnly='{}'", statisticsOnly);
        logger.debug("Rir criteria: lowerRir='{}', upperRir='{}'", lowerRir, upperRir);
        logger.debug("Diff criteria: lowerDiff='{}', upperDiff='{}'", lowerDiff, upperDiff);

        Specification<Question> spec = Specification.where(null);

        // Get questions from courses that user is in if not admin
        List<Question> accessibleQuestions = null;
        if (!user.isAdmin()) {
            accessibleQuestions = questionRepository.findAccessibleQuestionsOfUser(user);
        }
        spec = spec.and(QuestionSpecifications.hasUserAccess(user, accessibleQuestions));

        // Apply SQL filters
        spec = spec.and(QuestionSpecifications.hasSearchText(search));
        spec = spec.and(QuestionSpecifications.hasCreationDateAfter(lowerDate));
        spec = spec.and(QuestionSpecifications.hasCreationDateBefore(upperDate));
        spec = spec.and(QuestionSpecifications.hasAllTags(tags));
        spec = spec.and(QuestionSpecifications.hasOwner(owner));
        spec = spec.and(QuestionSpecifications.hasRirGreaterThanOrEqual(lowerRir));
        spec = spec.and(QuestionSpecifications.hasRirLessThanOrEqual(upperRir));
        spec = spec.and(QuestionSpecifications.hasStatistics(statisticsOnly));

        List<Question> results = questionRepository.findAll(spec);

        // Apply Post-processing Filters
        results = applyLowerDiffFilter(results, lowerDiff);
        results = applyUpperDiffFilter(results, upperDiff);

        logger.debug("Found {} questions matching criteria", results.size());

        return results;
    }

    /**
     * Applies lower difficulty filter to the results list
     *
     * @param input     current results
     * @param lowerDiff lower difficulty boundary
     * @return new results list
     */
    private List<Question> applyLowerDiffFilter(List<Question> input, Float lowerDiff) {
        if (lowerDiff == null) return input;
        return input.stream().filter(x ->
                x.getStatistics() == null || x.getStatistics().getPointsFraction() >= lowerDiff).collect(Collectors.toList());
    }

    /**
     * Applies upper difficulty filter to the results list
     *
     * @param input     current results
     * @param upperDiff upper difficulty boundary
     * @return new results list
     */
    private List<Question> applyUpperDiffFilter(List<Question> input, Float upperDiff) {
        if (upperDiff == null) return input;
        return input.stream().filter(x ->
                x.getStatistics() == null || x.getStatistics().getPointsFraction() <= upperDiff).collect(Collectors.toList());
    }

    /**
     * Get owners of questions that a user has access to
     *
     * @param user user
     *
     * @return a set of users
     */
    public Set<User> getAccessibleQuestionOwners(User user) {
        // Get all the owners of accessible questions
        List<Question> accessibleQuestions = findFilteredQuestions(user, null, null, null, null, null,
                null, null, null, null, null);
        Set<User> accessibleOwners = accessibleQuestions.stream().map(Question::getOwner).collect(Collectors.toSet());
        Set<User> sortedAccessibleOwners = new TreeSet<>(new UserNameComparator());
        sortedAccessibleOwners.addAll(accessibleOwners);

        return sortedAccessibleOwners;
    }

    /**
     * Get tags of questions that a user has access to
     *
     * @param user user
     *
     * @return a set of tags
     */
    public Set<Tag> getAccessibleQuestionTags(User user) {
        // Get all the owners of accessible questions
        List<Question> accessibleQuestions = findFilteredQuestions(user, null, null, null, null, null, null,
                null, null, null, null);
        Set<Tag> accessibleTags = accessibleQuestions.stream().map(Question::getTags).flatMap(Collection::stream)
                .collect(Collectors.toSet());
        Set<Tag> sortedAccessibleTags = new TreeSet<>(new TagNameComparator());
        sortedAccessibleTags.addAll(accessibleTags);

        return sortedAccessibleTags;
    }

    public Question findQuestionById(int id) {
        return questionRepository.findById(id).orElse(null);
    }

    /**
     * Finds the proper question and deletes it (seperately)
     *
     * @param id of the question to delete
     *
     * @return the question that was deleted
     * @throws Exception thrown in case question isn't found
     */
    public Question findAndDeleteQuestion(Integer id) throws Exception {
        Question question = findQuestionById(id);
        if (question == null) throw new Exception();
        questionRepository.deleteById(id);
        return question;
    }

    /**
     * Creates a new question and sets the currently logged-in user as owner
     *
     * @param user  the user that creates the question
     *
     * @return  a new Question instance
     */
    public Question createQuestionForUser(User user) {
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "", "",
                "", "", QuestionType.MCQ,
                null, new ArrayList<>());
        question.setOwner(user);

        RelatedQuestions rq = new RelatedQuestions();
        relatedQuestionsRepository.save(rq);
        rq.addRelatedQuestion(question);
        question.setForm("""
                \\begin{center}
                \\tikz[baseline=(char.base)]\\node[draw,circle,inner sep=2pt](char){A}; \\quad
                \\tikz[baseline=(char.base)]\\node[draw,circle,inner sep=2pt](char){B}; \\quad
                \\tikz[baseline=(char.base)]\\node[draw,circle,inner sep=2pt](char){C};\\end{center}""");
        questionRepository.save(question);
        return question;
    }

    /**
     * Updates the question based on new information
     *
     * @param question the new information
     * @param id id of the original question
     * @param courses the list of courses the questions should be in
     * @param tags the tags of the question
     * @param forms the text entered in the four forms
     * @return the updated question
     * @throws Exception if the question doesn't exist
     */
    @Transactional
    public Question updateQuestion(Question question, Integer id, List<String> courses,
                                   List<String> tags, List<String> forms) throws Exception {
        Question questionNew = findQuestionById(id);
        if (questionNew == null) throw new Exception();
        questionNew.setDescriptionEN(question.getDescriptionEN());
        questionNew.setAnswerEN(question.getAnswerEN());
        questionNew.setDescriptionNL(question.getDescriptionNL());
        questionNew.setAnswerNL(question.getAnswerNL());
        questionNew.setEditDate(LocalDateTime.now());
        questionNew.setQuestionType(question.getQuestionType());
        questionNew.setSize(question.getSize());

        switch (question.getQuestionType()) {
            case MCQ ->  questionNew.setForm(forms.get(0));
            case OPEN ->  questionNew.setForm(forms.get(1));
            case BOX -> questionNew.setForm(forms.get(2));
            default -> questionNew.setForm(forms.get(3));
        }

        questionRepository.save(questionNew);
        courseService.updateQuestionCourses(questionNew, courses);
        tagService.updateQuestionTags(questionNew, tags);
        return questionNew;

    }

    /**
     * Duplicates the image folder, and replaces every reference to the new question
     *
     * @param original original question
     * @param duplicated new question
     */
    private void duplicateFolder(Question original, Question duplicated) {
        int oldId = original.getQuestionId();
        int newId = duplicated.getQuestionId();
        Path originalPath = Path.of("src/main/resources/images", String.valueOf(oldId));
        Path duplicatedPath = Path.of("src/main/resources/images", String.valueOf(newId));

        try {
            if (Files.exists(originalPath)) {
                Files.walk(originalPath).forEach(file -> {
                    try {
                        Path destination = duplicatedPath.resolve(originalPath.relativize(file));
                        Files.createDirectories(destination.getParent());
                        Files.copy(file, destination, StandardCopyOption.REPLACE_EXISTING);
                    } catch (Exception e) {
                        System.out.println("Could not generate new folder for duplicate question");
                    }
                });
            }
        } catch (Exception e) {
            System.out.println("Could not go through the files");
        }
        String oldPath = "images/" + original.getQuestionId() + "/";
        String newPath = "images/" + duplicated.getQuestionId() + "/";

        // Replace the references
        duplicated.setDescriptionEN(duplicated.getDescriptionEN().replace(oldPath, newPath));
        duplicated.setDescriptionNL(duplicated.getDescriptionNL().replace(oldPath, newPath));
        duplicated.setAnswerEN(duplicated.getAnswerEN().replace(oldPath, newPath));
        duplicated.setAnswerNL(duplicated.getAnswerNL().replace(oldPath, newPath));
        duplicated.setForm(duplicated.getForm().replace(oldPath, newPath));
    }

    /**
     * Duplicates a Question with a new owner
     *
     * @param id the question's id
     * @param user the user who will be the new owner
     * @return the new question
     *
     * @throws Exception if the question is not found
     */
    @Transactional
    public Question duplicateQuestion(Integer id, User user) throws Exception {
        Question original = findQuestionById(id);
        if (original == null) throw new Exception();
        Question duplicated = original.duplicate(user);
        questionRepository.save(duplicated);
        original.getRelatedQuestions().addRelatedQuestion(duplicated);

        List<Course> userCourses = user.getCourses();
        List<Course> questionCourses = courseService.findAllCourses().stream().filter(course ->
                course.getQuestions().contains(original)).toList();
        List<Course> commonCourses = userCourses.stream().filter(questionCourses::contains).toList();
        courseService.newQuestionCourses(duplicated, commonCourses);

        duplicateFolder(original, duplicated);
        return duplicated;
    }

    /**
     * Deletes a question
     *
     * @param id the question's id
     * @return if it was successful
     */
    @Transactional
    public boolean deleteQuestion(Integer id) {
        Question question = findQuestionById(id);
        if (question == null) return false;
        User owner = question.getOwner();
        Exam exam = question.getExam();
        if (exam != null) {
            return false;
        }
        if (owner != null) {
            question.setOwner(null);
            owner.removeFavouriteQuestion(question);
        }
        if (question.getTags() != null) {
            question.getTags().clear();
        }
        RelatedQuestions rq = question.getRelatedQuestions();
        rq.removeRelatedQuestion(question);
        if (rq.getQuestionGroup().isEmpty()) {
            relatedQuestionsRepository.delete(rq);
        }
        courseService.removeQuestionFromCourses(question, courseService.findAllCourses());
        questionRepository.delete(question);
        return true;
    }

    /**
     * Finds questions made by the currently logged-in user
     *
     * @param user      the logged-in user
     * @param search    the specified search criteria inputted by the user
     * @param tags      the specified tags inputted by the user
     *
     * @return          a list of questions created by the current user
     */
    public List<Question> findMyQuestions(User user, String search, String[] tags) {

        List<Question> questions = findFilteredQuestions(user, search, null,  null, tags, null,
                null, null, null, null, null);
        questions = questions.stream()
                .filter(question -> question.getOwner().getEmail().equals(user.getEmail()))
                .toList();

        return questions;
    }

    /**
     * Takes a question and goes through its folder to delete any unused files
     *
     * @param questionId the id of the question
     * @param latexFields the latex fields it searches
     * @throws IOException exception if deletion is unsuccessful
     */
    public void deleteUnusedImages(Integer questionId, List<String> latexFields) throws IOException {
        Pattern pattern = Pattern.compile("\\\\includegraphics\\[.*?\\]\\{(images/" + questionId + "/[^}]+)\\}");
        Set<String> files = new HashSet<>();

        for (String latex : latexFields) {
            Matcher matcher = pattern.matcher(latex);
            while (matcher.find()) {
                files.add(Paths.get(matcher.group(1)).getFileName().toString());
            }
        }

        Path imageDir = Paths.get("src/main/resources/images/" + questionId);
        if (!Files.exists(imageDir)) return;

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(imageDir)) {
            for (Path file : stream) {
                if (!files.contains(file.getFileName().toString())) {
                    Files.delete(file);
                }
            }
        }
    }

    /**
     * Uploads an image into the files
     *
     * @param questionId the question's id to which the image should belong to
     * @param file the file itself
     *
     * @return a relative path to the file
     * @throws IOException exception for creating directory being unsuccessful
     */
    public String uploadImage(int questionId, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("Missing file");
        }

        Path uploadPath = Paths.get("src/main/resources/images/" + questionId);
        Files.createDirectories(uploadPath);

        String filename = file.getOriginalFilename();
        Path filePath = uploadPath.resolve(filename);

        InputStream inputStream = file.getInputStream();
        Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        return "images/" + questionId + "/" + filename;
    }

    /**
     * Takes images from a LaTeX and puts them in a temporary directory, so they can be rendered
     *
     * @param dir the directory where to search for the files
     * @param latexTexts the list of LaTeX texts
     * @return the updated list of LaTeX
     * @throws IOException there is a problem while dealing with files
     */
    public List<String> renderImage(Path dir, List<String> latexTexts) throws IOException {
        Pattern imagePattern = Pattern.compile("\\\\includegraphics\\[.*?\\]\\{(images/-?\\d+/[^}]+)\\}");
        Set<String> allLatex = new HashSet<>(latexTexts);
        for (String latex : allLatex) {
            Matcher matcher = imagePattern.matcher(latex);
            while (matcher.find()) {
                String imagePath = matcher.group(1);
                Path src = Path.of("src/main/resources", imagePath);
                Path dest = dir.resolve(src.getFileName());

                if (Files.exists(src)) {
                    Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
                    latexTexts.replaceAll(s -> s.replace(imagePath, dest.getFileName().toString()));
                }
            }
        }
        return latexTexts;
    }

    /**
     * Changes the favourite status of the question for the user
     *
     * @param questionId the question's id
     * @param user the active user
     * @return if the question is now favourited
     * @throws Exception if the question is not found
     */
    public boolean favouriteQuestion(Integer questionId, User user) throws Exception {
        Question question = findQuestionById(questionId);
        if (question == null) throw new Exception();
        boolean isFavourited;
        if (user.getFavouriteQuestions().contains(question)) {
            user.removeFavouriteQuestion(question);
            isFavourited = false;
        } else {
            user.addFavouriteQuestion(question);
            isFavourited = true;
        }
        userRepository.save(user);
        return isFavourited;
    }
}

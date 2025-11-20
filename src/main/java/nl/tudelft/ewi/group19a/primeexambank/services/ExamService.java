package nl.tudelft.ewi.group19a.primeexambank.services;

import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.*;
import nl.tudelft.ewi.group19a.primeexambank.specifications.ExamSpecifications;
import nl.tudelft.ewi.group19a.primeexambank.util.OperationResult;
import nl.tudelft.ewi.group19a.primeexambank.util.comparator.TagNameComparator;
import nl.tudelft.ewi.group19a.primeexambank.util.comparator.UserNameComparator;
import nl.tudelft.ewi.group19a.primeexambank.util.parser.StatisticsParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class ExamService {

    private static final Logger logger = LoggerFactory.getLogger(ExamService.class);

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final StatisticsRepository statisticsRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final QuestionService questionService;
    private final TagService tagService;
    private final AuthenticationService authenticationService;

    public ExamService(ExamRepository examRepository, QuestionRepository questionRepository,
                       StatisticsRepository statisticsRepository, TagRepository tagRepository,
                       UserRepository userRepository, CourseRepository courseRepository,
                       QuestionService questionService, TagService tagService, AuthenticationService authenticationService) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.statisticsRepository = statisticsRepository;
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.questionService = questionService;
        this.tagService = tagService;
        this.authenticationService = authenticationService;
    }

    /**
     * Finds exams based on multiple filter criteria including search text, date range, tags, and owner
     *
     * @param user      the user requesting the filtered exams
     * @param search    search text to filter by title and question content
     * @param lowerDate start date for filtering
     * @param upperDate end date for filtering
     * @param tags      array of tag names to filter by
     * @param owner     owner name to filter by
     * @return filtered list of exams
     */
    public List<Exam> findFilteredExams(User user, String search, Date lowerDate, Date upperDate, String[] tags, String owner) {
        logger.debug("Finding filtered questions for user: {}", user.getEmail());
        logger.debug("Search criteria: search='{}'", search);
        logger.debug("Tag criteria: tags={}", Arrays.toString(tags));
        logger.debug("Date criteria: lowerDate='{}', upperDate='{}'", lowerDate, upperDate);
        logger.debug("Owner criteria: owner='{}'", owner);

        Specification<Exam> spec = Specification.where(null);

        // Get exams from courses that user is in if not admin
        List<Exam> accessibleExams = null;
        if (!user.isAdmin()) {
            accessibleExams = examRepository.findAccessibleExamsOfUser(user);
        }
        spec = spec.and(ExamSpecifications.hasUserAccess(user, accessibleExams));

        // Apply all filters using the specifications
        spec = spec.and(ExamSpecifications.hasSearchText(search));
        spec = spec.and(ExamSpecifications.hasCreationDateAfter(lowerDate));
        spec = spec.and(ExamSpecifications.hasCreationDateBefore(upperDate));
        spec = spec.and(ExamSpecifications.hasAllTags(tags));
        spec = spec.and(ExamSpecifications.hasOwner(owner));

        List<Exam> results = examRepository.findAll(spec);

        logger.debug("Found {} questions matching criteria", results.size());

        return results;
    }

    /**
     * Get owners of exams that a user has access to
     *
     * @param user user
     * @return a set of users
     */
    public Set<User> getAccessibleExamOwners(User user) {
        // Get all the owners of accessible exams
        List<Exam> accessibleExams = findFilteredExams(user, null, null, null, null, null);
        Set<User> accessibleOwners = accessibleExams.stream().map(Exam::getOwner).collect(Collectors.toSet());
        Set<User> sortedAccessibleOwners = new TreeSet<>(new UserNameComparator());
        sortedAccessibleOwners.addAll(accessibleOwners);

        return sortedAccessibleOwners;
    }

    /**
     * Get tags of exams that a user has access to
     *
     * @param user user
     * @return a set of tags
     */
    public Set<Tag> getAccessibleExamTags(User user) {
        // Get all the tags of accessible exams
        List<Exam> accessibleExams = findFilteredExams(user, null, null, null, null, null);
        Set<Tag> accessibleTags = accessibleExams.stream().map(Exam::getTags).flatMap(Collection::stream)
                .collect(Collectors.toSet());
        Set<Tag> sortedAccessibleTags = new TreeSet<>(new TagNameComparator());
        sortedAccessibleTags.addAll(accessibleTags);

        return sortedAccessibleTags;
    }

    /**
     * Returns exam object with the given id if the database contains it.
     *
     * @param examId the id of the exam
     * @return the associated exam object
     * @throws Exception in case no exam is found
     */
    public Exam getExamById(Integer examId) throws Exception {
        Optional<Exam> exam = examRepository.findById(examId);
        if (exam.isEmpty()) {
            throw new Exception("No Exam was found for the given ID");
        }
        return exam.get();
    }

    /**
     * Removes the given question from its exam
     *
     * @param examId     the id of the exam object
     * @param questionId the id of the question object
     */
    @Transactional
    public void deleteQuestionFromExam(Integer examId, Integer questionId) {
        try {
            Exam exam = getExamById(examId);
            for (Question question : exam.getQuestions()) {
                if (question.getQuestionId() == questionId) {
                    question.removeFromExam();
                    examRepository.save(exam);
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Error, the exam was not found");
        }
    }

    /**
     * Adds a question with default values to the exam
     *
     * @param examId the id of the exam in question
     * @param user   the user
     * @throws Exception in case the exam is not found
     */
    @Transactional
    public void addQuestionToExam(Integer examId, User user) throws Exception {
        Question question = questionService.createQuestionForUser(user);

        Exam exam = getExamById(examId);
        question.setOwner(user);
        question.setExam(exam);

        Optional<Course> course = examRepository.findCourseByExamId(examId);

        if (course.isPresent()) {
            Course foundCourse = course.get();
            foundCourse.addQuestion(question);
            Optional<Tag> tag = tagRepository.findById(foundCourse.getCourseId());
            question.addTag(tag.orElse(null));
        }

        questionRepository.save(question);
    }

    /**
     * Returns an optional of the course an exam is a part of
     *
     * @param examId the id of the exam in question
     * @return the course the exam is a part of (null if it doesn't exist)
     */
    public Optional<Course> getCourseOfExam(Integer examId) {
        return examRepository.findCourseByExamId(examId);
    }

    /**
     * Adds a question to an exam.
     * If the question given is not used in any exams then it will be used
     * otherwise, a duplicate will be created
     *
     * @param examId     the id of the exam in question
     * @param questionId the id of the question to duplicate
     * @param user       the user
     * @throws Exception in case the exam is not found
     */
    @Transactional
    public void addCartQuestionToExam(Integer examId, Integer questionId, User user) throws Exception {

        Exam exam = getExamById(examId);
        Question question;

        Question original = questionService.findQuestionById(questionId);
        if (original != null && original.getExam() == null &&
                authenticationService.authenticateQuestion(user, original.getQuestionId()) == Permission.WRITE) {
            question = original;
        } else {
            question = questionService.duplicateQuestion(questionId, user);
        }

        question.setExam(exam);


        Optional<Course> course = examRepository.findCourseByExamId(examId);

        if (course.isPresent()) {
            Course foundCourse = course.get();
            foundCourse.addQuestion(question);
            Optional<Tag> tag = tagRepository.findById(foundCourse.getCourseId());
            question.addTag(tag.orElse(null));
        }

        if (exam.getQuestions().contains(null)) {
            System.out.println("This fixes a bug with Hiberante, you should never see this print");
        }
        // Sometimes Null appear in exam question list???
        // while (exam.getQuestions().remove(null)) {}

        questionRepository.save(question);
        examRepository.save(exam);
    }

    /**
     * Creates a new exam and sets the currently logged-in user as owner
     *
     * @param user the user that creates the exam
     * @return a new Exam instance, with title set to "Untitled Exam"
     */
    public Exam createExamForUser(User user, String examTitle) {
        Exam exam = new Exam(LocalDateTime.now(), LocalDateTime.now(), examTitle, new ArrayList<>());
        exam.setOwner(user);
        exam = examRepository.save(exam);

        return exam;
    }

    /**
     * Finds exams made by the currently logged-in user
     *
     * @param user   the logged-in user
     * @param search the specified search criteria inputted by the user
     * @param tags   the specified tags inputted by the user
     * @return a list of exams created by the current user
     */
    public List<Exam> findMyExams(User user, String search, String[] tags) {
        Specification<Exam> spec = Specification.where(ExamSpecifications.hasSearchText(search))
                .and(ExamSpecifications.hasAllTags(tags));

        List<Exam> results = examRepository.findAll(spec);

        results = results.stream()
                .filter(exam -> exam.getOwner().getEmail().equals(user.getEmail()))
                .toList();

        return results;
    }

    /**
     * Retrieves exams that are still in progress and created by other users who are part of the same courses as
     * the logged-in user
     *
     * @param user   the logged-in user
     * @param search the specified search criteria inputted by the user
     * @param tags   the specified tags inputted by the user
     * @return a list of shared exams for the user
     */
    public List<Exam> findSharedExams(User user, String search, String[] tags) {

        List<Exam> exams = findFilteredExams(user, search, null, null, tags, null);
        System.out.println("IN shared: " + exams);
        exams = exams.stream()
                .filter(exam -> !exam.getOwner().getEmail().equals(user.getEmail()))
                .filter(exam -> exam.getStatistics() == null)
                .toList();

        return exams;
    }

    /**
     * Swaps the position of 2 exam questions inside an exam given their index.
     *
     * @param examId         the exam in which the switch occurs.
     * @param questionIndex1 the index of the first question in the question list.
     * @param questionIndex2 the index of the first question in the question list.
     * @throws Exception in case there is an error while executing exam.swapQuestions()
     */
    @Transactional
    public void swapExamQuestions(Integer examId, Integer questionIndex1, Integer questionIndex2) throws Exception {
        Exam exam = getExamById(examId);
        exam.swapQuestions(questionIndex1, questionIndex2);
        examRepository.save(exam);
    }

    /**
     * Builds a String that compiles all the LaTeX questions of an exam into one cohesive
     * question form String that will be ready to display into pdf.
     *
     * @param examId     id of the exam in question.
     * @param hasEnglish whether we want the English questions in our question form.
     * @param hasDutch   whether we want the Dutch questions in our question form.
     * @return the String as a whole, ready to be converted to a pdf.
     * @throws Exception in case the exam isn't found by id.
     */
    public String buildQuestionForm(Integer examId, boolean hasEnglish, boolean hasDutch) throws Exception {
        Exam exam = getExamById(examId);
        StringBuilder questionFormString = new StringBuilder();
        List<Question> examQuestions = exam.getQuestions();
        for (int i = 0; i < examQuestions.size(); i++) {
            questionFormString.append(i + 1).append(". ");
            if (hasEnglish) {
                questionFormString.append(examQuestions.get(i).getDescriptionEN()).append("\\newline\\newline ");
            }
            if (hasDutch) {
                questionFormString.append(examQuestions.get(i).getDescriptionNL()).append("\\newline\\newline ");
            }
        }

        questionFormString.append("""
                \\vfill
                \\begin{center}
                    \\textit{End of the exam}
                \\end{center}""");
        questionFormString.append("\\end{document}\n");

        return questionFormString.toString();
    }

    /**
     * Builds a String that compiles all the LaTeX questions of an exam into one cohesive
     * answer form String that will be ready to display into pdf.
     *
     * @param examId id of the exam in question.
     * @return the String as a whole, ready to be converted to a pdf.
     * @throws Exception in case the exam isn't found by id.
     */
    public String buildAnswerForm(Integer examId) throws Exception {
        Exam exam = getExamById(examId);
        StringBuilder questionFormString = new StringBuilder("""
                \\documentclass{article}
                \\usepackage{graphicx}
                \\usepackage[a4paper]{geometry}
                \\usepackage{a4wide, fleqn, amsmath}
                \\usepackage{graphicx}
                \\usepackage{mhchem}
                \\usepackage{amsfonts}
                \\usepackage{amsmath,amsthm,amssymb,amsfonts}
                \\usepackage{enumerate,mathrsfs}
                \\usepackage{hyperref}
                \\usepackage{tikz}
                \\usepackage{graphicx}
                \\usepackage{xcolor}
                \\usepackage[labelformat=empty]{caption}
                \\usepackage{a4wide}
                \\usepackage[cmtip,all]{xy}
                \\usepackage{tikz, xparse}
                \\pagestyle{empty}
                \\addtolength{\\oddsidemargin}{-.875in}
                \\addtolength{\\evensidemargin}{-.875in}
                \\addtolength{\\textwidth}{1.75in}
                \\addtolength{\\topmargin}{-.875in}
                \\addtolength{\\textheight}{1.75in}
                \\begin{document}
                $\\left.\\right.$
                \\vspace{-1.5cm}
                \\begin{center}
                \\huge{Answer sheet}
                \\end{center}
                \\thispagestyle{empty}
                \\vspace{8cm}
                """);
        List<Question> examQuestions = exam.getQuestions();
        for (int i = 0; i < examQuestions.size(); i++) {
            questionFormString.append(i + 1).append(". \\\\\n");
            questionFormString.append(examQuestions.get(i).getForm()).append("\\newline\\newline \n");
        }
        if (examQuestions.isEmpty()) questionFormString.append("Please Create Questions in order to view");
        questionFormString.append("\\end{document}");
        return questionFormString.toString();
    }

    /**
     * Builds a String that compiles all the LaTeX questions of an exam into one cohesive
     * reference answer form String that will be ready to display into pdf.
     *
     * @param examId     id of the exam in question.
     * @param hasEnglish whether we want the English answers in our reference answer form.
     * @param hasDutch   whether we want the Dutch answers in our reference answer form.
     * @return the String as a whole, ready to be converted to a pdf.
     * @throws Exception in case the exam isn't found by id.
     */
    public String buildReferenceAnswers(Integer examId, boolean hasEnglish, boolean hasDutch) throws Exception {
        Exam exam = getExamById(examId);
        StringBuilder questionFormString = new StringBuilder();

        List<Question> examQuestions = exam.getQuestions();
        for (int i = 0; i < examQuestions.size(); i++) {
            questionFormString.append(i + 1).append(". ");
            StringBuilder answerBoxContent = new StringBuilder("\\fbox{\n\\parbox{1.0\\linewidth}{");
            if (hasEnglish) {
                questionFormString.append(examQuestions.get(i).getDescriptionEN()).append("\\newline \\newline ");
                answerBoxContent.append(examQuestions.get(i).getAnswerEN()).append("\n\n");

            }
            if (hasDutch) {
                questionFormString.append(examQuestions.get(i).getDescriptionNL()).append(" \\newline \\newline ");
                answerBoxContent.append(examQuestions.get(i).getAnswerNL());
            }

            answerBoxContent.append("}\n}");
            questionFormString.append(answerBoxContent).append(" \\newline\\newline ");
        }

        questionFormString.append("""
                \\vfill
                \\begin{center}
                    \\textit{End of the exam}
                \\end{center}""");
        questionFormString.append("\\end{document}");

        return questionFormString.toString();
    }

    /**
     * Saves the new title and course code of exam.
     *
     * @param examId     id of the exam in question.
     * @param examTitle  new title of the exam.
     * @param courseCode course code of the new course the exam is in.
     * @return true if the changes were successful, false otherwise.
     * @throws Exception in case exam was not found.
     */
    public boolean saveNewExamValues(Integer examId, String examTitle, String courseCode) throws Exception {
        try {
            Exam exam = getExamById(examId);

            if (courseCode == null) {
                exam.setTitle(examTitle);
                examRepository.save(exam);
                return true;
            } else if (courseCode.equals("No Course")) {
                System.out.println("wdw");
                Optional<Course> pastCourseOpt = examRepository.findCourseByExamId(examId);
                if (pastCourseOpt.isPresent()) {
                    Course pastCourse = pastCourseOpt.get();
                    pastCourse.removeExam(exam);
                    exam.setTitle(examTitle);
                    examRepository.save(exam);
                    return true;
                }
                return false;
            } else {
                Optional<Course> courseExam = courseRepository.findById(courseCode);

                if (courseExam.isPresent()) {
                    Course course = courseExam.get();
                    course.addExam(exam);
                    exam.setTitle(examTitle);
                    examRepository.save(exam);
                    courseRepository.save(course);
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            throw new Exception(e + " ERROR!");
        }
    }


    /**
     * Sets statistics for all questions in an exam based on provided input data.
     * For each question, either creates new statistics or updates existing ones with scores, RIR and RIT values.
     *
     * @param examId the ID of the exam to set statistics for
     * @param input  list of string arrays containing raw statistical data to parse
     * @return OperationResult indicating success or failure with error message
     */
    public OperationResult<Void> setExamStatistics(Integer examId, List<String[]> input) {
        Optional<Exam> examOpt = examRepository.findById(examId);
        if (examOpt.isEmpty()) return OperationResult.failure("Exam not found.");
        Exam exam = examOpt.get();

        List<Statistics> stats = null;
        try {
            stats = StatisticsParser.parse(input);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return OperationResult.failure(
                    "Something went wrong while reading the file. Please check whether the file contents are correct.");
        }

        List<Question> questions = exam.getQuestions();
        if (stats.size() != questions.size()) return OperationResult.failure(
                "The amount of questions in import data and questions in exam do not match.");
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            Statistics stat = stats.get(i);
            if (question.getStatistics() == null) {
                question.setStatistics(stat);

                statisticsRepository.save(stat);
            } else {
                Statistics questionStats = question.getStatistics();
                questionStats.setScores(stat.getScores());
                questionStats.setRir(stat.getRir());
                questionStats.setRit(stat.getRit());
                if (stat.getMax() != -1f) questionStats.setMaxScore(stat.getMax());
                else questionStats.setMaxScore(-1f);

                statisticsRepository.save(questionStats);
            }
            questionRepository.save(question);

        }

        return OperationResult.success();
    }

    /**
     * Changes the favourite status of the exam for the user
     *
     * @param examId the question's id
     * @param user the active user
     * @return if the question is now favourited
     * @throws Exception if the exam is not found
     */
    public boolean favouriteExam(Integer examId, User user) throws Exception {
        Exam exam = getExamById(examId);
        if (exam == null) throw new Exception();
        boolean isFavourited;
        if (user.getFavouriteExams().contains(exam)) {
            user.removeFavouriteExam(exam);
            isFavourited = false;
        } else {
            user.addFavouriteExam(exam);
            isFavourited = true;
        }
        userRepository.save(user);
        return isFavourited;
    }

    /**
     * Returns a Set of all available tags in the Drafts page
     *
     * @param user the user currently logged in
     *
     * @return  a set of accessible tags for this user
     */
    public Set<Tag> getAccessibleTagsInDrafts(User user) {
        Set<Tag> accessibleExamTags = findMyExams(user, null, null)
                .stream().map(Exam::getTags).flatMap(Collection::stream)
                .collect(Collectors.toSet());
        Set<Tag> accessibleSharedExamTags = findSharedExams(user, null, null)
                .stream().map(Exam::getTags).flatMap(Collection::stream)
                .collect(Collectors.toSet());;
        Set<Tag> accessibleQuestionTags = questionService.findMyQuestions(user, null, null)
                .stream().map(Question::getTags)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());

        return Stream.of(accessibleExamTags, accessibleSharedExamTags, accessibleQuestionTags)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
    }
}
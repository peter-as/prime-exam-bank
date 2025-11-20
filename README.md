# PRIME Exam Bank

## Table of Contents

- [Description](#description)
- [Project Setup](#project-setup)
- [Usage](#usage)
- [Features](#features)
- [Tests](#tests)
- [Contributing](#contributing)
- [Authors / Acknowledgements](#authors--acknowledgements)
- [Badges](#badges)

## Description
This project was developed as part of the **Software Project** course (year 2025) at **TU Delft**, in collaboration with the 
**PRIME** organization.

The goal of the project is to create a centralized exam bank for teachers involved in PRIME mathematics courses. 
The platform is designed to streamline the exam creation process by allowing teachers to efficiently browse, manage,
and draw inspiration from a shared repository of exams and questions. In addition, it supports the creation of exams and
questions in **LaTeX** and **Markdown**. 

The application is built as a full-stack web application using Spring Boot for the backend and Thymeleaf for 
server-side rendering of dynamic HTML pages.

## Project Setup
To set up the project locally, follow these steps:

1. Clone the repository: `git clone git@gitlab.ewi.tudelft.nl:cse2000-software-project/2024-2025/cluster-q/19a/prime-exam-bank.git`.
2. Install OpenJDK 21 or later.
3. Install IntelliJ IDEA.
4. Import the project as a Maven project.
5. Open the PRIME Exam Bank project in IntelliJ and ensure the Java SDK is set to 21+ (go to `File > Project Structure > Project` to check the SDK version).
6. Run the application by selecting `PrimeExamBankApplication` and clicking **Run**.
7. Open the app in your browser with http://localhost:8080. 

### TinyTex
TinyTeX is a lightweight, portable, and cross-platform LaTeX distribution based on TeX Live, developed by Yihui Xie.  
It has been used in this application to compile PDFs of exams.

To compile LaTeX documents locally (e.g., to preview or export exams as PDF), TinyTeX must be installed and available in your system’s `PATH`.

To download and install TinyTeX on your system, run the setup script corresponding to your operating system:

- **Linux** - Open a terminal and run:
  ```bash 
    ./setup-dependencies-linux.sh
- **macOS** - Open Terminal and run:
  ```bash
  ./setup-dependencies-mac.sh
- **Windows** - Double-click the file `setup-dependencies-windows.bat` in File Explorer. This will run it in a Command
Prompt window.

After installation, you should be able to compile LaTeX to PDF when you're creating and editing exams.

For more details on TinyTeX, visit the official website: https://yihui.org/tinytex/

## Usage
Once the application is running at http://localhost:8080, you can do the following:

- **Log in** with a teacher account
- **Create and edit exam questions** using a rich editor that supports both **LaTeX** and **Markdown**
- **Add answers, tags, and images** to questions
- **Preview questions and exams** in different formats (student view, teacher’s reference answer sheet, student answer sheet)
- **Create and assemble exams** by selecting questions from the centralized question bank
- **Search and filter questions and exams** by keywords, tags, author, and date (based on courses you're part of)
- **View and add statistics** related to exams and questions after exams have concluded
- **View in-progress exams** made by other lecturers that are part of the same courses
- **Manage user permissions and access** through the admin panel (for admins)

For a complete usage guideline, see the [User Manual](documents/USERMANUAL.md).

## Features
The features listed below are the key features provided in the application.

- Rich editor for creating questions in LaTeX and Markdown
- Image upload and embedding in questions and exams
- Create exams by selecting questions from the question search
- Multiple views for previewing exams:
    - Question sheet
    - Teacher’s reference answer paper
    - Student’s answer sheet
- Edit and delete questions or exams after creation
- Add, delete, and manage tags to questions for organizing content
- Search and filter questions and exams by keyword, tags, date, and owner
- Import and view statistics for questions in exams
- Role-based access control for different user types (e.g., lecturers, admins)
- Admin panel for managing user permissions
- Version control for tracking linked/duplicated questions

## Tests
This project uses a combination of **JUnit 5**, **Mockito**, and **Selenium** to ensure both backend logic and 
frontend behavior are thoroughly tested.

**JUnit 5** is used for general unit testing, **Mockito** is used for mocking dependencies and isolating components in the back
end, and **Selenium** is used for end-to-end testing of the UI in a browser environment.

To run the tests in IntelliJ:
1. Open the project in IntelliJ. 
2. Right-click the `src/test/java` directory or any test class inside this folder. 
3. Select **Run 'Tests in '< directory name >''** or **Run '< test class name >'**

Note: test data is automatically set up and cleaned per test class.

## Authors / Acknowledgements
- Developed by Péter Aszalós, Georges Ataya, Jeremiasz Drohomirecki, Melissa Hu, and Arnon Zandt, 
as part of the TU Delft Software Project 2024-2025.
- In collaboration with the **PRIME** organization at TU Delft.
- Supervised by Ruben Backx, Teaching Assistant.
- With special thanks to our clients: Beryl van Gelderen and Abel de Bruijn (our client contacts at PRIME).

## Badges
![coverage](https://gitlab.ewi.tudelft.nl/cse2000-software-project/2024-2025/cluster-q/19a/prime-exam-bank/badges/main/coverage.svg)
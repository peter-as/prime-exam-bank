# User Manual
This user manual provides a comprehensive overview of how to use the PRIME Exam Bank application.  
It includes detailed guidelines and walkthroughs for each feature available to users. 

To know more about the different 
user roles and permissions/access control in this application, see the Wiki page 
[User Roles and Permissions](https://gitlab.ewi.tudelft.nl/cse2000-software-project/2024-2025/cluster-q/19a/prime-exam-bank/-/wikis/user-roles-and-permissions).

## Table of Contents
- [Pages Overview](#pages-overview)
- [Logging In](#logging-in)
- [Creating Questions](#creating-questions)
- [Editing Questions](#editing-questions)
- [Duplicating Questions & Version Control](#duplicating-questions--version-control) 
- [Creating Exams](#creating-exams)
- [Editing Exams](#editing-exams)
- [Adding Questions from Search](#adding-questions-from-search)
- [Importing Images](#importing-images)
- [Importing Statistics](#importing-statistics)
- [Exporting Exams](#exporting-exams)
- Admin-Only Features:
  - [Managing Users](#managing-users)
  - [Managing Courses](#managing-courses)

## Pages Overview
This section describes the main pages accessible through the application's navigation bar and their respective functionalities.

### Login Page
The **Login** page only contains a field to enter your email to log in. Once logged in with a valid email, you'll have 
access to view all other pages (except the **Admin** page, unless you're an admin).

![login page](../documents/images/login-page.png)

### Home Page
The **Home** page provides an overview of your activity, including:
- **Courses**: A list of courses that you are part of.
- **My Exams**: A section showing your most recently created exams.
- **Recent Edits**: Displays the most recent edits made to exams and questions that you have access to. This means that 
it can show recent exams or questions edited by other users. 
- **Favourites**: A list of exams/questions that you have favourited, such that you can easily find them back on this
page.

![home page](../documents/images/home-page.png)

### Exams Page
The **Exams** page displays all archived exams that you have access to. These include past, finalized exams from 
courses you're part of.  
You can filter the list based on:
- Exam content (keywords) and title
- Tags
- Exam owner (creator)
- Creation date (within a specified range)

Besides this functionality, you can also create a new exam from this page. 

![exams page](../documents/images/exams-page.png)

### Questions Page
The **Questions** page functions similarly to the Exams page, but displays individual questions instead. Only questions 
linked to the courses that you're part of are shown. 

Besides containing the same filtering options as the **Exams** page, it also provides options to filter on questions 
based on their statistics; you can indicate if you want to filter questions on statistics only, their `rir`-value, and/or 
their average scores obtained by the students. For more information regarding the `rir`-value and average score, see the
[Importing Statistics](#importing-statistics) section.

![questions page](../documents/images/questions-page.png)

### Drafts Page
The **Drafts** page allows users to manage (in-progress) exams and questions. It offers two views:
1. **My Drafts**: Displays all exams and questions created by you.
2. **Shared with Me**: Shows exam drafts created by other users within the same courses as you. This allows you to view 
and/or collaborate on the same exam with other lecturers. 

You can create new content by clicking the **+ New** button, which provides the option to create either an exam or 
a question. After selection, you are redirected to the corresponding editor page.

This page also contains a search function to easily search for exams and questions based on their contents and tags.

![drafts page](../documents/images/drafts-page.png)

### Admin Page
> _Only accessible for users with the **Admin** role_

The **Admin** page allows admins to create and manage users and courses. It contains an overview of all users in
the system as well as courses. On this page, you dan do the following: 
- Add a new user to the system.
- Delete a user from the system.
- Create a new course.
- Add/remove users to/from courses.
- Manage users' permissions inside courses.
- Change user role for each user.

![admin page](../documents/images/admin-page.png)

## Logging In
1. Go to the **Login** page.
2. Log in using your email.
3. Once you're logged in, you'll be redirected to the home page.

## Creating Questions
To create a new question:
1. Navigate to the **Drafts** page or the **Questions** page. 
2. Click on the **New** button (and select **New Question** if you're creating it via the **Drafts** page). 
This will redirect you to the **Edit** page of the question.
3. You can choose the course to which you want to add the question. This allows other users from the same course to see 
your question. If no course is chosen, this question will only be accessible by you and the admin.
4. Optionally fill in the question details.
5. Save the draft for later editing or finalization.

Questions can later be included in exam or edited at any time.

## Editing Questions
> _Requires `WRITE` access to the question you want to edit._

To edit a question, go to the question that you want to edit and click on **Edit**. 
When editing a question, you can:

- View the LaTeX editor on the left side and the generated PDF file on the right side. You can always change the 
contents in the editor for customization. 
- Generate the PDF file from the LaTeX input in the editor by pressing **Recompile**.
- Switch between the **Description** (showing the question), the **Answer** (showing the reference answer
  and grading rubric), and **Form** (shows the form for students to fill in their answers). They each provide an editor
  to modify and customize your question.
- Toggle the language between **English** and **Dutch**. If you want the question available in both languages, you’ll 
need to provide four versions: English and Dutch for both the question description and the reference answer.
- Select the **question type**: By selecting **Form**, 4 different types will appear below this button;
Multiple Choice (MCQ), Open-ended, Box (an empty field for student answers), or Custom (LATEX). Additionally, it will 
provide a **size** option to determine the size of the answer field for the students to fill in their answer. 
- Assign the question to a course.
- **Add or remove tags** to categorize the question. You can add already existing tags, or create a new tag.
- **Favourite** this question. 
- **Save or discard** your changes.

> Note: You can also use Markdown to write down questions. You can do it by adding the following in the editor: 
> ```
> \begin{markdown}
> Fill in your content here.
> \end{markdown}
> ```

> **Important:** Do not add LaTeX packages to the question. This can only be done in the cover page of the exam page. 

## Duplicating Questions & Version Control
> _Requires `WRITE` access to the question you want to duplicate._

This feature is connected to the version control system for questions. Duplicating a question can be for the
following reasons: 
* **To add an already used question to another/new exam.** Each question should be linked to only one exam to ensure that 
the collected statistics remain separate.
* **To create a similar question** by reusing and modifying the original one (e.g. adjusting numbers, fixing typos, 
changing the context).

How to duplicate a question:
1. Navigate to the question you want to duplicate and click **Duplicate**.
   This will create a new question (with a new ID) and redirect you to its edit page with the same content as the original.
2. Optionally, make changes to the duplicated question. 
3. Save or discard your changes. 

Duplicated questions are tracked as new versions of the original.
To view all versions, go to the question’s preview page and click **Versions**. Each time a duplication occurs for one 
of these versions, a new version is added to the list, allowing you to track the question’s evolution over time.

## Creating Exams
To create a new exam:
1. Navigate to the **Drafts** page or **Questions** page.
2. Click the **New** button (and select **New Exam** if you're creating it via the **Drafts** page). 
3. Fill in the title of the new exam and click **Create Exam**. It will redirect you to the **Edit** page of the exam.
4. Optionally select a course, and start adding questions from the bank or create new ones on the spot.
5. Save the draft for further editing or finalization.

## Editing Exams
> _Requires **WRITE** access to the exam you want to edit._

When editing an exam, you can:

- Toggle between three views: **Question Form**, **Reference Answers**, and **Answer Form**. These forms provide the following:
  1. Question Form, which shows the question descriptions.
  2. Answer Form, which shows the answer fields for the students to fill in their answers and get graded on. 
  3. Reference Answers, which shows the reference answers (and optionally rubric) provided by the lecturers to grade the
     exam with.
- Click the **+** button below the list of questions if there are any to add a new or existing questions from 
the **Questions** page to the exam. For detailed instructions on this feature, see the 
[Adding Questions from Search](#adding-questions-from-search) section below.
- Rearrange, remove, or add questions to customize the exam’s content and order. It also gives you the option to adjust
the size of the answer fields on the answer form for each question.
- Manage the exam title and course in the **Edit Exam** view.
- Edit the **cover page**.
- **Favourite** the exam.
- **Import statistics** from Zesje. This can be done after the exam has been taken and graded. For more information, 
see [Importing Statistics](#importing-statistics).

## Adding Questions from Search
To add questions to your exam via the search page:

1. Click **+** in the exam edit page. This will redirect you to the **Questions** page.
2. Optionally, use the search functionality to find specific questions.
3. Click the red **+** button next to questions you want to add — these will be added to your selection cart at the bottom right of the screen.
4. Create a new question from scratch if wanted, by clicking the **"+ New Question"** button.
After saving the changes made to this question, you can immediately add it to the cart by clicking the red **+** button
in the preview. You can go back to the **Questions** page to add more questions to the cart.
5. When finished selecting questions, click **"Go back to exam"** in the selection cart to return to the exam edit page.
6. From here, you can add or remove questions from your selection to the exam.

At any moment, you can minimize the cart be clicking **-** at the top of the cart, and remove it by clicking **x**. This
will discard all changes you've made to the question cart. 

> Note: if you add a question that has already been used in another exam, it will automatically be duplicated to 
create a new version.
> For more details, see the 
[Duplicating Questions & Version Control](#duplicating-questions--version-control) section.

## Importing Images
To import images to a question:

1. Navigate to the question you want to add an image for.
2. If needed, click on **Edit** to go to its edit page. 
3. Click on **Add Image** and upload the image from your device.
4. Recompile to see the preview of the question with the image. 
5. Optionally modify the position of the image in the editor.
5. Save your changes. 

> Note: only valid images can be uploaded. They can be the following files: PNG, JPG, JPEG, BMP, and WebP. 
> In addition, an image should have a maximum size of 10 MB.

## Importing Statistics
After an exam has been taken and graded, you can import its statistics acquired via Zesje. To do so:
1. Download the statistics of the exam in Zesje. Save it as CSV file or XLSX file (Excel sheet).
2. Ensure the information is following the proper format provided by Zesje: 
  * Columns should contain the question.
  * Rows should contain the points scored per student. 
  > Note: if it's saved as a CSV file, use the semicolon `;` as delimiter.
3. Optionally add the maximum score per question by adding a row and setting one of the cells before the real entries to
`max_score`. If no maximum score is set, the maximum score will be defined by the maximum points earned on that question.
4. Ensure no rows are empty in the file.

> **Important:** If the exam already contains statistics, uploading will overwrite them and their information will be lost.

### Calculated Values
The Rit and Rir values are calculated for each questions within the exam based on the imported statistics. 
They assess how well individual questions discriminate between high and low-performing students.

The Rit (Corrected Item-Total Correlation) value indicates the correlation of a question score to the total test score
(overall performance). 

The Rir (Item-Rest Correlation) value is similar to the Rit value, but subtracts the question score from the total test 
score to determine the correlation between a question and the rest of the test. This can be more accurate as it doesn't
take its own question into account.

To calculate these values, the following formula is used: 
![rit/rir formula](../documents/images/rit_rir_formula.png)
- Rit: `X` = score for the specific question, `Y` = total test score
- Rir: `X` = score for the specific question, `Y` = test score excluding this question 
- `N` = number of students
- `S` = standard deviation

The P-value is the normalized average score earned by the students within a question. It is calculated by the following
formula: ![p-value formula](../documents/images/p_formula.png)

To see these values, you can click on **Stats** after clicking on a question. This will also provide you with statistics
of related/duplicated questions (if there are any).

For more information about these values, please visit the website: 
https://help.cirrusassessment.com/docs/statistics-rit-and-rir-values.

> Note: you can always hover over these values in the application to see more details.

## Exporting Exams
To export an exam as a PDF:

1. Navigate to the exam you want to download.
2. Click **Recompile** to generate the PDF with the latest changes.
3. Click the **Download** button located above the PDF preview.
4. Save the file to your device.

## Managing Users
> _This feature is only available for users with the **Admin** role._

The **Admin** page provides an overview of all users on the platform and allows you to manage them with the following 
options:

- **Add new users**:
  1. Enter the user's email and name.
  2. Optionally change their user role to either **Regular User** or **Admin** (default is **Regular User**).
  3. Click **+ Add User** to create and add the new user.  
  
- **Edit user details**: You can update a user's name or role. After making changes, click **Save** for the 
corresponding user. Unsaved changes will be discarded.

- **View course memberships**: Click **Courses** next to a user to see the list of courses they are part of.

- **Delete users**: Click **Delete** to remove a user from the platform.
    > Note: Deleting a user will transfer ownership of any exams or questions they created to you.

## Managing Courses
> _This feature is only available for users with the **Admin** role._

The **Admin** page provides an overview of all courses on the platform and allows you to manage them using the following 
options:

- **Add new courses**:
    1. Under **Add New Course**, enter the course ID.
        > Note: course IDs need to be unique.
    2. Click **+ Add Course** to create and add the new course.
  
- **Add users to a course**:
    1. Click on a course from the list to open its details.
    2. Enter the user’s email and assign their permission level (`READ` or `WRITE`).
    3. Click **+ Add User** to add them to the selected course.
  
- **Remove users from a course**:
    1. Open the course from which you want to remove a user.
    2. Click **Remove** for the corresponding user to revoke their access.

- **Edit user permissions within a course**:
    1. Open the relevant course from the list.
    2. Adjust the user’s permission level as needed.
    3. Click **Save** to apply the changes.

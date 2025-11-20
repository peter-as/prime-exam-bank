document.addEventListener("DOMContentLoaded", function () {
    let pdfUrls = {};


    // I. Editing exam details functionality
    document.getElementById("edit-exam-form").addEventListener("submit", function (e) {
        e.preventDefault();

        const examId2 = document.getElementById("save-exam").getAttribute('exam-id2');
        const formData = new FormData(this);

        const examTitle = formData.get("examTitle").valueOf().toString();
        const courseCodeValue = formData.get("courseCode");

        const params = {
            examId2,
            examTitle
        };

        // Only include courseCode if it has a value
        if (courseCodeValue && courseCodeValue.toString().trim() !== "") {
            params.courseCode = courseCodeValue.toString();
        }

        fetch("/save", {
            method: "POST",
            body: new URLSearchParams(params)
        })
            .then(data => {
                document.getElementById('title-div').textContent = examTitle;
                alert("Exam has been successfully updated");
                console.log(data);
            })
            .catch(err => {
                alert("Exam values could not be saved");
                console.log(err);
            });
    });

    // II. Generating and showing LaTeX functionality
    document.getElementById("compile-pdfs").addEventListener("click", function (e) {
        e.preventDefault();

        const examId = this.getAttribute('exam-id');
        const coverPage = document.getElementById("cover-page-editing").value;

        const isEnglish = document.getElementById('english-language-switch')
            .classList.contains('btn-primary').toString();
        const isDutch = document.getElementById('dutch-language-switch')
            .classList.contains('btn-primary').toString();

        fetch("/generate", {
            method: "POST",
            body: new URLSearchParams({examId, coverPage, isEnglish, isDutch})
        })
            .then(response => response.json())
            .then(data => {
                pdfUrls.question = URL.createObjectURL(base64ToBlob(data.question));
                pdfUrls.answer = URL.createObjectURL(base64ToBlob(data.answer));
                pdfUrls.reference = URL.createObjectURL(base64ToBlob(data.reference));
                showPdf('question');
                document.getElementById('question').className =
                    "list-group-item list-group-item-action list-group-item-secondary";
            })
            .catch(err => {
                alert("PDF generation failed");
                console.error(err);
            });
    });

    function base64ToBlob(base64) {
        const binary = atob(base64);
        const array = new Uint8Array(binary.length);
        for (let i = 0; i < binary.length; i++) {
            array[i] = binary.charCodeAt(i);
        }
        return new Blob([array], {type: 'application/pdf'});
    }

    document.querySelectorAll('.form-switch').forEach(item => {
        item.addEventListener('click', () => {
            const type = item.getAttribute('id');
            showPdf(type);
        });
    });

    function showPdf(type) {
        const pdfUrl = pdfUrls[type];
        const iframe = document.getElementById("pdfPreview");
        const placeholder = document.getElementById("pdfPlaceholder");

        // Reset tab highlight classes
        ['question', 'answer', 'reference'].forEach(id => {
            document.getElementById(id).className = "form-switch list-group-item list-group-item-action";
        });
        document.getElementById(type).className += " list-group-item-secondary";

        if (pdfUrl) {
            iframe.src = pdfUrl;

            iframe.classList.remove("d-none");
            placeholder.classList.add("d-none");

            // // Optional: just in case the iframe fails to load
            // iframe.onerror = () => {
            //     iframe.classList.add("d-none");
            //     placeholder.classList.remove("d-none");
            // };

        } else {
            iframe.src = "";
            iframe.classList.add("d-none");
            placeholder.classList.remove("d-none");
        }
    }


    // III. Slider Functionality
    document.querySelectorAll('.slider-nav a').forEach(link => {
        link.addEventListener('click', function () {
            document.querySelectorAll('.slider-nav a').forEach(el => el.classList.remove('active'));
            this.classList.add('active');
        });
    });

    // IV. Language Selector EN/NL
    document.querySelectorAll('.language-switch button').forEach(btn => {
        btn.addEventListener('click', function () {
            switchButton(this);
        });
    });

    function switchButton(button) {
        if (button.classList.contains('btn-primary')) {
            button.classList.remove('btn-primary')
            button.classList.add('btn-secondary');
        } else if (button.classList.contains('btn-secondary')) {
            button.classList.remove('btn-secondary')
            button.classList.add('btn-primary');
        }
    }

    // V. Delete Question Functionality
    document.querySelectorAll('.delete-question button').forEach(btn => {
        btn.addEventListener('click', function (e) {
            e.preventDefault();

            const questionId = btn.getAttribute('question-id');
            const examId = btn.getAttribute('exam-id');

            fetch("/exams/" + examId + "/questions/" + questionId, {
                method: "DELETE"
            })
                .then(response => {
                    return response.text();
                })
                .then(message => {
                    if (message === "Question Successfully Removed!") {
                        document.getElementById(questionId).classList.add('d-none');
                    }
                })
                .catch(error => {
                    if (error.message === "User does not have access") {
                        alert("You do not have permission to do this.");
                    } else {
                        console.error("Unexpected error:", error);
                    }
                });
        });
    });

    // VI. Shift Question (up/down) Functionality
    document.querySelectorAll('.shift-question button').forEach(btn => {
        btn.addEventListener('click', e => {
            e.preventDefault();

            const direction = btn.classList.contains('up') ? 'up' : 'down';
            const shiftIndex = direction === 'up' ? -1 : +1;
            const questionId = btn.getAttribute('question-id');
            const examId = btn.getAttribute('exam-id');


            fetch(
                `/exams/${examId}/questions/${questionId}/${direction}`,
                {method: 'POST'}
            ).then(response => {
                return response.text();
            }).then(message => {
                if (message === "Question successfully shifted down" ||
                    message === "Question successfully shifted up") {
                    shiftQuestion(btn, shiftIndex)
                }
            }).catch(err => {
                if (err === "User does not have access") {
                    alert("You do not have permission to do this.");
                } else {
                    console.error(err);
                }
            });

        });
    });

    function shiftQuestion(btn, dir) {
        // find the <a class="list-group-item"> that this button lives in
        const item = btn.closest('.list-group-item');
        if (!item) return;

        // grab the one true container
        const list = document.getElementById('question-list');
        const children = Array.from(list.children);

        // where is our item in the array?
        const idx = children.indexOf(item);
        const targetIdx = idx + dir;
        if (targetIdx < 0 || targetIdx >= children.length) return;

        // who’s the neighbor?
        const reference = children[targetIdx];

        // do the move
        // if dir < 0 (up) → insertBefore(item, reference)
        // if dir > 0 (down) → insertBefore(item, reference.nextSibling)
        list.insertBefore(item, dir < 0 ? reference : reference.nextSibling);
    }

    const starButton = document.querySelector(".star-button");
    if (!starButton) return;

    starButton.addEventListener("click", async () => {
        const examId = starButton.getAttribute("data-id");

        const response = await fetch(`/exams/${examId}/favourite`, {
            method: "POST",
            headers: {
                "X-Requested-With": "XMLHttpRequest"
            }
        });

        if (!response.ok) {
            return;
        }
        const data = await response.json();
        const icon = starButton.querySelector("i");

        if (data.favourited) {
            starButton.classList.remove("text-light", "text-secondary");
            starButton.classList.add("text-warning");
            icon.classList.remove("far");
            icon.classList.add("fas");
        } else {
            starButton.classList.remove("text-warning");
            starButton.classList.add("text-light");
            icon.classList.remove("fas");
            icon.classList.add("far");
        }
    });



});
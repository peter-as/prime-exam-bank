// The editor fields
const editors = {
    "EN-descriptionView": "editor-en-description",
    "EN-answerView": "editor-en-answer",
    "NL-descriptionView": "editor-nl-description",
    "NL-answerView": "editor-nl-answer",
    "formView": "editor-form"
};

// The current form type
let currentFormType = document.getElementById("questionTypeHidden")?.value || "MCQ";

// Changes the editor based on selections
function updateEditorVisibility() {
    const view = document.querySelector("input[name='viewToggle']:checked").id;
    const language = document.getElementById("english").checked ? "EN" : "NL";
    const key = view === "formView" ? "formView" : `${language}-${view}`;

    // Hides all editor sections
    document.querySelectorAll(".editor-section").forEach(e => e.classList.add("d-none"));

    // Shows active editor
    const activeEditor = document.getElementById(editors[key]);
    if (activeEditor) activeEditor.classList.remove("d-none");

    // Toggle form type sub-buttons
    document.getElementById("formTypeControls").classList.toggle("d-none", view !== "formView");

    // Toggle form editor
    if (view === "formView") {
        document.querySelectorAll(".form-type").forEach(f => f.classList.add("d-none"));
        const radio = document.querySelector(`input[name='formTypeToggle'][value='${currentFormType}']`);
        if (radio) {
            radio.click();
        }
        const formDiv = document.getElementById(`form-${currentFormType}`);
        if (formDiv) formDiv.classList.remove("d-none");
    }
}


function generateMCQLatex(count) {
    let text = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        .split("")
        .slice(0, count)
        .map(letter =>
            `\\tikz[baseline=(char.base)]\\node[draw,circle,inner sep=2pt](char){${letter}};`
        )
        .join(" \\quad ");
    return "\\begin{center}\n" + text + "\\end{center}"
}

function generateOpenLatex(lines) {
    return `\\renewcommand{\\linebox}[3][0mm]{\n` +
            `\\phantom{H}\\hspace{#1}\n` +
            `\\begin{tikzpicture}[x=1cm,y=1cm]\n` +
            `\\draw (0,0) rectangle (${14},{1+.7*#3});\n` +
            `\\foreach \\x in {1,2,...,#3}\n` +
            `\\draw[grijs] (0.5,{.7*\\x}) -- (${13.5},{.7*\\x});\n` +
            `\\end{tikzpicture}\n` +
            `}\n` +
            `\\linebox{14}{${lines}}\n`;
}

function generateBoxLatex(lines) {
    const lineHeightCm = 0.6;
    const boxHeight = (lines * lineHeightCm).toFixed(2);
    return `\\renewcommand{\\whitebox}[1][14cm]{\n` +
            `\\noindent\\framebox[\\linewidth]{\\rule{0pt}{#1}}\n` +
            `}\n` +
            `\\whitebox[${boxHeight}cm]`;
}

// Renders the LaTeX text
async function renderLatex(inputID, previewID) {
    const input = document.getElementById(inputID);
    const preview = document.getElementById(previewID);
    const latex = input.value;

    preview.innerHTML = `<div class="text-muted fst-italic p-2">Rendering LaTeX...</div>`;

    try {
        const response = await fetch("/questions/generate", {
            method: "POST",
            headers: { "Content-Type": "text/plain" },
            body: latex
        });

        if (!response.ok) throw new Error("Failed to generate PDF");

        const base64Pdf = await response.text();
        const binary = atob(base64Pdf);
        const bytes = Uint8Array.from(Array.from(binary, c => c.charCodeAt(0)));
        const blob = new Blob([bytes], { type: "application/pdf" });
        const url = URL.createObjectURL(blob);

        preview.innerHTML = `<iframe src="${url}" class="w-100" style="height: 60vh;"></iframe>`;
    } catch (error) {
        preview.innerHTML = `<span class="text-danger">Error: ${error.message}</span>`;
    }
}

document.addEventListener("DOMContentLoaded", () => {
    // Change view if button clicked
    document.querySelectorAll("input[name='toggleOptions']").forEach(el =>
        el.addEventListener("change", updateEditorVisibility)
    );
    document.querySelectorAll("input[name='viewToggle']").forEach(el =>
        el.addEventListener("change", updateEditorVisibility)
    );

    // Change LaTeX if size changed
    const sizeInput = document.getElementById("size");
    if (sizeInput) {
        sizeInput.addEventListener("input", () => {
            const count = parseInt(sizeInput.value) || 0;

            document.getElementById("latexFormMCQ").value = generateMCQLatex(count);
            document.getElementById("latexFormOPEN").value = generateOpenLatex(count);
            document.getElementById("latexFormBOX").value = generateBoxLatex(count);
        });
    }

    // Update preview if editor changes
    document.querySelectorAll(".render-button").forEach(button => {
        button.addEventListener("click", () => {
            const inputID = button.getAttribute("data-input");
            const previewID = button.getAttribute("data-preview");
            renderLatex(inputID, previewID);
        });
    });


    updateEditorVisibility();

    const newTagButton = document.getElementById('addTagDropdownButton');
    const newTagInputField = document.getElementById('newTagInput');
    const confirmNewTag = document.getElementById('confirmNewTag');
    const tagBar = document.getElementById('prime_tags-bar');

    newTagButton.addEventListener('click', () => {
        setTimeout(() => newTagInputField.focus(), 100);
    });

    const newTagsHidden = document.getElementById("newTagsHidden");
    const newTagsList = new Set();

    // Add new tag
    confirmNewTag.addEventListener('click', (event) => {
        event.preventDefault();
        event.stopPropagation();

        const tagName = newTagInputField.value.trim();
        if (!tagName) return;

        const lowerName = tagName.toLowerCase();

        const exists = [...tagBar.options].some(opt =>
            opt.text.trim().toLowerCase() === lowerName ||
            opt.value.toLowerCase() === `${lowerName}`
        );
        if (exists) {
            alert('Tag already exists.');
            newTagInputField.value = '';
            return;
        }

        let existing = [...tagBar.options].find(opt => opt.value.toLowerCase() === tagName.toLowerCase());
        if (!existing) {
            const newOption = new Option(tagName, tagName, true, true);
            tagBar.appendChild(newOption);
        } else {
            existing.selected = true;
        }

        if (window.tagsInstance) {
            window.tagsInstance.addItem(`${tagName}`);
            window.tagsInstance.updateTags();
        }

        newTagsList.add(tagName);
        newTagsHidden.value = Array.from(newTagsList).join(",");

        newTagInputField.value = '';
    });

    // Changes type if different type is picked
    document.querySelectorAll("input[name='formTypeToggle']").forEach(radio => {
        radio.addEventListener("change", e => {
            currentFormType = e.target.value;
            document.getElementById("questionTypeHidden").value = currentFormType;
            updateEditorVisibility();
        });
    });

    // Warning symbol
    const allTooltips = Array.from(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    allTooltips.forEach(x => new bootstrap.Tooltip(x));

    document.getElementById("uploadImageBtn").addEventListener("click", () => {
        document.getElementById("imageUploadInput").click();
    });

    document.getElementById("globalRender").addEventListener("click", async () => {
        const view = document.querySelector("input[name='viewToggle']:checked")?.id;
        let textarea, preview;

        if (view === "formView") {
            const formEditor = document.querySelector(`#form-${currentFormType}`);
            if (!formEditor || formEditor.classList.contains("d-none")) {
                alert("No form type editor visible.");
                return;
            }
            textarea = formEditor.querySelector("textarea");
            preview = formEditor.querySelector(".pdf-preview-container");
        } else {
            const language = document.getElementById("english").checked ? "EN" : "NL";
            const type = view === "descriptionView" ? "Description" : "Answer";
            textarea = document.getElementById(`latex${type}${language}`);
            preview = document.getElementById(`preview${type}${language}`);
        }
        try {
            const response = await fetch("/questions/generate", {
                method: "POST",
                headers: {
                    "Content-Type": "text/plain"
                },
                body: textarea.value
            });

            if (!response.ok) {
                alert("Rendering failed.");
                return;
            }

            const base64 = await response.text();
            const binary = atob(base64);
            const len = binary.length;
            const bytes = new Uint8Array(len);
            for (let i = 0; i < len; i++) {
                bytes[i] = binary.charCodeAt(i);
            }
            const pdfBlob = new Blob([bytes], { type: "application/pdf" });
            const url = URL.createObjectURL(pdfBlob);

            preview.innerHTML = `<iframe class="w-100" style="height: 60vh;" src="${url}" type="application/pdf"></iframe>`;
        } catch (error) {
            console.error(error);
            alert("An error occurred while rendering.");
        }

    });


    document.getElementById("imageUploadInput").addEventListener("change", async function () {
        const file = this.files[0];
        if (!file) return;

        const formData = new FormData();
        formData.append("image", file);

        const questionId = document.getElementById("form").dataset.questionId;

        try {
            const response = await fetch(`/questions/${questionId}/uploadImage`, {
                method: "POST",
                body: formData
            });

            if (!response.ok) throw new Error(await response.text());

            // Adds the file at the end of the LaTeX
            const imagePath = await response.text();
            const latexAddition = `\\includegraphics[width=\\linewidth]{${imagePath}}`;
            let editor = null;
            const view = document.querySelector("input[name='viewToggle']:checked")?.id;

            if (view === "formView") {
                editor = document.querySelector(`#form-${currentFormType} textarea`);
            } else {
                const language = document.getElementById("english").checked ? "EN" : "NL";
                const editorId = (view === "descriptionView")
                    ? `latexDescription${language}`
                    : `latexAnswer${language}`;
                editor = document.getElementById(editorId);
            }

            if (editor) {
                editor.value += "\n\n" + latexAddition;
            }

        } catch (err) {
            alert("Image upload failed: " + err.message);
        }
    });

    // Render all latex when entering page
    const latexPairs = [
        ["latexDescriptionEN", "previewDescriptionEN"],
        ["latexAnswerEN", "previewAnswerEN"],
        ["latexDescriptionNL", "previewDescriptionNL"],
        ["latexAnswerNL", "previewAnswerNL"],
        ["latexFormMCQ", "previewFormMCQ"],
        ["latexFormOPEN", "previewFormOPEN"],
        ["latexFormBOX", "previewFormBOX"],
        ["latexFormLATEX", "previewFormLATEX"]
    ];
    latexPairs.forEach(([inputID, previewID]) => {
        const input = document.getElementById(inputID);
        const preview = document.getElementById(previewID);
        if (input && preview) {
            renderLatex(inputID, previewID);
        }
    });

});

// Updates the list of tags
function syncTags() {
    const tagBar = document.getElementById('prime_tags-bar');
    const tagNames = [...document.querySelectorAll('.tags-badge')].map(b => b.textContent.trim().toLowerCase());

    [...tagBar.options].forEach(opt => opt.selected = false);

    [...tagBar.options].forEach(tag => {
        if (tagNames.includes(tag.text.trim().toLowerCase())) {
            tag.selected = true;
        }
    });

    return true;
}

document.addEventListener("DOMContentLoaded", function () {

    let isExam = false;

    const cartMain = document.getElementById("question-cart-main")
        if (cartMain) {
            const isExamAttr = cartMain.getAttribute("isExam");
            isExam = isExamAttr === "true";

        }

    // Select all buttons with class 'add-to-cart-btn'
    const buttons = document.querySelectorAll('.add-to-cart-btn');
    buttons.forEach(button => {
        button.addEventListener('click', function () {
            const questionId = this.getAttribute('data-question-id');

            fetch('/addToCart', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: new URLSearchParams({questionId})
            })
                .then(response => {
                    if (!response.ok) throw new Error("Add to cart failed");
                    return response.text();
                })
                .then(() => {
                    console.log("Added to cart");
                    reloadCart();
                })
                .catch(err => {
                    console.error("Error:", err);
                });
        });
    });

    const cartContainer = document.getElementById('cart-container');

    cartContainer.addEventListener('click', (event) => {
        const removeBtn = event.target.closest('.remove-from-cart');
        const addBtn = event.target.closest('.add-to-exam');
        const closeBtn = event.target.closest('#close-cart-btn');
        let minimizeBtn = event.target.closest("#minimize-cart-btn");
        let cardBody = document.getElementById('card-body');
        let cardBorder = document.getElementById('cart-border');
        let addAllBtn = event.target.closest('#add-all-to-exam');

        if (addAllBtn) {
            const addToExamButtons = document.querySelectorAll('.add-to-exam');

            const addAllSequentially = async () => {
                try {
                    for (const button of addToExamButtons) {
                        const questionId = button.getAttribute('data-question-id');
                        if (questionId) {
                            await addToExam(questionId); // Wait for each call to complete
                        }
                    }
                    window.location.reload();
                } catch (error) {
                    alert(error.message);
                }
            };

            addAllSequentially();
        } else if (minimizeBtn) {
            let buttonText = minimizeBtn.textContent;
            console.log("Minimize Cart Clicked: " + buttonText);

            if (buttonText.includes("-")) {
                cardBody.style.display = "none";
                cardBorder.style.minHeight = "0rem"
                minimizeBtn.textContent = "+";

                fetch('/minimizeCart?minimized=true', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                });

            } else if (buttonText === '+') {
                cardBody.style.display = "block";
                cardBorder.style.minHeight = "16rem";
                minimizeBtn.textContent = "-";

                fetch('/minimizeCart?minimized=false', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                });
            }
        } else if (closeBtn) {
            fetch('/disableCart', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
            })
                .then(response => {
                    if (!response.ok) {
                        throw new Error('Failed to disable cart');
                    }
                    // Hide the cart
                    if (cartContainer) {
                        cartContainer.style.display = 'none';
                    }
                })
                .catch(error => {
                    console.error('Error disabling cart:', error);
                });

        } else if (removeBtn) {
            const questionId = removeBtn.getAttribute('data-question-id');
            removeFromCart(questionId).then(() => {
                reloadCart();
            }).catch(error => {
                alert(error.message);
            });

        } else if (addBtn) {
            const questionId = addBtn.getAttribute('data-question-id');
            console.log("Adding from cart");
            addToExam(questionId).then(() => {
                window.location.reload();
            }).catch(error => {
                alert(error.message);
            });
        }
    });

    function reloadCart() {
        const context = document.querySelector('#cart-container [data-context]')?.getAttribute('data-context');
        console.log("Context before reload:", context);

        let url = '/questionCart?inExam=' + isExam;

        fetch(url)
            .then(res => res.text())
            .then(html => {
                document.getElementById("cart-container").innerHTML = html;
            });
    }

    function addToExam(questionId) {
        return fetch(window.location.href + "/addQuestionFromCart", {
            method: 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded'},
            body: new URLSearchParams({questionId})
        })
            .then(response => {
                if (response.status === 401) throw new Error("You are unauthorized to add questions to this exam");
                if (!response.ok) throw new Error("Add to Exam failed");

                console.log("REMOVING FROM CART")
                fetch('/removeFromCart', {
                    method: 'DELETE',
                    headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                    body: new URLSearchParams({questionId})
                })
                    .then(response => {
                        if (!response.ok) throw new Error("Remove from cart failed");
                        return response.text();
                    })
                return response.text();
            })
    }

    function removeFromCart(questionId) {
        return fetch('/removeFromCart', {
            method: 'DELETE',
            headers: {'Content-Type': 'application/x-www-form-urlencoded'},
            body: new URLSearchParams({questionId})
        })
            .then(response => {
                if (response.status === 401) throw new Error("You are unauthorized to remove question..?");
                if (!response.ok) throw new Error("Remove from cart failed");
                return response.text();
            })
            .then(() => reloadCart())
            .catch(err => console.error("Error:", err));
    }


});

document.addEventListener('DOMContentLoaded', () => {
    // Handle Save user buttons
    document.querySelectorAll('.btn-save').forEach(button => {
        button.addEventListener('click', () => {
            console.log(button);
            const row = button.closest("tr");

            if (row) {
                const email = row.querySelector("td:first-child").textContent.trim();
                const name = row.querySelector("td:nth-child(2) input").value.trim();
                const isAdminValue = row.querySelector("td:nth-child(3) select").value;
                const isAdmin = isAdminValue === "true"; // Convert string "true"/"false" to boolean

                const params = new URLSearchParams({email, name, isAdmin});

                fetch("admin/save-user", {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded'
                    },
                    body: params.toString()
                })
                    .then(response => {
                        if (response.ok) {
                            alert('User updated successfully.');
                            location.reload();  // Or remove user row from DOM
                        } else {
                            alert('Failed to update user.');
                        }
                    })
                    .catch(() => alert('Network error.'));
            }
        });
    });

    // Handle Delete user buttons
    document.querySelectorAll('.btn-delete').forEach(button => {
        button.addEventListener('click', () => {
            if (!confirm('Are you sure you want to delete this user?')) return;

            console.log(button);
            const row = button.closest("tr");

            if (row) {
                const emailCell = row.querySelector("td:first-child");
                if (emailCell) {
                    const email = emailCell.textContent.trim();
                    console.log("Email to delete:", email);
                    fetch("admin/delete-user/" + email, {
                        method: 'DELETE',
                        headers: {'Content-Type': 'application/json'},
                    })
                        .then(response => {
                            if (response.ok) {
                                alert('User deleted successfully.');
                                location.reload();  // Or remove user row from DOM
                            } else {
                                alert('Failed to delete user.');
                            }
                        })
                        .catch(() => alert('Network error.'));
                }
            }
        });
    });

    // Handle remove user from course buttons
    document.querySelectorAll('.remove-user-btn').forEach(button => {
        button.addEventListener('click', () => {
            const courseId = button.getAttribute("data-course-id");
            const email = button.getAttribute("data-user-id");

            if (!confirm('Are you sure you want to remove this user from the ' + courseId + " course?")) return;

            console.log("Email to remove:", email);

            fetch("/admin/" + courseId + "/" + email, {
                method: 'DELETE',
                headers: {'Content-Type': 'application/json'},
            })
                .then(response => {
                    if (response.ok) {
                        alert('User removed successfully.');
                        location.reload();
                    } else {
                        alert('Failed to remove user.');
                    }
                })
                .catch(() => alert('Network error.'));
        });
    });

    // Add new user logic
    const addUserForm = document.getElementById('addUserForm');
    addUserForm.addEventListener('submit', (e) => {
        e.preventDefault();


        const email = addUserForm.email.value;
        const name = addUserForm.name.value;
        const isAdmin = addUserForm.isAdmin.value;

        const params = new URLSearchParams({email, name, isAdmin});

        fetch('/admin/add-user', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: params.toString()
        })
            .then(response => {
                if (response.ok) {
                    alert('User added successfully.');
                    location.reload();
                } else {
                    alert('Failed to add user.');
                }
            })
            .catch(() => alert('Network error.'));
    });

    // Add new course logic
    const addCourseForm = document.getElementById('addCourseForm');
    addCourseForm.addEventListener('submit', (e) => {
        e.preventDefault();


        const courseId = addCourseForm.courseId.value;

        const params = new URLSearchParams({courseId});

        fetch('/admin/add-course', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: params.toString()
        })
            .then(response => {
                if (response.ok) {
                    alert('Course added successfully.');
                    location.reload();
                } else {
                    alert('Failed to add course.');
                }
            })
            .catch(() => alert('Network error.'));
    });

    // Handle save user in course buttons
    document.querySelectorAll('.update-permission-btn').forEach(button => {
        button.addEventListener('click', () => {
            const courseId = button.getAttribute("data-course-id");
            const email = button.getAttribute("data-user-id");
            const row = button.closest("tr");
            const newPermission = row.querySelector("td:nth-child(3) select").value;

            const params = new URLSearchParams({email, courseId, newPermission});
            fetch("/admin/save-user-permission", {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: params.toString()
            })
                .then(response => {
                    if (response.ok) {
                        alert('User edited successfully.');
                        location.reload();
                    } else {
                        alert('Failed to edit user.');
                    }
                })
                .catch(() => alert('Network error.'));
        });
    });

    // Handle save user in course buttons
    document.querySelectorAll('.add-to-course-btn').forEach(button => {
        button.addEventListener('click', () => {
            const formRow = button.closest('.add-permission-form');
            const email = formRow.querySelector('.user-email').value.trim();
            const newPermission = formRow.querySelector('.permission-select').value;
            const courseId = formRow.querySelector('.course-id').value;

            if (!email || !newPermission || !courseId) {
                alert('Please fill in all fields.');
                return;
            }

            const params = new URLSearchParams({ email, newPermission, courseId });

            fetch('/admin/create-user-permission', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: params.toString()
            })
                .then(response => {
                    if (response.ok) {
                        location.reload();
                    } else {
                        response.text().then(msg => alert("Something went wrong!"));
                    }
                })
                .catch(error => alert('Error: ' + error.message));
        });
    });
});

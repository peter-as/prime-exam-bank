const fileInput = document.getElementById("upload_statistics");
fileInput.addEventListener("change", function () {
    const file = fileInput.files[0];
    if (file && (file.type === "text/csv" || file.type === "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) {
        handleUpload(file);
    } else {
        alert("Please select a CSV or XLSX file.");
    }
});

function handleUpload(file) {
    const formData = new FormData();
    formData.append('file', file);

    fetch(window.location.href + "/upload", {
        method: "POST",
        body: formData
    })
        .then(response => {
            return response.text();
        })
        .then(data => {
            alert(data);
        })
        .catch(error => {
            alert('Error uploading file: ' + error.message);
        });
}